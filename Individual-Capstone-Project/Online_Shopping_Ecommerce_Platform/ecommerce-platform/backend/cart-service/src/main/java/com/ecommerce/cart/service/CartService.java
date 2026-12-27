package com.ecommerce.cart.service;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.cart.dto.CartDtos.*;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.common.entity.Cart;
import com.ecommerce.common.entity.CartItem;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999.00");
    private static final BigDecimal FLAT_SHIPPING_FEE = new BigDecimal("79.00");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05"); // 5% GST demo calculation

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final InventoryService inventoryService;
    private final AuthService authService;

    public CartService(CartRepository cartRepository,
                       ProductService productService,
                       InventoryService inventoryService,
                       AuthService authService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.inventoryService = inventoryService;
        this.authService = authService;
    }

    @Transactional
    public CartDto getCart(Long userId) {
        return toDto(getOrCreateCart(userId));
    }

    @Transactional
    public Cart getCartEntity(Long userId) {
        return getOrCreateCart(userId);
    }

    @Transactional
    public CartDto addItem(Long userId, AddToCartRequest req) {
        if (req.quantity() <= 0) {
            throw new BadRequestException("Quantity must be at least 1.");
        }
        Cart cart = getOrCreateCart(userId);
        Product product = productService.findProductOrThrow(req.productId());
        if (!product.isActive()) {
            throw new BadRequestException("This product is currently unavailable.");
        }

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(req.productId()))
                .findFirst();

        int newQty = existing.map(CartItem::getQuantity).orElse(0) + req.quantity();
        inventoryService.validateAvailability(product.getId(), product.getName(), newQty);

        if (existing.isPresent()) {
            existing.get().setQuantity(newQty);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(req.quantity());
            cart.getItems().add(item);
        }

        Cart saved = cartRepository.save(cart);
        log.info("Added to cart: userId={} productId={} qty={}", userId, req.productId(), newQty);
        return toDto(saved);
    }

    @Transactional
    public CartDto updateItemQuantity(Long userId, Long itemId, UpdateCartItemRequest req) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));

        inventoryService.validateAvailability(item.getProduct().getId(), item.getProduct().getName(), req.quantity());
        item.setQuantity(req.quantity());
        return toDto(cartRepository.save(cart));
    }

    @Transactional
    public CartDto removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw new ResourceNotFoundException("Cart item not found.");
        }
        return toDto(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cleared cart for userId={}", userId);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart c = new Cart();
            c.setUser(authService.findUserOrThrow(userId));
            return cartRepository.save(c);
        });
    }

    private CartDto toDto(Cart cart) {
        List<CartItemDto> items = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            int stock = inventoryService.getAvailableQuantity(p.getId());
            return new CartItemDto(
                    i.getId(), p.getId(), p.getSku(), p.getName(), p.getBrand(),
                    p.getImageUrl(), p.getPrice(), i.getQuantity(), lineTotal, stock
            );
        }).toList();

        int totalItems = items.stream().mapToInt(CartItemDto::quantity).sum();
        BigDecimal subtotal = items.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.ZERO) == 0 || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO
                : FLAT_SHIPPING_FEE;
        BigDecimal total = subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);

        return new CartDto(cart.getId(), items, totalItems, subtotal, tax, shipping, total);
    }
}

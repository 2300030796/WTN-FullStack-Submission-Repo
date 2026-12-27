package com.ecommerce.app.tests;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.cart.dto.CartDtos.AddToCartRequest;
import com.ecommerce.cart.dto.CartDtos.CartDto;
import com.ecommerce.cart.repository.CartRepository;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.entity.Cart;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.entity.User;
import com.ecommerce.common.exception.InsufficientStockException;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private ProductService productService;
    @Mock private InventoryService inventoryService;
    @Mock private AuthService authService;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, productService, inventoryService, authService);
    }

    @Test
    void addItem_CalculatesSubtotalTaxAndFreeShipping() {
        User user = new User();
        user.setId(1L);
        Cart cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);

        Product laptop = new Product();
        laptop.setId(101L);
        laptop.setSku("NK-LAP-001");
        laptop.setName("NovaBook Pro 15 Laptop");
        laptop.setBrand("NovaTech");
        laptop.setImageUrl("/images/products/laptop.svg");
        laptop.setPrice(new BigDecimal("64999.00"));
        laptop.setActive(true);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.findProductOrThrow(101L)).thenReturn(laptop);
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inventoryService.getAvailableQuantity(101L)).thenReturn(25);

        CartDto result = cartService.addItem(1L, new AddToCartRequest(101L, 1));

        assertEquals(1, result.totalItems());
        assertEquals(new BigDecimal("64999.00"), result.subtotal());
        assertEquals(BigDecimal.ZERO, result.shippingFee());
        assertEquals(new BigDecimal("3249.95"), result.taxAmount());
        assertEquals(new BigDecimal("68248.95"), result.totalAmount());
    }

    @Test
    void addItem_InsufficientStock_ThrowsException() {
        Cart cart = new Cart();
        cart.setId(10L);
        Product laptop = new Product();
        laptop.setId(101L);
        laptop.setName("Laptop");
        laptop.setActive(true);

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(productService.findProductOrThrow(101L)).thenReturn(laptop);
        doThrow(new InsufficientStockException("Insufficient stock"))
                .when(inventoryService).validateAvailability(101L, "Laptop", 99);

        assertThrows(InsufficientStockException.class,
                () -> cartService.addItem(1L, new AddToCartRequest(101L, 99)));
    }
}

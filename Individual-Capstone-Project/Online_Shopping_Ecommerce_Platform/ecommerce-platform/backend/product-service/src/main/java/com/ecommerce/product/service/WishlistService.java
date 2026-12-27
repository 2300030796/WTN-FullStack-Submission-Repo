package com.ecommerce.product.service;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.entity.Wishlist;
import com.ecommerce.common.entity.WishlistItem;
import com.ecommerce.product.dto.ProductDtos.*;
import com.ecommerce.product.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductService productService;
    private final AuthService authService;

    public WishlistService(WishlistRepository wishlistRepository,
                           ProductService productService,
                           AuthService authService) {
        this.wishlistRepository = wishlistRepository;
        this.productService = productService;
        this.authService = authService;
    }

    @Transactional
    public WishlistDto getWishlist(Long userId) {
        return toDto(getOrCreateWishlist(userId));
    }

    @Transactional
    public WishlistDto addToWishlist(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        boolean exists = wishlist.getItems().stream()
                .anyMatch(item -> item.getProduct().getId().equals(productId));
        if (!exists) {
            Product product = productService.findProductOrThrow(productId);
            WishlistItem item = new WishlistItem();
            item.setWishlist(wishlist);
            item.setProduct(product);
            wishlist.getItems().add(item);
            wishlist = wishlistRepository.save(wishlist);
        }
        return toDto(wishlist);
    }

    @Transactional
    public WishlistDto removeFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        wishlist.getItems().removeIf(item -> item.getProduct().getId().equals(productId));
        return toDto(wishlistRepository.save(wishlist));
    }

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId).orElseGet(() -> {
            Wishlist created = new Wishlist();
            created.setUser(authService.findUserOrThrow(userId));
            return wishlistRepository.save(created);
        });
    }

    private WishlistDto toDto(Wishlist wishlist) {
        List<WishlistItemDto> items = wishlist.getItems().stream()
                .map(i -> new WishlistItemDto(i.getId(), productService.toProductDto(i.getProduct()), i.getCreatedAt()))
                .toList();
        return new WishlistDto(wishlist.getId(), items, items.size());
    }
}

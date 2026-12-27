package com.ecommerce.product.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.CurrentUserUtil;
import com.ecommerce.product.dto.ProductDtos.WishlistDto;
import com.ecommerce.product.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@Tag(name = "Product Service", description = "Customer Wishlist endpoints")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    @Operation(summary = "Get current customer's wishlist")
    public ResponseEntity<ApiResponse<WishlistDto>> getWishlist() {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.getWishlist(CurrentUserUtil.getCurrentUserId())));
    }

    @PostMapping("/items/{productId}")
    @Operation(summary = "Add a product to wishlist")
    public ResponseEntity<ApiResponse<WishlistDto>> addItem(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok("Added to wishlist",
                wishlistService.addToWishlist(CurrentUserUtil.getCurrentUserId(), productId)));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove a product from wishlist")
    public ResponseEntity<ApiResponse<WishlistDto>> removeItem(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok("Removed from wishlist",
                wishlistService.removeFromWishlist(CurrentUserUtil.getCurrentUserId(), productId)));
    }
}

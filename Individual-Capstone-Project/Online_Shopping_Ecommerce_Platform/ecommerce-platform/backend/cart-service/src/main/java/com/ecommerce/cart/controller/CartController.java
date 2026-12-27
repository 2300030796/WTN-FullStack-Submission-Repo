package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.CartDtos.*;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.CurrentUserUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart Service", description = "Persistent shopping cart management")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "View current customer's shopping cart")
    public ResponseEntity<ApiResponse<CartDto>> getCart() {
        return ResponseEntity.ok(ApiResponse.ok(cartService.getCart(CurrentUserUtil.getCurrentUserId())));
    }

    @PostMapping("/items")
    @Operation(summary = "Add a product to the shopping cart")
    public ResponseEntity<ApiResponse<CartDto>> addItem(@Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Item added to cart",
                cartService.addItem(CurrentUserUtil.getCurrentUserId(), request)));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update quantity of a cart item")
    public ResponseEntity<ApiResponse<CartDto>> updateItem(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Cart updated",
                cartService.updateItemQuantity(CurrentUserUtil.getCurrentUserId(), itemId, request)));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the shopping cart")
    public ResponseEntity<ApiResponse<CartDto>> removeItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.ok("Item removed from cart",
                cartService.removeItem(CurrentUserUtil.getCurrentUserId(), itemId)));
    }

    @DeleteMapping
    @Operation(summary = "Clear all items from the shopping cart")
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        cartService.clearCart(CurrentUserUtil.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared", null));
    }
}

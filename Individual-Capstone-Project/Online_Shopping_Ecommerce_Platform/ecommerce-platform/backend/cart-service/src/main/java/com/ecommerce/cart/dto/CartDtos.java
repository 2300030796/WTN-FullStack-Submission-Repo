package com.ecommerce.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class CartDtos {

    public record AddToCartRequest(
            @NotNull(message = "Product ID is required")
            Long productId,

            @Min(value = 1, message = "Quantity must be at least 1")
            int quantity
    ) {}

    public record UpdateCartItemRequest(
            @Min(value = 1, message = "Quantity must be at least 1")
            int quantity
    ) {}

    public record CartItemDto(
            Long id,
            Long productId,
            String sku,
            String productName,
            String brand,
            String imageUrl,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal,
            int availableStock
    ) {}

    public record CartDto(
            Long id,
            List<CartItemDto> items,
            int totalItems,
            BigDecimal subtotal,
            BigDecimal taxAmount,
            BigDecimal shippingFee,
            BigDecimal totalAmount
    ) {}
}

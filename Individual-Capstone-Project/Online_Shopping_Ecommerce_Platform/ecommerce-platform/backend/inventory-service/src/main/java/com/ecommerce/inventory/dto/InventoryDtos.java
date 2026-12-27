package com.ecommerce.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public class InventoryDtos {

    public record InventoryDto(
            Long id,
            Long productId,
            String sku,
            String productName,
            String categoryName,
            int quantityAvailable,
            int reservedQuantity,
            int reorderLevel,
            boolean lowStock,
            Instant updatedAt
    ) {}

    public record UpdateInventoryRequest(
            @NotNull(message = "Quantity is required")
            @Min(value = 0, message = "Quantity cannot be negative")
            Integer quantityAvailable,

            @Min(value = 0, message = "Reorder level cannot be negative")
            Integer reorderLevel
    ) {}
}

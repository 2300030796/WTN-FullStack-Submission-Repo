package com.ecommerce.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ProductDtos {

    public record CategoryDto(
            Long id,
            String name,
            String slug,
            String description,
            String icon
    ) {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required")
            @Size(min = 2, max = 100)
            String name,
            String description,
            String icon
    ) {}

    public record ProductDto(
            Long id,
            String sku,
            String name,
            String description,
            BigDecimal price,
            BigDecimal originalPrice,
            String imageUrl,
            String brand,
            Long categoryId,
            String categoryName,
            String categorySlug,
            boolean featured,
            boolean trending,
            BigDecimal averageRating,
            int reviewCount,
            int stockQuantity,
            boolean inStock,
            boolean active
    ) {}

    public record ProductRequest(
            @NotBlank(message = "SKU is required")
            String sku,

            @NotBlank(message = "Product name is required")
            @Size(min = 2, max = 180)
            String name,

            @NotBlank(message = "Description is required")
            String description,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than zero")
            BigDecimal price,

            @DecimalMin(value = "0.01", message = "Original price must be greater than zero")
            BigDecimal originalPrice,

            @NotBlank(message = "Image URL is required")
            String imageUrl,

            @NotBlank(message = "Brand is required")
            String brand,

            @NotNull(message = "Category is required")
            Long categoryId,

            @Min(value = 0, message = "Initial stock cannot be negative")
            Integer initialStock,

            boolean featured,
            boolean trending,
            Boolean active
    ) {}

    public record ReviewRequest(
            @NotNull(message = "Rating is required")
            @Min(value = 1, message = "Rating must be between 1 and 5")
            @Max(value = 5, message = "Rating must be between 1 and 5")
            Integer rating,

            @NotBlank(message = "Review title is required")
            @Size(max = 150)
            String title,

            @NotBlank(message = "Review comment is required")
            @Size(min = 5, max = 2000)
            String comment,

            Long orderId
    ) {}

    public record ReviewDto(
            Long id,
            Long productId,
            Long userId,
            String userName,
            int rating,
            String title,
            String comment,
            Instant createdAt
    ) {}

    public record WishlistItemDto(
            Long id,
            ProductDto product,
            Instant addedAt
    ) {}

    public record WishlistDto(
            Long id,
            List<WishlistItemDto> items,
            int itemCount
    ) {}
}

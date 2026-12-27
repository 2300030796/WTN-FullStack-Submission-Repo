package com.ecommerce.order.dto;

import com.ecommerce.common.enums.DeliveryStage;
import com.ecommerce.common.enums.OrderStatus;
import com.ecommerce.common.enums.PaymentMethod;
import com.ecommerce.common.enums.PaymentStatus;
import com.ecommerce.delivery.dto.DeliveryDtos.DeliveryDto;
import com.ecommerce.payment.dto.PaymentDtos.PaymentDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderDtos {

    public record CheckoutRequest(
            @NotBlank(message = "Recipient name is required")
            String shippingName,

            @NotBlank(message = "Phone number is required")
            String shippingPhone,

            @NotBlank(message = "Street address is required")
            String shippingStreet,

            @NotBlank(message = "City is required")
            String shippingCity,

            @NotBlank(message = "State is required")
            String shippingState,

            @NotBlank(message = "Postal code is required")
            String shippingPostalCode,

            String shippingCountry,

            @NotNull(message = "Payment method is required")
            PaymentMethod paymentMethod,

            String paymentReference,
            boolean simulatePaymentFailure,
            String notes
    ) {}

    public record OrderItemDto(
            Long id,
            Long productId,
            String productName,
            String productImageUrl,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal lineTotal
    ) {}

    public record OrderDto(
            Long id,
            String orderNumber,
            Long userId,
            String customerName,
            String customerEmail,
            String shippingName,
            String shippingPhone,
            String shippingStreet,
            String shippingCity,
            String shippingState,
            String shippingPostalCode,
            String shippingCountry,
            BigDecimal subtotalAmount,
            BigDecimal taxAmount,
            BigDecimal shippingFee,
            BigDecimal totalAmount,
            OrderStatus status,
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus,
            String trackingId,
            DeliveryStage deliveryStage,
            String notes,
            List<OrderItemDto> items,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record CheckoutResponse(
            boolean paymentSuccess,
            String message,
            OrderDto order,
            PaymentDto payment,
            DeliveryDto delivery
    ) {}

    public record AdminDashboardDto(
            long totalProducts,
            long totalCustomers,
            long totalOrders,
            BigDecimal totalRevenue,
            long lowStockCount,
            List<OrderDto> recentOrders
    ) {}
}

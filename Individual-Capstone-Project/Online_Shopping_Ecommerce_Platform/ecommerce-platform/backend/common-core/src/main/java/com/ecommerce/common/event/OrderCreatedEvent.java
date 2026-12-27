package com.ecommerce.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedEvent(
        Long orderId,
        String orderNumber,
        Long userId,
        BigDecimal totalAmount,
        String paymentMethod,
        List<OrderItemEvent> items,
        Instant occurredAt
) {
    public record OrderItemEvent(Long productId, String productName, int quantity, BigDecimal unitPrice) {}
}

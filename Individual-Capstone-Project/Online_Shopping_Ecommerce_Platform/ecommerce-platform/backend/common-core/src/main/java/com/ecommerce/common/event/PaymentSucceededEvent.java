package com.ecommerce.common.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSucceededEvent(
        Long orderId,
        String orderNumber,
        String transactionId,
        String paymentMethod,
        BigDecimal amount,
        Instant occurredAt
) {}

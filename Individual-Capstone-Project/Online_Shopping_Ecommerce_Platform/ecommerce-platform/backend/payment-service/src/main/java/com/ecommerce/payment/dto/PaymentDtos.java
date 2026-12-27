package com.ecommerce.payment.dto;

import com.ecommerce.common.enums.PaymentMethod;
import com.ecommerce.common.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public class PaymentDtos {
    public record PaymentDto(
            Long id,
            Long orderId,
            String orderNumber,
            String transactionId,
            PaymentMethod paymentMethod,
            BigDecimal amount,
            PaymentStatus status,
            String paymentReference,
            String failureReason,
            Instant paidAt,
            Instant createdAt
    ) {}
}

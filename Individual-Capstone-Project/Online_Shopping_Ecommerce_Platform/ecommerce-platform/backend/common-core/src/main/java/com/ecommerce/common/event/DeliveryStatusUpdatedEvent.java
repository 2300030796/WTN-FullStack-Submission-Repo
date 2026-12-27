package com.ecommerce.common.event;

import java.time.Instant;

public record DeliveryStatusUpdatedEvent(
        Long orderId,
        String orderNumber,
        String trackingId,
        String previousStage,
        String newStage,
        String location,
        Instant occurredAt
) {}

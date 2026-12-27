package com.ecommerce.delivery.dto;

import com.ecommerce.common.enums.DeliveryStage;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class DeliveryDtos {

    public record StageHistoryEntry(
            String stage,
            String label,
            String location,
            String note,
            String timestamp
    ) {}

    public record DeliveryDto(
            Long id,
            Long orderId,
            String orderNumber,
            String trackingId,
            DeliveryStage currentStage,
            String currentStageLabel,
            String carrierName,
            String currentLocation,
            LocalDate estimatedDeliveryDate,
            Instant deliveredAt,
            List<StageHistoryEntry> stageHistory,
            String shippingCity,
            String shippingState,
            Instant updatedAt
    ) {}

    public record UpdateDeliveryStageRequest(
            @NotNull(message = "Delivery stage is required")
            DeliveryStage stage,
            String location,
            String note
    ) {}
}

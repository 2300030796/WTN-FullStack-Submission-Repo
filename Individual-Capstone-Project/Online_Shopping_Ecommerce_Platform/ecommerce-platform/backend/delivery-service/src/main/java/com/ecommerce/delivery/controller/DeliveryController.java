package com.ecommerce.delivery.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.delivery.dto.DeliveryDtos.*;
import com.ecommerce.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@Tag(name = "Delivery Service", description = "Shipment tracking IDs, delivery progress stages, and admin updates")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/track/{trackingId}")
    @Operation(summary = "Track an order by tracking ID")
    public ResponseEntity<ApiResponse<DeliveryDto>> track(@PathVariable String trackingId) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.trackByTrackingId(trackingId)));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get delivery details by order ID")
    public ResponseEntity<ApiResponse<DeliveryDto>> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getByOrderId(orderId)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all deliveries")
    public ResponseEntity<ApiResponse<List<DeliveryDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(deliveryService.getAllDeliveries()));
    }

    @PutMapping("/{trackingId}/stage")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Update delivery stage and current location")
    public ResponseEntity<ApiResponse<DeliveryDto>> updateStage(
            @PathVariable String trackingId,
            @Valid @RequestBody UpdateDeliveryStageRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Delivery stage updated",
                deliveryService.updateDeliveryStage(trackingId, request)));
    }
}

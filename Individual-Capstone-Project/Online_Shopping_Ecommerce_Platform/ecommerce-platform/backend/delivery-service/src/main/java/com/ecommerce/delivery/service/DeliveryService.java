package com.ecommerce.delivery.service;

import com.ecommerce.common.entity.Delivery;
import com.ecommerce.common.entity.Order;
import com.ecommerce.common.enums.DeliveryStage;
import com.ecommerce.common.enums.OrderStatus;
import com.ecommerce.common.event.DeliveryStatusUpdatedEvent;
import com.ecommerce.common.event.DomainEventPublisher;
import com.ecommerce.common.event.PaymentSucceededEvent;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.delivery.dto.DeliveryDtos.*;
import com.ecommerce.delivery.repository.DeliveryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    private final DeliveryRepository deliveryRepository;
    private final DomainEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           DomainEventPublisher eventPublisher,
                           ObjectMapper objectMapper) {
        this.deliveryRepository = deliveryRepository;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Delivery createDeliveryForOrder(Order order, boolean paymentConfirmed) {
        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setTrackingId(generateTrackingId());
        delivery.setCarrierName("NovaKart Express Logistics");
        delivery.setEstimatedDeliveryDate(LocalDate.now().plusDays(4));

        List<StageHistoryEntry> history = new ArrayList<>();
        String now = Instant.now().toString();
        history.add(new StageHistoryEntry(
                DeliveryStage.ORDER_PLACED.name(),
                DeliveryStage.ORDER_PLACED.getLabel(),
                "NovaKart Order Hub",
                "Order " + order.getOrderNumber() + " received and registered.",
                now
        ));

        if (paymentConfirmed) {
            delivery.setCurrentStage(DeliveryStage.PAYMENT_CONFIRMED);
            delivery.setCurrentLocation("NovaKart Fulfillment Center");
            history.add(new StageHistoryEntry(
                    DeliveryStage.PAYMENT_CONFIRMED.name(),
                    DeliveryStage.PAYMENT_CONFIRMED.getLabel(),
                    "NovaKart Billing Gateway",
                    "Payment verified. Preparing package for dispatch.",
                    now
            ));
        } else {
            delivery.setCurrentStage(DeliveryStage.ORDER_PLACED);
            delivery.setCurrentLocation("NovaKart Order Hub");
        }

        delivery.setStageHistoryJson(writeHistory(history));
        Delivery saved = deliveryRepository.save(delivery);
        log.info("Created delivery trackingId={} for orderNumber={} stage={}",
                saved.getTrackingId(), order.getOrderNumber(), saved.getCurrentStage());
        return saved;
    }

    @Transactional(readOnly = true)
    public DeliveryDto trackByTrackingId(String trackingId) {
        Delivery d = deliveryRepository.findByTrackingIdIgnoreCase(trackingId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No delivery found for tracking ID: " + trackingId));
        return toDto(d);
    }

    @Transactional(readOnly = true)
    public DeliveryDto getByOrderId(Long orderId) {
        Delivery d = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No delivery found for order ID: " + orderId));
        return toDto(d);
    }

    @Transactional(readOnly = true)
    public List<DeliveryDto> getAllDeliveries() {
        return deliveryRepository.findAllByOrderByUpdatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional
    public DeliveryDto updateDeliveryStage(String trackingId, UpdateDeliveryStageRequest req) {
        Delivery d = deliveryRepository.findByTrackingIdIgnoreCase(trackingId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery not found for tracking ID: " + trackingId));

        if (d.getCurrentStage() == DeliveryStage.CANCELLED) {
            throw new BadRequestException("Cannot update a cancelled delivery.");
        }

        DeliveryStage previous = d.getCurrentStage();
        DeliveryStage next = req.stage();
        String location = (req.location() == null || req.location().isBlank())
                ? defaultLocationFor(next, d.getOrder().getShippingCity())
                : req.location().trim();
        String note = (req.note() == null || req.note().isBlank())
                ? "Shipment updated to " + next.getLabel()
                : req.note().trim();

        d.setCurrentStage(next);
        d.setCurrentLocation(location);
        if (next == DeliveryStage.DELIVERED) {
            d.setDeliveredAt(Instant.now());
        }

        // Sync parent order status
        Order order = d.getOrder();
        order.setStatus(mapStageToOrderStatus(next));

        List<StageHistoryEntry> history = readHistory(d.getStageHistoryJson());
        history.add(new StageHistoryEntry(next.name(), next.getLabel(), location, note, Instant.now().toString()));
        d.setStageHistoryJson(writeHistory(history));

        Delivery saved = deliveryRepository.save(d);
        log.info("Delivery updated: trackingId={} {} -> {} location={}",
                trackingId, previous, next, location);

        eventPublisher.publishDeliveryStatusUpdated(new DeliveryStatusUpdatedEvent(
                order.getId(), order.getOrderNumber(), saved.getTrackingId(),
                previous.name(), next.name(), location, Instant.now()
        ));

        return toDto(saved);
    }

    @Transactional
    public void cancelDeliveryForOrder(Long orderId) {
        deliveryRepository.findByOrderId(orderId).ifPresent(d -> {
            d.setCurrentStage(DeliveryStage.CANCELLED);
            d.setCurrentLocation("Cancelled");
            List<StageHistoryEntry> history = readHistory(d.getStageHistoryJson());
            history.add(new StageHistoryEntry(
                    DeliveryStage.CANCELLED.name(),
                    DeliveryStage.CANCELLED.getLabel(),
                    "Customer Cancellation",
                    "Order was cancelled before shipment.",
                    Instant.now().toString()
            ));
            d.setStageHistoryJson(writeHistory(history));
            deliveryRepository.save(d);
        });
    }

    @EventListener
    public void onPaymentSucceeded(PaymentSucceededEvent event) {
        log.info("[DeliveryService Listener] Received PaymentSucceededEvent for order={} txnId={}",
                event.orderNumber(), event.transactionId());
    }

    private OrderStatus mapStageToOrderStatus(DeliveryStage stage) {
        return switch (stage) {
            case ORDER_PLACED, PAYMENT_CONFIRMED -> OrderStatus.CONFIRMED;
            case PROCESSING -> OrderStatus.PROCESSING;
            case SHIPPED -> OrderStatus.SHIPPED;
            case OUT_FOR_DELIVERY -> OrderStatus.OUT_FOR_DELIVERY;
            case DELIVERED -> OrderStatus.DELIVERED;
            case CANCELLED -> OrderStatus.CANCELLED;
        };
    }

    private String defaultLocationFor(DeliveryStage stage, String destCity) {
        return switch (stage) {
            case ORDER_PLACED -> "NovaKart Order Hub";
            case PAYMENT_CONFIRMED -> "NovaKart Billing Gateway";
            case PROCESSING -> "Central Fulfillment Warehouse, Bengaluru";
            case SHIPPED -> "Regional Transit Hub";
            case OUT_FOR_DELIVERY -> destCity + " Local Delivery Station";
            case DELIVERED -> "Delivered at " + destCity;
            case CANCELLED -> "Cancelled";
        };
    }

    private String generateTrackingId() {
        return "NK-TRK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private String writeHistory(List<StageHistoryEntry> history) {
        try {
            return objectMapper.writeValueAsString(history);
        } catch (Exception ex) {
            return "[]";
        }
    }

    private List<StageHistoryEntry> readHistory(String json) {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            return new ArrayList<>(objectMapper.readValue(json, new TypeReference<List<StageHistoryEntry>>() {}));
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    public DeliveryDto toDto(Delivery d) {
        return new DeliveryDto(
                d.getId(),
                d.getOrder().getId(),
                d.getOrder().getOrderNumber(),
                d.getTrackingId(),
                d.getCurrentStage(),
                d.getCurrentStage().getLabel(),
                d.getCarrierName(),
                d.getCurrentLocation(),
                d.getEstimatedDeliveryDate(),
                d.getDeliveredAt(),
                readHistory(d.getStageHistoryJson()),
                d.getOrder().getShippingCity(),
                d.getOrder().getShippingState(),
                d.getUpdatedAt()
        );
    }
}

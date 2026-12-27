package com.ecommerce.common.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Dual-mode domain event publisher:
 * - Always publishes to Spring ApplicationEventPublisher for reliable local in-process async handling.
 * - When app.kafka.enabled=true, also publishes JSON messages to Apache Kafka topics:
 *   novakart.order.created, novakart.payment.succeeded, novakart.delivery.updated
 */
@Component
public class DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DomainEventPublisher.class);

    public static final String TOPIC_ORDER_CREATED = "novakart.order.created";
    public static final String TOPIC_PAYMENT_SUCCEEDED = "novakart.payment.succeeded";
    public static final String TOPIC_DELIVERY_UPDATED = "novakart.delivery.updated";

    private final ApplicationEventPublisher springPublisher;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public DomainEventPublisher(
            ApplicationEventPublisher springPublisher,
            @Autowired(required = false) KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.enabled:false}") boolean kafkaEnabled) {
        this.springPublisher = springPublisher;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("[Event] OrderCreated: orderNumber={}, userId={}, items={}",
                event.orderNumber(), event.userId(), event.items().size());
        springPublisher.publishEvent(event);
        sendToKafka(TOPIC_ORDER_CREATED, event.orderNumber(), event);
    }

    public void publishPaymentSucceeded(PaymentSucceededEvent event) {
        log.info("[Event] PaymentSucceeded: orderNumber={}, txnId={}, method={}",
                event.orderNumber(), event.transactionId(), event.paymentMethod());
        springPublisher.publishEvent(event);
        sendToKafka(TOPIC_PAYMENT_SUCCEEDED, event.orderNumber(), event);
    }

    public void publishDeliveryStatusUpdated(DeliveryStatusUpdatedEvent event) {
        log.info("[Event] DeliveryStatusUpdated: trackingId={}, {} -> {}",
                event.trackingId(), event.previousStage(), event.newStage());
        springPublisher.publishEvent(event);
        sendToKafka(TOPIC_DELIVERY_UPDATED, event.trackingId(), event);
    }

    private void sendToKafka(String topic, String key, Object payload) {
        if (kafkaEnabled && kafkaTemplate != null) {
            try {
                kafkaTemplate.send(topic, key, payload);
                log.info("[Kafka] Published message to topic={} key={}", topic, key);
            } catch (Exception ex) {
                log.error("[Kafka] Failed to publish to topic={} key={}: {}", topic, key, ex.getMessage());
            }
        }
    }
}

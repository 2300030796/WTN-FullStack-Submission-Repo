package com.ecommerce.app.config;

import com.ecommerce.common.event.DeliveryStatusUpdatedEvent;
import com.ecommerce.common.event.DomainEventPublisher;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.common.event.PaymentSucceededEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Optional Apache Kafka consumers activated only when app.kafka.enabled=true.
 * In default local mode (app.kafka.enabled=false), Spring's in-process ApplicationEvent
 * listeners handle asynchronous domain notifications with zero external broker requirement.
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaEventConsumers {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventConsumers.class);

    @KafkaListener(topics = DomainEventPublisher.TOPIC_ORDER_CREATED, groupId = "novakart-inventory-group")
    public void consumeOrderCreated(OrderCreatedEvent event) {
        log.info("[Kafka Consumer] OrderCreated received: orderNumber={} total={} items={}",
                event.orderNumber(), event.totalAmount(), event.items().size());
    }

    @KafkaListener(topics = DomainEventPublisher.TOPIC_PAYMENT_SUCCEEDED, groupId = "novakart-payment-group")
    public void consumePaymentSucceeded(PaymentSucceededEvent event) {
        log.info("[Kafka Consumer] PaymentSucceeded received: orderNumber={} txnId={}",
                event.orderNumber(), event.transactionId());
    }

    @KafkaListener(topics = DomainEventPublisher.TOPIC_DELIVERY_UPDATED, groupId = "novakart-delivery-group")
    public void consumeDeliveryUpdated(DeliveryStatusUpdatedEvent event) {
        log.info("[Kafka Consumer] DeliveryUpdated received: trackingId={} {} -> {}",
                event.trackingId(), event.previousStage(), event.newStage());
    }
}

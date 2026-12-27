package com.ecommerce.delivery.repository;

import com.ecommerce.common.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByTrackingIdIgnoreCase(String trackingId);
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findAllByOrderByUpdatedAtDesc();
}

package com.ecommerce.payment.service;

import com.ecommerce.common.entity.Order;
import com.ecommerce.common.entity.Payment;
import com.ecommerce.common.enums.PaymentMethod;
import com.ecommerce.common.enums.PaymentStatus;
import com.ecommerce.common.event.DomainEventPublisher;
import com.ecommerce.common.event.PaymentSucceededEvent;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.payment.dto.PaymentDtos.PaymentDto;
import com.ecommerce.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final DomainEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepository, DomainEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Processes a simulated payment transaction without storing any sensitive card credentials.
     */
    @Transactional
    public Payment processSimulatedPayment(Order order, PaymentMethod method,
                                           String reference, boolean simulateFailure) {
        String txnId = generateTransactionId();

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setTransactionId(txnId);
        payment.setPaymentMethod(method);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentReference(sanitizeReference(method, reference));

        if (method == PaymentMethod.COD) {
            payment.setStatus(PaymentStatus.PENDING_COD);
            payment.setFailureReason(null);
            payment.setPaidAt(null);
            Payment saved = paymentRepository.save(payment);
            log.info("COD payment registered: order={} txnId={}", order.getOrderNumber(), txnId);
            return saved;
        }

        if (simulateFailure) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Simulated payment gateway decline (insufficient funds or cancelled by user).");
            payment.setPaidAt(null);
            Payment saved = paymentRepository.save(payment);
            log.warn("Simulated payment FAILED: order={} txnId={} method={}", order.getOrderNumber(), txnId, method);
            return saved;
        }

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setFailureReason(null);
        payment.setPaidAt(Instant.now());
        Payment saved = paymentRepository.save(payment);

        log.info("Simulated payment SUCCESS: order={} txnId={} method={} amount={}",
                order.getOrderNumber(), txnId, method, order.getTotalAmount());

        eventPublisher.publishPaymentSucceeded(new PaymentSucceededEvent(
                order.getId(), order.getOrderNumber(), txnId, method.name(),
                order.getTotalAmount(), Instant.now()
        ));

        return saved;
    }

    @Transactional(readOnly = true)
    public List<PaymentDto> getPaymentsForOrder(Long orderId) {
        return paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PaymentDto getByTransactionId(String transactionId) {
        Payment p = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for transaction ID: " + transactionId));
        return toDto(p);
    }

    @Transactional
    public void markRefundedIfPaid(Long orderId) {
        List<Payment> payments = paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        for (Payment p : payments) {
            if (p.getStatus() == PaymentStatus.SUCCESS) {
                p.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(p);
                log.info("Payment marked REFUNDED: txnId={}", p.getTransactionId());
            }
        }
    }

    private String sanitizeReference(PaymentMethod method, String raw) {
        if (method == PaymentMethod.COD) {
            return "Pay on Delivery";
        }
        if (raw == null || raw.isBlank()) {
            return method == PaymentMethod.UPI ? "UPI-SIMULATED" : "CARD-SIMULATED";
        }
        // Only retain short non-sensitive label
        String trimmed = raw.trim();
        return trimmed.length() > 60 ? trimmed.substring(0, 60) : trimmed;
    }

    private String generateTransactionId() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "TXN-" + date + "-" + suffix;
    }

    public PaymentDto toDto(Payment p) {
        return new PaymentDto(
                p.getId(),
                p.getOrder().getId(),
                p.getOrder().getOrderNumber(),
                p.getTransactionId(),
                p.getPaymentMethod(),
                p.getAmount(),
                p.getStatus(),
                p.getPaymentReference(),
                p.getFailureReason(),
                p.getPaidAt(),
                p.getCreatedAt()
        );
    }
}

package com.ecommerce.order.service;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.entity.*;
import com.ecommerce.common.enums.OrderStatus;
import com.ecommerce.common.enums.PaymentMethod;
import com.ecommerce.common.enums.PaymentStatus;
import com.ecommerce.common.event.DomainEventPublisher;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.common.exception.BadRequestException;
import com.ecommerce.common.exception.ForbiddenException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.delivery.dto.DeliveryDtos.DeliveryDto;
import com.ecommerce.delivery.service.DeliveryService;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.order.dto.OrderDtos.*;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.payment.dto.PaymentDtos.PaymentDto;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999.00");
    private static final BigDecimal FLAT_SHIPPING_FEE = new BigDecimal("79.00");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private final OrderRepository orderRepository;
    private final AuthService authService;
    private final ProductService productService;
    private final CartService cartService;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final DeliveryService deliveryService;
    private final DomainEventPublisher eventPublisher;

    public OrderService(OrderRepository orderRepository,
                        AuthService authService,
                        ProductService productService,
                        CartService cartService,
                        InventoryService inventoryService,
                        PaymentService paymentService,
                        DeliveryService deliveryService,
                        DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.authService = authService;
        this.productService = productService;
        this.cartService = cartService;
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.deliveryService = deliveryService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * End-to-end checkout orchestration:
     * 1. Validate cart is non-empty and stock is sufficient for all items.
     * 2. Persist order & order items in PAYMENT_PENDING state.
     * 3. Process simulated payment via PaymentService.
     * 4. On FAILED payment: record PAYMENT_FAILED, do NOT deduct stock, do NOT clear cart.
     * 5. On SUCCESS / PENDING_COD: deduct stock safely with pessimistic locking, create delivery tracking ID,
     *    clear cart, publish OrderCreatedEvent (Spring + optional Kafka).
     */
    @Transactional
    public CheckoutResponse checkout(Long userId, CheckoutRequest req) {
        User user = authService.findUserOrThrow(userId);
        Cart cart = cartService.getCartEntity(userId);
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your shopping cart is empty. Add products before checkout.");
        }

        // 1. Validate stock availability before creating order
        for (CartItem ci : cart.getItems()) {
            inventoryService.validateAvailability(
                    ci.getProduct().getId(), ci.getProduct().getName(), ci.getQuantity());
        }

        // 2. Build Order and OrderItem snapshots
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setShippingName(req.shippingName().trim());
        order.setShippingPhone(req.shippingPhone().trim());
        order.setShippingStreet(req.shippingStreet().trim());
        order.setShippingCity(req.shippingCity().trim());
        order.setShippingState(req.shippingState().trim());
        order.setShippingPostalCode(req.shippingPostalCode().trim());
        order.setShippingCountry(req.shippingCountry() == null || req.shippingCountry().isBlank()
                ? "India" : req.shippingCountry().trim());
        order.setPaymentMethod(req.paymentMethod());
        order.setPaymentStatus(PaymentStatus.INITIATED);
        order.setStatus(OrderStatus.PAYMENT_PENDING);
        order.setNotes(req.notes());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            Product p = ci.getProduct();
            BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setProductName(p.getName());
            oi.setProductImageUrl(p.getImageUrl());
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setLineTotal(lineTotal);
            order.getItems().add(oi);
        }

        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : FLAT_SHIPPING_FEE;
        BigDecimal total = subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);

        order.setSubtotalAmount(subtotal);
        order.setTaxAmount(tax);
        order.setShippingFee(shipping);
        order.setTotalAmount(total);

        Order savedOrder = orderRepository.save(order);

        // 3. Process payment
        Payment payment = paymentService.processSimulatedPayment(
                savedOrder, req.paymentMethod(), req.paymentReference(), req.simulatePaymentFailure());

        PaymentDto paymentDto = paymentService.toDto(payment);

        // 4. Failed payment path: DO NOT deduct stock, DO NOT confirm order, DO NOT clear cart
        if (payment.getStatus() == PaymentStatus.FAILED) {
            savedOrder.setStatus(OrderStatus.PAYMENT_FAILED);
            savedOrder.setPaymentStatus(PaymentStatus.FAILED);
            savedOrder = orderRepository.save(savedOrder);
            log.warn("Checkout halted due to payment failure: orderNumber={} txnId={}",
                    savedOrder.getOrderNumber(), payment.getTransactionId());
            return new CheckoutResponse(
                    false,
                    "Payment failed: " + payment.getFailureReason() + " Your cart items are preserved and no stock was deducted.",
                    toDto(savedOrder),
                    paymentDto,
                    null
            );
        }

        // 5. Confirmed path (SUCCESS or PENDING_COD): deduct stock safely with pessimistic locks
        for (OrderItem oi : savedOrder.getItems()) {
            inventoryService.deductStock(oi.getProduct().getId(), oi.getProductName(), oi.getQuantity());
        }

        savedOrder.setStatus(OrderStatus.CONFIRMED);
        savedOrder.setPaymentStatus(payment.getStatus());
        savedOrder = orderRepository.save(savedOrder);

        // Generate delivery tracking record
        boolean paymentConfirmed = payment.getStatus() == PaymentStatus.SUCCESS;
        Delivery delivery = deliveryService.createDeliveryForOrder(savedOrder, paymentConfirmed);
        savedOrder.setDelivery(delivery);
        DeliveryDto deliveryDto = deliveryService.toDto(delivery);

        // Clear customer cart
        cartService.clearCart(userId);

        // Publish asynchronous event (Spring + optional Kafka)
        List<OrderCreatedEvent.OrderItemEvent> eventItems = savedOrder.getItems().stream()
                .map(i -> new OrderCreatedEvent.OrderItemEvent(
                        i.getProduct().getId(), i.getProductName(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        eventPublisher.publishOrderCreated(new OrderCreatedEvent(
                savedOrder.getId(), savedOrder.getOrderNumber(), userId,
                savedOrder.getTotalAmount(), req.paymentMethod().name(), eventItems, Instant.now()
        ));

        String msg = req.paymentMethod() == PaymentMethod.COD
                ? "Order confirmed with Cash on Delivery! Tracking ID: " + delivery.getTrackingId()
                : "Payment successful & order confirmed! Tracking ID: " + delivery.getTrackingId();

        log.info("Order confirmed: orderNumber={} trackingId={} total={}",
                savedOrder.getOrderNumber(), delivery.getTrackingId(), savedOrder.getTotalAmount());

        return new CheckoutResponse(true, msg, toDto(savedOrder), paymentDto, deliveryDto);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId, Long requestingUserId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        if (!isAdmin && !order.getUser().getId().equals(requestingUserId)) {
            throw new ForbiddenException("You can only view your own orders.");
        }
        return toDto(order);
    }

    @Transactional
    public OrderDto cancelOrder(Long orderId, Long requestingUserId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        if (!isAdmin && !order.getUser().getId().equals(requestingUserId)) {
            throw new ForbiddenException("You can only cancel your own orders.");
        }
        if (order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Orders that have already shipped or been delivered cannot be cancelled.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("This order is already cancelled.");
        }

        // Restore stock only if it had been deducted (i.e. not PAYMENT_FAILED / PAYMENT_PENDING)
        boolean stockWasDeducted = order.getStatus() != OrderStatus.PAYMENT_FAILED
                && order.getStatus() != OrderStatus.PAYMENT_PENDING;
        if (stockWasDeducted) {
            for (OrderItem oi : order.getItems()) {
                inventoryService.restoreStock(oi.getProduct().getId(), oi.getQuantity());
            }
            paymentService.markRefundedIfPaid(order.getId());
            deliveryService.cancelDeliveryForOrder(order.getId());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        log.info("Order cancelled: orderNumber={} by userId={}", saved.getOrderNumber(), requestingUserId);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboard() {
        long totalProducts = productService.countActiveProducts();
        long totalCustomers = authService.countCustomers();
        long totalOrders = orderRepository.countByStatusNotIn(List.of(OrderStatus.PAYMENT_FAILED));
        BigDecimal revenue = orderRepository.calculateTotalRevenue();
        long lowStockCount = inventoryService.getAllInventory().stream()
                .filter(i -> i.lowStock())
                .count();
        List<OrderDto> recent = orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .limit(10).map(this::toDto).toList();

        return new AdminDashboardDto(totalProducts, totalCustomers, totalOrders, revenue, lowStockCount, recent);
    }

    private String generateOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "NK-" + date + "-" + suffix;
    }

    private OrderDto toDto(Order o) {
        List<OrderItemDto> items = o.getItems().stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProduct().getId(), i.getProductName(),
                        i.getProductImageUrl(), i.getUnitPrice(), i.getQuantity(), i.getLineTotal()))
                .toList();
        return new OrderDto(
                o.getId(),
                o.getOrderNumber(),
                o.getUser().getId(),
                o.getUser().getFullName(),
                o.getUser().getEmail(),
                o.getShippingName(),
                o.getShippingPhone(),
                o.getShippingStreet(),
                o.getShippingCity(),
                o.getShippingState(),
                o.getShippingPostalCode(),
                o.getShippingCountry(),
                o.getSubtotalAmount(),
                o.getTaxAmount(),
                o.getShippingFee(),
                o.getTotalAmount(),
                o.getStatus(),
                o.getPaymentMethod(),
                o.getPaymentStatus(),
                o.getDelivery() != null ? o.getDelivery().getTrackingId() : null,
                o.getDelivery() != null ? o.getDelivery().getCurrentStage() : null,
                o.getNotes(),
                items,
                o.getCreatedAt(),
                o.getUpdatedAt()
        );
    }
}

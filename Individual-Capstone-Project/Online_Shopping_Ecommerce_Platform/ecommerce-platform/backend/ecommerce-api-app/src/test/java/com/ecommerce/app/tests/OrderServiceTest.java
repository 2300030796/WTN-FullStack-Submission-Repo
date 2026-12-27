package com.ecommerce.app.tests;

import com.ecommerce.auth.service.AuthService;
import com.ecommerce.cart.service.CartService;
import com.ecommerce.common.entity.*;
import com.ecommerce.common.enums.*;
import com.ecommerce.common.event.DomainEventPublisher;
import com.ecommerce.delivery.dto.DeliveryDtos.DeliveryDto;
import com.ecommerce.delivery.service.DeliveryService;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.order.dto.OrderDtos.CheckoutRequest;
import com.ecommerce.order.dto.OrderDtos.CheckoutResponse;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.payment.dto.PaymentDtos.PaymentDto;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private AuthService authService;
    @Mock private ProductService productService;
    @Mock private CartService cartService;
    @Mock private InventoryService inventoryService;
    @Mock private PaymentService paymentService;
    @Mock private DeliveryService deliveryService;
    @Mock private DomainEventPublisher eventPublisher;

    private OrderService orderService;
    private User customer;
    private Cart threeProductCart;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, authService, productService, cartService,
                inventoryService, paymentService, deliveryService, eventPublisher);

        Role r = new Role(RoleName.ROLE_CUSTOMER, "Customer");
        customer = new User();
        customer.setId(2L);
        customer.setFullName("Priya Sharma");
        customer.setEmail("priya@novakart.com");
        customer.setRole(r);

        threeProductCart = new Cart();
        threeProductCart.setUser(customer);
        threeProductCart.getItems().add(cartItem(1L, "Laptop", "64999.00", 1));
        threeProductCart.getItems().add(cartItem(2L, "Headphones", "4999.00", 1));
        threeProductCart.getItems().add(cartItem(3L, "Mouse", "1299.00", 1));
    }

    private CartItem cartItem(Long id, String name, String price, int qty) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(new BigDecimal(price));
        p.setImageUrl("/images/products/" + name.toLowerCase() + ".svg");
        CartItem ci = new CartItem();
        ci.setProduct(p);
        ci.setQuantity(qty);
        return ci;
    }

    @Test
    void checkout_ThreeProducts_PaymentSuccess_DeductsStockCreatesDeliveryClearsCart() {
        when(authService.findUserOrThrow(2L)).thenReturn(customer);
        when(cartService.getCartEntity(2L)).thenReturn(threeProductCart);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(50L);
            return o;
        });

        Payment payment = new Payment();
        payment.setId(1L);
        payment.setTransactionId("TXN-123");
        payment.setPaymentMethod(PaymentMethod.UPI);
        payment.setStatus(PaymentStatus.SUCCESS);
        when(paymentService.processSimulatedPayment(any(), eq(PaymentMethod.UPI), any(), eq(false)))
                .thenReturn(payment);
        when(paymentService.toDto(payment)).thenReturn(new PaymentDto(
                1L, 50L, "NK-1", "TXN-123", PaymentMethod.UPI, new BigDecimal("74861.85"),
                PaymentStatus.SUCCESS, "upi@demo", null, Instant.now(), Instant.now()));

        Delivery delivery = new Delivery();
        delivery.setTrackingId("NK-TRK-ABC123");
        delivery.setCurrentStage(DeliveryStage.PAYMENT_CONFIRMED);
        when(deliveryService.createDeliveryForOrder(any(), eq(true))).thenReturn(delivery);
        when(deliveryService.toDto(delivery)).thenReturn(new DeliveryDto(
                1L, 50L, "NK-1", "NK-TRK-ABC123", DeliveryStage.PAYMENT_CONFIRMED,
                "Payment Confirmed", "NovaKart Express", "Hub", LocalDate.now().plusDays(4),
                null, List.of(), "Bengaluru", "Karnataka", Instant.now()));

        CheckoutResponse res = orderService.checkout(2L, new CheckoutRequest(
                "Priya", "9123456789", "42 MG Road", "Bengaluru", "Karnataka",
                "560038", "India", PaymentMethod.UPI, "priya@okaxis", false, null));

        assertTrue(res.paymentSuccess());
        assertEquals(OrderStatus.CONFIRMED, res.order().status());
        assertEquals(3, res.order().items().size());
        assertEquals("NK-TRK-ABC123", res.delivery().trackingId());

        verify(inventoryService, times(3)).deductStock(anyLong(), anyString(), eq(1));
        verify(cartService, times(1)).clearCart(2L);
        verify(eventPublisher, times(1)).publishOrderCreated(any());
    }

    @Test
    void checkout_PaymentFailure_DoesNotDeductStockOrClearCart() {
        when(authService.findUserOrThrow(2L)).thenReturn(customer);
        when(cartService.getCartEntity(2L)).thenReturn(threeProductCart);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(51L);
            return o;
        });

        Payment failed = new Payment();
        failed.setTransactionId("TXN-FAIL");
        failed.setPaymentMethod(PaymentMethod.CARD);
        failed.setStatus(PaymentStatus.FAILED);
        failed.setFailureReason("Simulated decline");
        when(paymentService.processSimulatedPayment(any(), eq(PaymentMethod.CARD), any(), eq(true)))
                .thenReturn(failed);
        when(paymentService.toDto(failed)).thenReturn(new PaymentDto(
                2L, 51L, "NK-2", "TXN-FAIL", PaymentMethod.CARD, new BigDecimal("74861.85"),
                PaymentStatus.FAILED, "CARD-SIM", "Simulated decline", null, Instant.now()));

        CheckoutResponse res = orderService.checkout(2L, new CheckoutRequest(
                "Priya", "9123456789", "42 MG Road", "Bengaluru", "Karnataka",
                "560038", "India", PaymentMethod.CARD, "CARD-SIM", true, null));

        assertFalse(res.paymentSuccess());
        assertEquals(OrderStatus.PAYMENT_FAILED, res.order().status());
        assertNull(res.delivery());

        verify(inventoryService, never()).deductStock(anyLong(), anyString(), anyInt());
        verify(cartService, never()).clearCart(anyLong());
        verify(deliveryService, never()).createDeliveryForOrder(any(), anyBoolean());
    }
}

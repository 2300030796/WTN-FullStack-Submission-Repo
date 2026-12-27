package com.ecommerce.order.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.CurrentUserUtil;
import com.ecommerce.order.dto.OrderDtos.*;
import com.ecommerce.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order Service", description = "Checkout orchestration, order history, cancellation, and admin analytics")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Place order from cart with simulated payment processing")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(@Valid @RequestBody CheckoutRequest request) {
        CheckoutResponse result = orderService.checkout(CurrentUserUtil.getCurrentUserId(), request);
        HttpStatus status = result.paymentSuccess() ? HttpStatus.CREATED : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(new ApiResponse<>(result.paymentSuccess(), result.message(), result));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current customer's order history")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getMyOrders() {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getMyOrders(CurrentUserUtil.getCurrentUserId())));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get details of a specific order")
    public ResponseEntity<ApiResponse<OrderDto>> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderById(
                orderId, CurrentUserUtil.getCurrentUserId(), CurrentUserUtil.isAdmin())));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel an eligible order and restore inventory")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.ok("Order cancelled successfully",
                orderService.cancelOrder(orderId, CurrentUserUtil.getCurrentUserId(), CurrentUserUtil.isAdmin())));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all customer orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getAllOrders()));
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: Dashboard KPI metrics and recent orders")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getAdminDashboard()));
    }
}

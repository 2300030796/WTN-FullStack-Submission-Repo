package com.ecommerce.payment.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.payment.dto.PaymentDtos.PaymentDto;
import com.ecommerce.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Service", description = "Simulated payment gateway and transaction records")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "List payment transactions for an order")
    public ResponseEntity<ApiResponse<List<PaymentDto>>> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getPaymentsForOrder(orderId)));
    }

    @GetMapping("/transaction/{transactionId}")
    @Operation(summary = "Lookup payment details by transaction ID")
    public ResponseEntity<ApiResponse<PaymentDto>> getByTransactionId(@PathVariable String transactionId) {
        return ResponseEntity.ok(ApiResponse.ok(paymentService.getByTransactionId(transactionId)));
    }
}

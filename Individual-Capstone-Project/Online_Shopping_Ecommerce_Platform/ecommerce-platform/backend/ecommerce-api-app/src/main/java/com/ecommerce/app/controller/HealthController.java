package com.ecommerce.app.controller;

import com.ecommerce.common.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    @GetMapping
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.ok("NovaKart API is running", Map.of(
                "status", "UP",
                "application", "NovaKart E-Commerce Platform",
                "services", "Auth, Product, Cart, Order, Payment, Inventory, Delivery"
        ));
    }
}

package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.AuthDtos.*;
import com.ecommerce.auth.service.AuthService;
import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.security.CurrentUserUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth Service", description = "Registration, Login, JWT Authentication, User Profile & Addresses")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new customer account")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registration successful", authService.register(request)));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive a JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Login successful", authService.login(request)));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserDto>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getProfile(CurrentUserUtil.getCurrentUserId())));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current authenticated user profile")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated",
                authService.updateProfile(CurrentUserUtil.getCurrentUserId(), request)));
    }

    @GetMapping("/addresses")
    @Operation(summary = "List saved shipping addresses for current customer")
    public ResponseEntity<ApiResponse<List<AddressDto>>> getAddresses() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getUserAddresses(CurrentUserUtil.getCurrentUserId())));
    }

    @PostMapping("/addresses")
    @Operation(summary = "Add a new shipping address")
    public ResponseEntity<ApiResponse<AddressDto>> addAddress(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Address saved",
                        authService.addAddress(CurrentUserUtil.getCurrentUserId(), request)));
    }

    @DeleteMapping("/addresses/{id}")
    @Operation(summary = "Delete a saved shipping address")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long id) {
        authService.deleteAddress(CurrentUserUtil.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted", null));
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: List all registered users")
    public ResponseEntity<ApiResponse<List<UserDto>>> listAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getAllUsers()));
    }
}

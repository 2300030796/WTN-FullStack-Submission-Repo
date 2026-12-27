package com.ecommerce.auth.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = "^[0-9+\\-\\s]{10,15}$", message = "Phone number must be 10-15 digits")
            String phone,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 120)
            String fullName,

            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = "^[0-9+\\-\\s]{10,15}$", message = "Phone number must be 10-15 digits")
            String phone
    ) {}

    public record UserDto(
            Long id,
            String fullName,
            String email,
            String phone,
            String role,
            boolean enabled,
            Instant createdAt
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            UserDto user
    ) {}

    public record AddressRequest(
            @NotBlank(message = "Recipient name is required")
            String recipientName,
            @NotBlank(message = "Phone is required")
            String phone,
            @NotBlank(message = "Street address is required")
            String streetAddress,
            @NotBlank(message = "City is required")
            String city,
            @NotBlank(message = "State is required")
            String state,
            @NotBlank(message = "Postal code is required")
            String postalCode,
            String country,
            boolean defaultAddress
    ) {}

    public record AddressDto(
            Long id,
            String recipientName,
            String phone,
            String streetAddress,
            String city,
            String state,
            String postalCode,
            String country,
            boolean defaultAddress
    ) {}
}

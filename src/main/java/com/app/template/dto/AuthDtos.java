package com.app.template.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {

    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String username,

            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record SignupRequest(
            @NotBlank(message = "Name is required")
            @Size(min = 2, max = 120, message = "Name must be between 2 and 120 characters")
            String name,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 120, message = "Password must be at least 6 characters")
            String password
    ) {}

    public record UserResponse(
            Long id,
            String name,
            String email,
            String role,
            Instant createdAt
    ) {}

    public record AuthResponse(
            boolean success,
            String message,
            String token,
            String role,
            UserResponse user
    ) {}
}

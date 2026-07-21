package com.profresumebuilder.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * All DTOs (Data Transfer Objects) for auth endpoints.
 * Keeps request/response shapes separate from the User model.
 */
public class AuthDto {

    // ── Register Request ─────────────────────────────────────────────────
    public record RegisterRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        String password
    ) {}

    // ── Login Request ────────────────────────────────────────────────────
    public record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email")
        String email,

        @NotBlank(message = "Password is required")
        String password
    ) {}

    // ── Google Auth Request ──────────────────────────────────────────────
    public record GoogleAuthRequest(
        @NotBlank(message = "Google credential token is required")
        String credential
    ) {}

    // ── Auth Response (returned after successful login/register) ─────────
    public record AuthResponse(
        String token,
        String userId,
        String name,
        String email,
        String provider,
        long expiresIn  // milliseconds
    ) {}

    // ── User Profile Response ─────────────────────────────────────────────
    public record UserProfile(
        String id,
        String name,
        String email,
        String provider,
        boolean emailVerified,
        String createdAt
    ) {}
}

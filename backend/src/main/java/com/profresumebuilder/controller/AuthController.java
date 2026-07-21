package com.profresumebuilder.controller;

import com.profresumebuilder.dto.AuthDto;
import com.profresumebuilder.model.User;
import com.profresumebuilder.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * All authentication endpoints.
 * Public: /api/auth/register, /api/auth/login, /api/auth/google
 * Protected: /api/auth/me
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthDto.AuthResponse> register(
            @Valid @RequestBody AuthDto.RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthDto.AuthResponse> login(
            @Valid @RequestBody AuthDto.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    // POST /api/auth/google
    @PostMapping("/google")
    public ResponseEntity<AuthDto.AuthResponse> googleAuth(
            @Valid @RequestBody AuthDto.GoogleAuthRequest req) {
        return ResponseEntity.ok(authService.googleAuth(req));
    }

    // POST /api/auth/demo
    @PostMapping("/demo")
    public ResponseEntity<AuthDto.AuthResponse> demoAuth() {
        return ResponseEntity.ok(authService.demoAuth());
    }

    // GET /api/auth/me  — requires valid JWT
    @GetMapping("/me")
    public ResponseEntity<AuthDto.UserProfile> getProfile(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(authService.getProfile(user.getId()));
    }
}

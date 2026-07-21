package com.profresumebuilder.service;

import java.util.Collections;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.profresumebuilder.dto.AuthDto;
import com.profresumebuilder.exception.ValidationException;
import com.profresumebuilder.model.User;
import com.profresumebuilder.repository.UserRepository;
import com.profresumebuilder.security.JwtUtils;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${jwt.expiration.ms}")
    private long jwtExpirationMs;

    @Value("${google.client.id:}")
    private String googleClientId;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    // ── Register ─────────────────────────────────────────────────────────
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest req) {
        String email = req.email().toLowerCase().trim();

        if (userRepository.existsByEmail(email))
            throw new ValidationException("An account with this email already exists.");

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setProvider(User.AuthProvider.LOCAL);
        user.setEmailVerified(false);

        User saved = userRepository.save(user);
        log.info("New user registered: {}", email);

        return buildResponse(saved);
    }

    // ── Login ─────────────────────────────────────────────────────────────
    public AuthDto.AuthResponse login(AuthDto.LoginRequest req) {
        String email = req.email().toLowerCase().trim();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ValidationException("Invalid email or password."));

        if (user.getProvider() == User.AuthProvider.GOOGLE)
            throw new ValidationException("This account uses Google Sign-In. Please login with Google.");

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash()))
            throw new ValidationException("Invalid email or password.");

        log.info("User logged in: {}", email);
        return buildResponse(user);
    }

    // ── Google OAuth ──────────────────────────────────────────────────────
    public AuthDto.AuthResponse googleAuth(AuthDto.GoogleAuthRequest req) {
        GoogleIdToken.Payload payload = verifyGoogleToken(req.credential());

        String googleId = payload.getSubject();
        String email    = payload.getEmail().toLowerCase().trim();
        String name     = (String) payload.get("name");
        boolean verified = Boolean.TRUE.equals(payload.getEmailVerified());

        // Check if user exists by googleId first, then by email
        Optional<User> existing = userRepository.findByGoogleId(googleId);
        if (existing.isEmpty()) existing = userRepository.findByEmail(email);

        User user;
        if (existing.isPresent()) {
            user = existing.get();
            // Update googleId if logging in via Google for the first time
            if (user.getGoogleId() == null) {
                user.setGoogleId(googleId);
                user.setProvider(User.AuthProvider.GOOGLE);
                user.setEmailVerified(true);
                user = userRepository.save(user);
            }
        } else {
            // New Google user — auto-register
            user = new User();
            user.setName(name != null ? name : email.split("@")[0]);
            user.setEmail(email);
            user.setGoogleId(googleId);
            user.setProvider(User.AuthProvider.GOOGLE);
            user.setEmailVerified(verified);
            user = userRepository.save(user);
            log.info("New Google user registered: {}", email);
        }

        return buildResponse(user);
    }

    // ── Demo auth for local testing when Google is not configured ─────────
    public AuthDto.AuthResponse demoAuth() {
        String demoEmail = "demo@profresumebuilder.com";
        User demoUser = userRepository.findByEmail(demoEmail)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setName("Demo User");
                    newUser.setEmail(demoEmail);
                    newUser.setProvider(User.AuthProvider.LOCAL);
                    newUser.setPasswordHash(passwordEncoder.encode("demo"));
                    newUser.setEmailVerified(true);
                    return userRepository.save(newUser);
                });

        if (demoUser.getProvider() != User.AuthProvider.LOCAL) {
            demoUser.setProvider(User.AuthProvider.LOCAL);
            demoUser.setPasswordHash(passwordEncoder.encode("demo"));
            demoUser.setEmailVerified(true);
            demoUser = userRepository.save(demoUser);
        }

        return buildResponse(demoUser);
    }

    // ── Get Profile ───────────────────────────────────────────────────────
    public AuthDto.UserProfile getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found."));
        return new AuthDto.UserProfile(
                user.getId(), user.getName(), user.getEmail(),
                user.getProvider().name().toLowerCase(),
                user.isEmailVerified(),
                user.getCreatedAt() != null ? user.getCreatedAt().toString() : null
        );
    }

    // ── Private Helpers ───────────────────────────────────────────────────
    private AuthDto.AuthResponse buildResponse(User user) {
        String token = jwtUtils.generateToken(user.getId(), user.getEmail());
        return new AuthDto.AuthResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getProvider().name().toLowerCase(),
                jwtExpirationMs
        );
    }

    private GoogleIdToken.Payload verifyGoogleToken(String credential) {
        if (googleClientId == null || googleClientId.isBlank())
            throw new ValidationException("Google Sign-In is not configured on the server.");
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(credential);
            if (idToken == null)
                throw new ValidationException("Invalid Google credential. Please try again.");

            return idToken.getPayload();
        } catch (ValidationException ve) {
            throw ve;
        } catch (Exception e) {
            log.error("Google token verification failed: {}", e.getMessage());
            throw new ValidationException("Google Sign-In failed. Please try again.");
        }
    }
}

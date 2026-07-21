package com.profresumebuilder.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * User document — stored in ProfResumeBuilder.users collection.
 * Supports two authentication providers:
 *   - LOCAL: email + password (bcrypt hashed)
 *   - GOOGLE: Google OAuth2 (no password stored)
 */
@Document(collection = "users")
public class User {

    @Id
    private String id;

    @NotBlank
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank
    @Email
    @Indexed(unique = true)     // ensures no duplicate emails
    private String email;

    private String passwordHash; // null for Google users

    @Indexed(sparse = true)     // null for local users, indexed for Google
    private String googleId;

    private AuthProvider provider = AuthProvider.LOCAL;

    private boolean emailVerified = false;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum AuthProvider { LOCAL, GOOGLE }

    public User() {}

    // ── Getters & Setters ────────────────────────────────────────────────
    public String getId()              { return id; }
    public void setId(String id)       { this.id = id; }

    public String getName()            { return name; }
    public void setName(String name)   { this.name = name; }

    public String getEmail()           { return email; }
    public void setEmail(String email) { this.email = email.toLowerCase().trim(); }

    public String getPasswordHash()                    { return passwordHash; }
    public void setPasswordHash(String passwordHash)   { this.passwordHash = passwordHash; }

    public String getGoogleId()              { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }

    public AuthProvider getProvider()              { return provider; }
    public void setProvider(AuthProvider provider) { this.provider = provider; }

    public boolean isEmailVerified()                   { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

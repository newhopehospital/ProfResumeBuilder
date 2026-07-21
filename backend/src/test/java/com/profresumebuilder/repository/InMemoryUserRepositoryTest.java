package com.profresumebuilder.repository;

import com.profresumebuilder.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryUserRepositoryTest {

    @Test
    void savesAndFindsUsersByEmail() {
        InMemoryUserRepository repository = new InMemoryUserRepository();

        User user = new User();
        user.setName("Demo User");
        user.setEmail("demo@example.com");

        User saved = repository.save(user);

        assertTrue(saved.getId() != null && !saved.getId().isBlank());
        assertTrue(repository.existsByEmail("demo@example.com"));
        assertEquals("demo@example.com", repository.findByEmail("demo@example.com").orElseThrow().getEmail());
    }

    @Test
    void findsUsersByGoogleIdForLocalFallbackBehavior() {
        InMemoryUserRepository repository = new InMemoryUserRepository();

        User user = new User();
        user.setName("Google User");
        user.setEmail("google@example.com");
        user.setGoogleId("google-123");

        User saved = repository.save(user);

        assertEquals(saved.getId(), repository.findByGoogleId("google-123").orElseThrow().getId());
    }
}

package com.profresumebuilder.repository;

import com.profresumebuilder.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersById = new ConcurrentHashMap<>();
    private final Map<String, String> emailIndex = new ConcurrentHashMap<>();
    private final Map<String, String> googleIdIndex = new ConcurrentHashMap<>();

    @Override
    public <S extends User> S save(S entity) {
        if (entity == null) {
            throw new IllegalArgumentException("User must not be null");
        }

        String id = entity.getId();
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
            entity.setId(id);
        }

        User existing = usersById.get(id);
        if (existing != null) {
            removeIndexes(existing);
        }

        usersById.put(id, entity);
        index(entity);
        return entity;
    }

    @Override
    public <S extends User> Iterable<S> saveAll(Iterable<S> entities) {
        List<S> saved = new ArrayList<>();
        for (S entity : entities) {
            saved.add(save(entity));
        }
        return saved;
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(usersById.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return usersById.containsKey(id);
    }

    @Override
    public Iterable<User> findAll() {
        return new ArrayList<>(usersById.values());
    }

    @Override
    public Iterable<User> findAllById(Iterable<String> ids) {
        List<User> results = new ArrayList<>();
        for (String id : ids) {
            User user = usersById.get(id);
            if (user != null) {
                results.add(user);
            }
        }
        return results;
    }

    @Override
    public long count() {
        return usersById.size();
    }

    @Override
    public void deleteById(String id) {
        User existing = usersById.remove(id);
        if (existing != null) {
            removeIndexes(existing);
        }
    }

    @Override
    public void delete(User entity) {
        if (entity != null) {
            deleteById(entity.getId());
        }
    }

    @Override
    public void deleteAllById(Iterable<String> ids) {
        for (String id : ids) {
            deleteById(id);
        }
    }

    @Override
    public void deleteAll(Iterable<? extends User> entities) {
        for (User entity : entities) {
            delete(entity);
        }
    }

    @Override
    public void deleteAll() {
        usersById.clear();
        emailIndex.clear();
        googleIdIndex.clear();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }

        String id = emailIndex.get(normalize(email));
        return Optional.ofNullable(id).map(usersById::get);
    }

    @Override
    public Optional<User> findByGoogleId(String googleId) {
        if (googleId == null) {
            return Optional.empty();
        }

        String id = googleIdIndex.get(googleId);
        return Optional.ofNullable(id).map(usersById::get);
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    private void index(User user) {
        if (user.getEmail() != null) {
            emailIndex.put(normalize(user.getEmail()), user.getId());
        }
        if (user.getGoogleId() != null) {
            googleIdIndex.put(user.getGoogleId(), user.getId());
        }
    }

    private void removeIndexes(User user) {
        if (user.getEmail() != null) {
            emailIndex.remove(normalize(user.getEmail()), user.getId());
        }
        if (user.getGoogleId() != null) {
            googleIdIndex.remove(user.getGoogleId(), user.getId());
        }
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}

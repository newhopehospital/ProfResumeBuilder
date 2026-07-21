package com.profresumebuilder.repository;

import com.profresumebuilder.model.Resume;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryResumeRepository implements ResumeRepository {

    private final Map<String, Resume> resumesById = new ConcurrentHashMap<>();

    @Override
    public <S extends Resume> S save(S entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Resume must not be null");
        }

        String id = entity.getId();
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
            entity.setId(id);
        }

        resumesById.put(id, entity);
        return entity;
    }

    @Override
    public <S extends Resume> Iterable<S> saveAll(Iterable<S> entities) {
        List<S> saved = new ArrayList<>();
        for (S entity : entities) {
            saved.add(save(entity));
        }
        return saved;
    }

    @Override
    public Optional<Resume> findById(String id) {
        return Optional.ofNullable(resumesById.get(id));
    }

    @Override
    public boolean existsById(String id) {
        return resumesById.containsKey(id);
    }

    @Override
    public Iterable<Resume> findAll() {
        return new ArrayList<>(resumesById.values());
    }

    @Override
    public Iterable<Resume> findAllById(Iterable<String> ids) {
        List<Resume> results = new ArrayList<>();
        for (String id : ids) {
            Resume resume = resumesById.get(id);
            if (resume != null) {
                results.add(resume);
            }
        }
        return results;
    }

    @Override
    public long count() {
        return resumesById.size();
    }

    @Override
    public void deleteById(String id) {
        resumesById.remove(id);
    }

    @Override
    public void delete(Resume entity) {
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
    public void deleteAll(Iterable<? extends Resume> entities) {
        for (Resume entity : entities) {
            delete(entity);
        }
    }

    @Override
    public void deleteAll() {
        resumesById.clear();
    }

    @Override
    public List<Resume> findByTitleContainingIgnoreCase(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>(resumesById.values());
        }

        String normalized = keyword.toLowerCase();
        return resumesById.values().stream()
                .filter(resume -> resume.getTitle() != null && resume.getTitle().toLowerCase().contains(normalized))
                .toList();
    }

    @Override
    public List<Resume> findByPersonalInfoEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }

        String normalized = email.toLowerCase();
        return resumesById.values().stream()
                .filter(resume -> resume.getPersonalInfo() != null && normalized.equals(resume.getPersonalInfo().getEmail().toLowerCase()))
                .toList();
    }

    @Override
    public List<Resume> findByUserIdOrderByUpdatedAtDesc(String userId) {
        return resumesById.values().stream()
                .filter(resume -> userId == null || userId.equals(resume.getUserId()))
                .sorted(Comparator.comparing(Resume::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public long countByUserId(String userId) {
        return resumesById.values().stream()
                .filter(resume -> userId == null || userId.equals(resume.getUserId()))
                .count();
    }
}

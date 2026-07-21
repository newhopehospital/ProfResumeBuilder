package com.profresumebuilder.repository;

import com.profresumebuilder.model.Resume;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends CrudRepository<Resume, String> {

    List<Resume> findByTitleContainingIgnoreCase(String keyword);

    List<Resume> findByPersonalInfoEmail(String email);

    List<Resume> findByUserIdOrderByUpdatedAtDesc(String userId);

    long countByUserId(String userId);
}

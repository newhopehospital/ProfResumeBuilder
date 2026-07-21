package com.profresumebuilder.controller;

import com.profresumebuilder.model.*;
import com.profresumebuilder.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    public ResumeController(ResumeService resumeService) { this.resumeService = resumeService; }

    private String uid(User user) { return user != null ? user.getId() : null; }

    @PostMapping
    public ResponseEntity<Resume> create(@RequestBody Map<String,String> body, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.createResume(body.getOrDefault("title","My Resume"), uid(user)));
    }

    @GetMapping
    public ResponseEntity<List<Resume>> list(@RequestParam(required=false) String search, @AuthenticationPrincipal User user) {
        if (uid(user) != null) return ResponseEntity.ok(resumeService.getResumesByUser(uid(user)));
        if (search != null && !search.trim().isEmpty()) return ResponseEntity.ok(resumeService.searchByTitle(search.trim()));
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resume> get(@PathVariable String id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.getResumeByIdAndUser(id, uid(user)));
    }

    @PutMapping("/{id}/title")
    public ResponseEntity<Resume> title(@PathVariable String id, @RequestBody Map<String,String> body, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.updateTitle(id, body.get("title"), uid(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id, @AuthenticationPrincipal User user) {
        resumeService.deleteResume(id, uid(user)); return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Resume> saveFull(@PathVariable String id, @RequestBody Resume r, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveFullResume(id, r, uid(user)));
    }

    @PutMapping("/{id}/personal-info")
    public ResponseEntity<Resume> personalInfo(@PathVariable String id, @Valid @RequestBody PersonalInfo info, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.savePersonalInfo(id, info, uid(user)));
    }

    @PutMapping("/{id}/experiences")
    public ResponseEntity<Resume> experiences(@PathVariable String id, @RequestBody List<@Valid Experience> list, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveExperiences(id, list, uid(user)));
    }

    @PostMapping("/{id}/experiences")
    public ResponseEntity<Resume> addExp(@PathVariable String id, @Valid @RequestBody Experience e, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.addExperience(id, e, uid(user)));
    }

    @DeleteMapping("/{id}/experiences/{index}")
    public ResponseEntity<Resume> removeExp(@PathVariable String id, @PathVariable int index, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.removeExperience(id, index, uid(user)));
    }

    @PutMapping("/{id}/educations")
    public ResponseEntity<Resume> educations(@PathVariable String id, @RequestBody List<@Valid Education> list, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveEducations(id, list, uid(user)));
    }

    @PostMapping("/{id}/educations")
    public ResponseEntity<Resume> addEdu(@PathVariable String id, @Valid @RequestBody Education e, @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.addEducation(id, e, uid(user)));
    }

    @DeleteMapping("/{id}/educations/{index}")
    public ResponseEntity<Resume> removeEdu(@PathVariable String id, @PathVariable int index, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.removeEducation(id, index, uid(user)));
    }

    @PutMapping("/{id}/skills")
    public ResponseEntity<Resume> skills(@PathVariable String id, @RequestBody List<@Valid Skill> list, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveSkills(id, list, uid(user)));
    }

    @PutMapping("/{id}/signature")
    public ResponseEntity<Resume> signature(@PathVariable String id, @Valid @RequestBody Signature sig, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveSignature(id, sig, uid(user)));
    }

    @DeleteMapping("/{id}/signature")
    public ResponseEntity<Resume> removeSig(@PathVariable String id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.removeSignature(id, uid(user)));
    }

    @PutMapping("/{id}/settings")
    public ResponseEntity<Resume> settings(@PathVariable String id, @RequestBody ResumeSettings s, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resumeService.saveSettings(id, s, uid(user)));
    }
}

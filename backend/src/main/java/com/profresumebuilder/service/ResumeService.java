package com.profresumebuilder.service;

import com.profresumebuilder.exception.ResourceNotFoundException;
import com.profresumebuilder.exception.ValidationException;
import com.profresumebuilder.model.*;
import com.profresumebuilder.repository.ResumeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeService.class);
    private final ResumeRepository resumeRepository;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    // ── Helper — ensures resume belongs to requesting user ───────────────
    private Resume getOwnedResume(String id, String userId) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", id));
        // If resume has no userId yet (Phase 1 resumes) allow access; otherwise enforce ownership
        if (resume.getUserId() != null && !resume.getUserId().equals(userId))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied.");
        return resume;
    }

    // ── Resume CRUD ───────────────────────────────────────────────────────
    public Resume createResume(String title, String userId) {
        if (title == null || title.trim().length() < 2)
            throw new ValidationException("Resume title must be at least 2 characters");
        Resume resume = new Resume();
        resume.setTitle(title.trim());
        resume.setUserId(userId);
        Resume saved = resumeRepository.save(resume);
        log.info("Resume created: {} for user: {}", saved.getId(), userId);
        return saved;
    }

    public List<Resume> getResumesByUser(String userId) {
        return resumeRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public List<Resume> getAllResumes() { return resumeRepository.findAll(); }

    public Resume getResumeById(String id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", id));
    }

    public Resume getResumeByIdAndUser(String id, String userId) {
        return getOwnedResume(id, userId);
    }

    public List<Resume> searchByTitle(String keyword) {
        return resumeRepository.findByTitleContainingIgnoreCase(keyword);
    }

    public Resume updateTitle(String id, String title, String userId) {
        Resume resume = getOwnedResume(id, userId);
        if (title == null || title.trim().length() < 2)
            throw new ValidationException("Title must be at least 2 characters");
        resume.setTitle(title.trim());
        return resumeRepository.save(resume);
    }

    public void deleteResume(String id, String userId) {
        resumeRepository.delete(getOwnedResume(id, userId));
        log.info("Resume deleted: {}", id);
    }

    // ── Sections ──────────────────────────────────────────────────────────
    public Resume savePersonalInfo(String id, PersonalInfo info, String userId) {
        Resume resume = getOwnedResume(id, userId);
        validateUrls(info);
        resume.setPersonalInfo(info);
        return resumeRepository.save(resume);
    }

    public Resume saveExperiences(String id, List<Experience> experiences, String userId) {
        Resume resume = getOwnedResume(id, userId);
        experiences.forEach(this::validateExperience);
        resume.setExperiences(experiences);
        return resumeRepository.save(resume);
    }

    public Resume addExperience(String id, Experience experience, String userId) {
        Resume resume = getOwnedResume(id, userId);
        validateExperience(experience);
        if (resume.getExperiences() == null) resume.setExperiences(new ArrayList<>());
        resume.getExperiences().add(experience);
        return resumeRepository.save(resume);
    }

    public Resume removeExperience(String id, int index, String userId) {
        Resume resume = getOwnedResume(id, userId);
        if (resume.getExperiences() == null || index >= resume.getExperiences().size())
            throw new ValidationException("Experience at index " + index + " not found");
        resume.getExperiences().remove(index);
        return resumeRepository.save(resume);
    }

    public Resume saveEducations(String id, List<Education> educations, String userId) {
        Resume resume = getOwnedResume(id, userId);
        educations.forEach(this::validateEducation);
        resume.setEducations(educations);
        return resumeRepository.save(resume);
    }

    public Resume addEducation(String id, Education education, String userId) {
        Resume resume = getOwnedResume(id, userId);
        validateEducation(education);
        if (resume.getEducations() == null) resume.setEducations(new ArrayList<>());
        resume.getEducations().add(education);
        return resumeRepository.save(resume);
    }

    public Resume removeEducation(String id, int index, String userId) {
        Resume resume = getOwnedResume(id, userId);
        if (resume.getEducations() == null || index >= resume.getEducations().size())
            throw new ValidationException("Education at index " + index + " not found");
        resume.getEducations().remove(index);
        return resumeRepository.save(resume);
    }

    public Resume saveSkills(String id, List<Skill> skills, String userId) {
        Resume resume = getOwnedResume(id, userId);
        validateSkills(skills);
        skills.forEach(s -> s.setName(normalizeName(s.getName())));
        resume.setSkills(skills);
        return resumeRepository.save(resume);
    }

    public Resume saveSignature(String id, Signature signature, String userId) {
        Resume resume = getOwnedResume(id, userId);
        validateSignature(signature);
        if (signature.isShowDate() && (signature.getDateLabel() == null || signature.getDateLabel().isBlank()))
            signature.setDateLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        resume.setSignature(signature);
        return resumeRepository.save(resume);
    }

    public Resume removeSignature(String id, String userId) {
        Resume resume = getOwnedResume(id, userId);
        resume.setSignature(null);
        return resumeRepository.save(resume);
    }

    public Resume saveSettings(String id, ResumeSettings settings, String userId) {
        Resume resume = getOwnedResume(id, userId);
        if (settings == null) settings = new ResumeSettings();
        List<String> validTemplates = List.of("executive","modern","creative","minimal","ats");
        if (settings.getTemplateId() == null || !validTemplates.contains(settings.getTemplateId()))
            settings.setTemplateId("modern");
        if (settings.getPrimaryColor() == null || !settings.getPrimaryColor().matches("^#[0-9A-Fa-f]{6}$"))
            settings.setPrimaryColor("#1E3A8A");
        if (settings.getAccentColor() == null || !settings.getAccentColor().matches("^#[0-9A-Fa-f]{6}$"))
            settings.setAccentColor("#F5A623");
        resume.setSettings(settings);
        return resumeRepository.save(resume);
    }

    public Resume saveFullResume(String id, Resume incoming, String userId) {
        Resume resume = getOwnedResume(id, userId);
        if (incoming.getTitle()       != null) resume.setTitle(incoming.getTitle());
        if (incoming.getPersonalInfo() != null) { validateUrls(incoming.getPersonalInfo()); resume.setPersonalInfo(incoming.getPersonalInfo()); }
        if (incoming.getExperiences()  != null) { incoming.getExperiences().forEach(this::validateExperience); resume.setExperiences(incoming.getExperiences()); }
        if (incoming.getEducations()   != null) { incoming.getEducations().forEach(this::validateEducation); resume.setEducations(incoming.getEducations()); }
        if (incoming.getSkills()       != null) { validateSkills(incoming.getSkills()); incoming.getSkills().forEach(s -> s.setName(normalizeName(s.getName()))); resume.setSkills(incoming.getSkills()); }
        if (incoming.getSignature()    != null) { validateSignature(incoming.getSignature()); resume.setSignature(incoming.getSignature()); }
        if (incoming.getSettings()     != null) resume.setSettings(incoming.getSettings());
        return resumeRepository.save(resume);
    }

    // ── Validators ────────────────────────────────────────────────────────
    private void validateUrls(PersonalInfo info) {
        if (info.getLinkedIn() != null && !info.getLinkedIn().isBlank() && !info.getLinkedIn().toLowerCase().contains("linkedin.com"))
            throw new ValidationException("LinkedIn URL must be a valid LinkedIn link");
        if (info.getGithub() != null && !info.getGithub().isBlank() && !info.getGithub().toLowerCase().contains("github.com"))
            throw new ValidationException("GitHub URL must be a valid GitHub link");
    }

    private void validateExperience(Experience e) {
        if (!e.isCurrentlyWorking() && (e.getEndDate() == null || e.getEndDate().isBlank()))
            throw new ValidationException("End date is required, or set 'currentlyWorking' to true.");
        if (e.isCurrentlyWorking() && e.getEndDate() != null && !e.getEndDate().isBlank())
            throw new ValidationException("End date should not be set when 'currentlyWorking' is true.");
        if (e.getDescription() != null && e.getDescription().trim().length() < 20)
            throw new ValidationException("Job description must be at least 20 characters.");
    }

    private void validateEducation(Education e) {
        int currentYear = Year.now().getValue();
        if (e.getStartYear() != null && e.getStartYear() > currentYear)
            throw new ValidationException("Start year cannot be in the future.");
        if (!e.isCurrentlyStudying() && e.getEndYear() == null)
            throw new ValidationException("End year is required, or set 'currentlyStudying' to true.");
        if (e.getEndYear() != null && e.getStartYear() != null && e.getEndYear() < e.getStartYear())
            throw new ValidationException("End year cannot be before start year.");
        if (e.getGpa() != null && (e.getGpa() < 0.0 || e.getGpa() > 4.0))
            throw new ValidationException("GPA must be between 0.0 and 4.0.");
    }

    private void validateSkills(List<Skill> skills) {
        List<String> seen = new ArrayList<>();
        for (Skill s : skills) {
            String name = normalizeName(s.getName());
            if (seen.stream().anyMatch(n -> n.equalsIgnoreCase(name)))
                throw new ValidationException("Duplicate skill: '" + name + "'");
            seen.add(name);
        }
    }

    private void validateSignature(Signature sig) {
        if (sig.getSignatureType() == SignatureType.TYPED) {
            if (sig.getSignatoryName() == null || sig.getSignatoryName().isBlank())
                throw new ValidationException("Signatory name is required for a TYPED signature.");
        } else if (sig.getSignatureType() == SignatureType.IMAGE) {
            if (sig.getImageData() == null || sig.getImageData().isBlank())
                throw new ValidationException("Image data is required for an IMAGE signature.");
        }
    }

    private String normalizeName(String name) {
        if (name == null) return null;
        String[] words = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(Character.toUpperCase(w.charAt(0)));
            if (w.length() > 1) sb.append(w.substring(1).toLowerCase());
        }
        return sb.toString();
    }
}

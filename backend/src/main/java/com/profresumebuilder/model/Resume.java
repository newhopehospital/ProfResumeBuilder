package com.profresumebuilder.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "resumes")
public class Resume {

    @Id
    private String id;

    // ✅ Phase 2 — links resume to its owner
    @Indexed
    private String userId;

    @NotBlank(message = "Resume title is required")
    @Size(min = 2, max = 100)
    @Indexed
    private String title;

    @Valid private PersonalInfo personalInfo;
    @Valid private List<Experience> experiences = new ArrayList<>();
    @Valid private List<Education>  educations  = new ArrayList<>();
    @Valid private List<Skill>      skills      = new ArrayList<>();
    @Valid private Signature        signature;
           private ResumeSettings  settings    = new ResumeSettings();

    @CreatedDate  private LocalDateTime createdAt;
    @LastModifiedDate private LocalDateTime updatedAt;

    public Resume() {}

    public String getId()            { return id; }
    public void setId(String id)     { this.id = id; }
    public String getUserId()        { return userId; }
    public void setUserId(String u)  { this.userId = u; }
    public String getTitle()         { return title; }
    public void setTitle(String t)   { this.title = t; }
    public PersonalInfo getPersonalInfo()                   { return personalInfo; }
    public void setPersonalInfo(PersonalInfo p)             { this.personalInfo = p; }
    public List<Experience> getExperiences()                { return experiences; }
    public void setExperiences(List<Experience> e)          { this.experiences = e; }
    public List<Education> getEducations()                  { return educations; }
    public void setEducations(List<Education> e)            { this.educations = e; }
    public List<Skill> getSkills()                          { return skills; }
    public void setSkills(List<Skill> s)                    { this.skills = s; }
    public Signature getSignature()                         { return signature; }
    public void setSignature(Signature s)                   { this.signature = s; }
    public ResumeSettings getSettings()                     { return settings; }
    public void setSettings(ResumeSettings s)               { this.settings = s; }
    public LocalDateTime getCreatedAt()                     { return createdAt; }
    public LocalDateTime getUpdatedAt()                     { return updatedAt; }
}

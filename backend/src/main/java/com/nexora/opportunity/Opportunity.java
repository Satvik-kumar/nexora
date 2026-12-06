package com.nexora.opportunity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "opportunities")
public class Opportunity {
    @Id
    private UUID id;
    @Column(name = "poster_id", nullable = false)
    private UUID posterId;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String company;
    @Column(name = "opportunity_type", nullable = false)
    private String opportunityType; // JOB, INTERNSHIP, REFERRAL, PROJECT, GIG, SCHOLARSHIP
    @Column(name = "work_mode", nullable = false)
    private String workMode; // REMOTE, ONSITE, HYBRID
    @Column(nullable = false)
    private String location;
    @Column(name = "experience_range")
    private String experienceRange;
    private String skills;
    @Column(nullable = false)
    private String description;
    @Column(name = "application_url")
    private String applicationUrl;
    @Column(name = "verified_poster", nullable = false)
    private boolean verifiedPoster;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getPosterId() { return posterId; }
    public void setPosterId(UUID posterId) { this.posterId = posterId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getOpportunityType() { return opportunityType; }
    public void setOpportunityType(String opportunityType) { this.opportunityType = opportunityType; }
    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getExperienceRange() { return experienceRange; }
    public void setExperienceRange(String experienceRange) { this.experienceRange = experienceRange; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getApplicationUrl() { return applicationUrl; }
    public void setApplicationUrl(String applicationUrl) { this.applicationUrl = applicationUrl; }
    public boolean isVerifiedPoster() { return verifiedPoster; }
    public void setVerifiedPoster(boolean verifiedPoster) { this.verifiedPoster = verifiedPoster; }
    public Instant getCreatedAt() { return createdAt; }
}

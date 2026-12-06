package com.nexora.user;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    private String headline;
    @Column(name = "institution_or_company")
    private String institutionOrCompany;
    private String city;
    private String locality;
    private String skills;
    private String interests;
    @Column(name = "avatar_url")
    private String avatarUrl;
    @Column(name = "reputation_score", nullable = false)
    private int reputationScore = 0;

    @Column(name = "show_institution", nullable = false)
    private boolean showInstitution = true;
    @Column(name = "show_locality", nullable = false)
    private boolean showLocality = true;
    @Column(name = "show_mobile", nullable = false)
    private boolean showMobile = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getInstitutionOrCompany() { return institutionOrCompany; }
    public void setInstitutionOrCompany(String institutionOrCompany) { this.institutionOrCompany = institutionOrCompany; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public int getReputationScore() { return reputationScore; }
    public void setReputationScore(int reputationScore) { this.reputationScore = reputationScore; }
    public boolean isShowInstitution() { return showInstitution; }
    public void setShowInstitution(boolean showInstitution) { this.showInstitution = showInstitution; }
    public boolean isShowLocality() { return showLocality; }
    public void setShowLocality(boolean showLocality) { this.showLocality = showLocality; }
    public boolean isShowMobile() { return showMobile; }
    public void setShowMobile(boolean showMobile) { this.showMobile = showMobile; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

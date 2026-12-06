package com.nexora.referral;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "referral_requests")
public class ReferralRequest {
    @Id
    private UUID id;
    @Column(name = "requester_id", nullable = false)
    private UUID requesterId;
    @Column(name = "referrer_id")
    private UUID referrerId;
    @Column(nullable = false)
    private String company;
    @Column(name = "role_title", nullable = false)
    private String roleTitle;
    @Column(name = "resume_url")
    private String resumeUrl;
    @Column(name = "relevance_note", nullable = false)
    private String relevanceNote;
    @Column(nullable = false)
    private String status = "REQUESTED"; // REQUESTED, VIEWED, ACCEPTED, REFERRED, INTERVIEW, OUTCOME, DECLINED
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRequesterId() { return requesterId; }
    public void setRequesterId(UUID requesterId) { this.requesterId = requesterId; }
    public UUID getReferrerId() { return referrerId; }
    public void setReferrerId(UUID referrerId) { this.referrerId = referrerId; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    public String getRelevanceNote() { return relevanceNote; }
    public void setRelevanceNote(String relevanceNote) { this.relevanceNote = relevanceNote; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

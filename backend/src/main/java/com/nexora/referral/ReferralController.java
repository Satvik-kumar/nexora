package com.nexora.referral;

import com.nexora.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/referrals")
public class ReferralController {

    private final ReferralRepository repository;

    public ReferralController(ReferralRepository repository) {
        this.repository = repository;
    }

    public record CreateReferralRequest(
        @NotBlank String company,
        @NotBlank String roleTitle,
        String resumeUrl,
        @NotBlank String relevanceNote,
        UUID referrerId
    ) {}

    public record UpdateStatusRequest(@NotBlank String status) {}

    @GetMapping
    public ApiResponse<List<ReferralRequest>> myReferrals(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        return ApiResponse.ok(repository.findByRequesterIdOrReferrerIdOrderByCreatedAtDesc(userId, userId));
    }

    @PostMapping
    public ApiResponse<ReferralRequest> create(Authentication auth, @Valid @RequestBody CreateReferralRequest req) {
        ReferralRequest rr = new ReferralRequest();
        rr.setId(UUID.randomUUID());
        rr.setRequesterId(UUID.fromString(auth.getName()));
        rr.setReferrerId(req.referrerId());
        rr.setCompany(req.company());
        rr.setRoleTitle(req.roleTitle());
        rr.setResumeUrl(req.resumeUrl());
        rr.setRelevanceNote(req.relevanceNote());
        return ApiResponse.ok("Referral request submitted", repository.save(rr));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ReferralRequest> updateStatus(
        @PathVariable UUID id,
        Authentication auth,
        @Valid @RequestBody UpdateStatusRequest req
    ) {
        ReferralRequest rr = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Referral not found"));
        UUID userId = UUID.fromString(auth.getName());
        if (rr.getReferrerId() == null || !rr.getReferrerId().equals(userId)) {
            throw new SecurityException("Only the selected referrer can update this request");
        }
        String status = req.status().toUpperCase(Locale.ROOT);
        if (!List.of("VIEWED", "ACCEPTED", "DECLINED", "REFERRED", "INTERVIEW", "OUTCOME").contains(status)) {
            throw new IllegalArgumentException("Invalid referral status");
        }
        rr.setStatus(status);
        rr.setUpdatedAt(Instant.now());
        return ApiResponse.ok("Status updated", repository.save(rr));
    }
}

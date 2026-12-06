package com.nexora.opportunity;

import com.nexora.common.ApiResponse;
import com.nexora.user.User;
import com.nexora.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/opportunities")
public class OpportunityController {

    private final OpportunityRepository repository;
    private final UserRepository userRepository;

    public OpportunityController(OpportunityRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public record CreateOpportunityRequest(
        @NotBlank String title,
        @NotBlank String company,
        @NotBlank String opportunityType,
        @NotBlank String workMode,
        @NotBlank String location,
        String experienceRange,
        String skills,
        @NotBlank String description,
        String applicationUrl
    ) {}

    @GetMapping
    public ApiResponse<List<Opportunity>> list(@RequestParam(required = false) String type) {
        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            return ApiResponse.ok(repository.findByOpportunityTypeOrderByCreatedAtDesc(type.toUpperCase()));
        }
        return ApiResponse.ok(repository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping
    public ApiResponse<Opportunity> create(Authentication auth, @Valid @RequestBody CreateOpportunityRequest req) {
        Opportunity opp = new Opportunity();
        opp.setId(UUID.randomUUID());
        opp.setPosterId(UUID.fromString(auth.getName()));
        opp.setTitle(req.title());
        opp.setCompany(req.company());
        opp.setOpportunityType(req.opportunityType().toUpperCase());
        opp.setWorkMode(req.workMode().toUpperCase());
        opp.setLocation(req.location());
        opp.setExperienceRange(req.experienceRange());
        opp.setSkills(req.skills());
        opp.setDescription(req.description());
        opp.setApplicationUrl(req.applicationUrl());
        User poster = userRepository.findById(opp.getPosterId())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        boolean eligibleRole = poster.getRole().equals("PROFESSIONAL") || poster.getRole().equals("EMPLOYER");
        opp.setVerifiedPoster(eligibleRole && poster.getVerificationStatus().equals("VERIFIED"));
        return ApiResponse.ok("Opportunity created", repository.save(opp));
    }
}

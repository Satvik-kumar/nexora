package com.nexora.user;

import com.nexora.common.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;

    public ProfileController(UserRepository userRepository, UserProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public record UpdateProfileRequest(
        String headline,
        String institutionOrCompany,
        String city,
        String locality,
        String skills,
        String interests,
        Boolean showInstitution,
        Boolean showLocality,
        Boolean showMobile
    ) {}

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> getMyProfile(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        UserProfile profile = profileRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Profile not found"));
        return ApiResponse.ok(Map.of(
            "id", user.getId(),
            "fullName", user.getFullName(),
            "email", user.getEmail(),
            "role", user.getRole(),
            "verificationStatus", user.getVerificationStatus(),
            "profile", profile
        ));
    }

    @PutMapping("/me")
    public ApiResponse<UserProfile> updateMyProfile(Authentication auth, @RequestBody UpdateProfileRequest req) {
        UUID userId = UUID.fromString(auth.getName());
        UserProfile profile = profileRepository.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Profile not found"));
        if (req.headline() != null) profile.setHeadline(req.headline());
        if (req.institutionOrCompany() != null) profile.setInstitutionOrCompany(req.institutionOrCompany());
        if (req.city() != null) profile.setCity(req.city());
        if (req.locality() != null) profile.setLocality(req.locality());
        if (req.skills() != null) profile.setSkills(req.skills());
        if (req.interests() != null) profile.setInterests(req.interests());
        if (req.showInstitution() != null) profile.setShowInstitution(req.showInstitution());
        if (req.showLocality() != null) profile.setShowLocality(req.showLocality());
        if (req.showMobile() != null) profile.setShowMobile(req.showMobile());
        profile.setUpdatedAt(Instant.now());
        return ApiResponse.ok("Profile updated", profileRepository.save(profile));
    }
}

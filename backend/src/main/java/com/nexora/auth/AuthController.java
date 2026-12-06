package com.nexora.auth;

import com.nexora.common.ApiResponse;
import com.nexora.user.User;
import com.nexora.user.UserProfile;
import com.nexora.user.UserProfileRepository;
import com.nexora.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Set<String> REGISTERABLE_ROLES = Set.of(
        "STUDENT",
        "PROFESSIONAL",
        "MENTOR",
        "INSTITUTION",
        "EMPLOYER",
        "LOCAL_PARTNER"
    );

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final boolean otpDevMode;
    private final String otpDevCode;

    public AuthController(
        UserRepository userRepository,
        UserProfileRepository profileRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        @Value("${nexora.otp.dev-mode}") boolean otpDevMode,
        @Value("${nexora.otp.dev-code}") String otpDevCode
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpDevMode = otpDevMode;
        this.otpDevCode = otpDevCode;
    }

    public record RegisterRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank String mobile,
        @NotBlank String password,
        @NotBlank String role
    ) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record VerifyOtpRequest(@Email @NotBlank String email, @NotBlank String code) {}

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest req) {
        if (!otpDevMode) {
            throw new OtpDeliveryUnavailableException();
        }
        String role = req.role().toUpperCase(Locale.ROOT);
        if (!REGISTERABLE_ROLES.contains(role)) {
            throw new IllegalArgumentException("Invalid role");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (userRepository.existsByMobile(req.mobile())) {
            throw new IllegalArgumentException("Mobile already registered");
        }
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(req.fullName());
        user.setEmail(req.email().toLowerCase());
        user.setMobile(req.mobile());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user.setOtpVerified(false);
        userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setId(UUID.randomUUID());
        profile.setUserId(user.getId());
        profile.setHeadline(role + " on Nexora");
        profileRepository.save(profile);

        return ApiResponse.ok(
            otpDevMode ? "Registered. Dev mode OTP is " + otpDevCode : "Registered. Please verify OTP.",
            Map.of("userId", user.getId(), "email", user.getEmail(), "otpDevMode", otpDevMode)
        );
    }

    @PostMapping("/verify-otp")
    public ApiResponse<Map<String, Object>> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        User user = userRepository.findByEmail(req.email().toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!otpDevMode || !otpDevCode.equals(req.code())) {
            throw new IllegalArgumentException("Invalid OTP code");
        }
        user.setOtpVerified(true);
        userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        return ApiResponse.ok("OTP verified", Map.of(
            "accessToken", accessToken,
            "refreshToken", refreshToken,
            "user", Map.of("id", user.getId(), "fullName", user.getFullName(), "email", user.getEmail(), "role", user.getRole())
        ));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        User user = userRepository.findByEmail(req.email().toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (user.isSuspended()) {
            throw new SecurityException("Account is suspended");
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        return ApiResponse.ok("Login successful", Map.of(
            "accessToken", accessToken,
            "refreshToken", refreshToken,
            "user", Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "verificationStatus", user.getVerificationStatus()
            )
        ));
    }
}

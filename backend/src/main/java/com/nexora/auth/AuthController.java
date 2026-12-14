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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Map;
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
    private final boolean otpBypassEnabled;

    public AuthController(
        UserRepository userRepository,
        UserProfileRepository profileRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        @Value("${nexora.otp.dev-mode}") boolean otpDevMode,
        @Value("${nexora.otp.dev-code}") String otpDevCode,
        @Value("${nexora.otp.bypass-enabled:false}") boolean otpBypassEnabled
    ) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpDevMode = otpDevMode;
        this.otpDevCode = otpDevCode;
        this.otpBypassEnabled = otpBypassEnabled;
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
    @Transactional
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest req) {
        if (!otpDevMode && !otpBypassEnabled) {
            throw new OtpDeliveryUnavailableException();
        }
        String role = req.role().toUpperCase(Locale.ROOT);
        if (!REGISTERABLE_ROLES.contains(role)) {
            throw new IllegalArgumentException("Invalid role");
        }
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        String mobile = req.mobile().trim();
        if (userRepository.existsByMobile(mobile)) {
            throw new IllegalArgumentException("Mobile already registered");
        }
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(req.fullName());
        user.setEmail(email);
        user.setMobile(mobile);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user.setOtpVerified(otpBypassEnabled);
        userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setId(UUID.randomUUID());
        profile.setUserId(user.getId());
        profile.setHeadline(role + " on Nexora");
        profileRepository.save(profile);

        if (otpBypassEnabled) {
            String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
            String refreshToken = jwtService.generateRefreshToken(user.getId());
            return ApiResponse.ok("Account created and signed in.",
                Map.of("otpRequired", false, "accessToken", accessToken, "refreshToken", refreshToken,
                    "user", Map.of("id", user.getId(), "fullName", user.getFullName(),
                        "email", user.getEmail(), "role", user.getRole())));
        }
        return ApiResponse.ok(
            "Registered. Dev mode OTP is " + otpDevCode,
            Map.of("userId", user.getId(), "email", user.getEmail(), "otpRequired", true, "otpDevMode", true)
        );
    }

    @PostMapping("/verify-otp")
    public ApiResponse<Map<String, Object>> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(email)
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
        User user = userRepository.findByEmail(req.email().trim().toLowerCase(Locale.ROOT))
            .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (user.isSuspended()) {
            throw new SecurityException("Account is suspended");
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        if (!user.isOtpVerified()) {
            throw new IllegalArgumentException("Verify your email before signing in");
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

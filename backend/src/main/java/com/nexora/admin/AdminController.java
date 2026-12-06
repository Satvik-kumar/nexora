package com.nexora.admin;

import com.nexora.common.ApiResponse;
import com.nexora.lobby.LobbyRepository;
import com.nexora.post.PostRepository;
import com.nexora.user.UserRepository;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final VerificationRepository verificationRepository;
    private final ReportRepository reportRepository;
    private final LobbyRepository lobbyRepository;
    private final PostRepository postRepository;

    public AdminController(
        UserRepository userRepository,
        VerificationRepository verificationRepository,
        ReportRepository reportRepository,
        LobbyRepository lobbyRepository,
        PostRepository postRepository
    ) {
        this.userRepository = userRepository;
        this.verificationRepository = verificationRepository;
        this.reportRepository = reportRepository;
        this.lobbyRepository = lobbyRepository;
        this.postRepository = postRepository;
    }

    public record ReviewReportRequest(@NotBlank String status) {}
    public record AdminUserView(
        UUID id,
        String fullName,
        String email,
        String role,
        String verificationStatus,
        boolean suspended,
        Instant createdAt
    ) {}

    @GetMapping("/analytics")
    public ApiResponse<Map<String, Object>> analytics() {
        return ApiResponse.ok(Map.of(
            "totalUsers", userRepository.count(),
            "totalLobbies", lobbyRepository.count(),
            "totalPosts", postRepository.count(),
            "pendingVerifications", verificationRepository.count(),
            "openReports", reportRepository.count()
        ));
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserView>> listUsers() {
        return ApiResponse.ok(userRepository.findAll().stream()
            .map(user -> new AdminUserView(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getVerificationStatus(),
                user.isSuspended(),
                user.getCreatedAt()
            ))
            .toList());
    }

    @GetMapping("/verifications")
    public ApiResponse<?> listVerifications() {
        return ApiResponse.ok(verificationRepository.findAll());
    }

    @PatchMapping("/verifications/{id}")
    public ApiResponse<Verification> reviewVerification(
        @PathVariable UUID id,
        @RequestParam String status,
        @RequestParam(required = false) String note
    ) {
        Verification v = verificationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Verification not found"));
        v.setStatus(status.toUpperCase());
        v.setReviewerNote(note);
        v.setUpdatedAt(Instant.now());
        verificationRepository.save(v);

        userRepository.findById(v.getUserId()).ifPresent(u -> {
            u.setVerificationStatus(status.toUpperCase());
            userRepository.save(u);
        });
        return ApiResponse.ok("Verification updated", v);
    }

    @GetMapping("/reports")
    public ApiResponse<?> listReports() {
        return ApiResponse.ok(reportRepository.findAll());
    }

    @PatchMapping("/reports/{id}")
    public ApiResponse<Report> reviewReport(
        @PathVariable UUID id,
        @Valid @RequestBody ReviewReportRequest req
    ) {
        String status = req.status().toUpperCase(Locale.ROOT);
        if (!java.util.Set.of("REVIEWING", "RESOLVED", "DISMISSED").contains(status)) {
            throw new IllegalArgumentException("Invalid report status");
        }
        Report report = reportRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        report.setStatus(status);
        return ApiResponse.ok("Report updated", reportRepository.save(report));
    }
}

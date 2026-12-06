package com.nexora.admin;

import com.nexora.common.ApiResponse;
import com.nexora.event.EventRepository;
import com.nexora.lobby.LobbyRepository;
import com.nexora.opportunity.OpportunityRepository;
import com.nexora.post.PostRepository;
import com.nexora.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private static final Set<String> TARGET_TYPES = Set.of("POST", "USER", "LOBBY", "OPPORTUNITY", "EVENT");
    private static final Set<String> REASONS = Set.of(
        "SPAM",
        "FAKE_LISTING",
        "BROKER",
        "HARASSMENT",
        "SCAM",
        "MISLEADING_JOB",
        "IMPERSONATION",
        "OTHER"
    );

    private final ReportRepository reportRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LobbyRepository lobbyRepository;
    private final OpportunityRepository opportunityRepository;
    private final EventRepository eventRepository;

    public ReportController(
        ReportRepository reportRepository,
        PostRepository postRepository,
        UserRepository userRepository,
        LobbyRepository lobbyRepository,
        OpportunityRepository opportunityRepository,
        EventRepository eventRepository
    ) {
        this.reportRepository = reportRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.lobbyRepository = lobbyRepository;
        this.opportunityRepository = opportunityRepository;
        this.eventRepository = eventRepository;
    }

    public record CreateReportRequest(
        @NotBlank String targetType,
        @NotNull UUID targetId,
        @NotBlank String reason,
        @Size(max = 1000) String details
    ) {}

    @PostMapping
    public ApiResponse<Report> create(Authentication auth, @Valid @RequestBody CreateReportRequest req) {
        String targetType = req.targetType().toUpperCase(Locale.ROOT);
        String reason = req.reason().toUpperCase(Locale.ROOT);
        if (!TARGET_TYPES.contains(targetType)) {
            throw new IllegalArgumentException("Invalid report target");
        }
        if (!REASONS.contains(reason)) {
            throw new IllegalArgumentException("Invalid report reason");
        }
        if (!targetExists(targetType, req.targetId())) {
            throw new IllegalArgumentException("Report target not found");
        }

        Report report = new Report();
        report.setId(UUID.randomUUID());
        report.setReporterId(UUID.fromString(auth.getName()));
        report.setTargetType(targetType);
        report.setTargetId(req.targetId());
        report.setReason(reason);
        report.setDetails(req.details());
        return ApiResponse.ok("Report submitted", reportRepository.save(report));
    }

    private boolean targetExists(String targetType, UUID targetId) {
        return switch (targetType) {
            case "POST" -> postRepository.existsById(targetId);
            case "USER" -> userRepository.existsById(targetId);
            case "LOBBY" -> lobbyRepository.existsById(targetId);
            case "OPPORTUNITY" -> opportunityRepository.existsById(targetId);
            case "EVENT" -> eventRepository.existsById(targetId);
            default -> false;
        };
    }
}

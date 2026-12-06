package com.nexora.lobby;

import com.nexora.common.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lobbies")
public class LobbyController {

    private final LobbyRepository lobbyRepository;
    private final ChannelRepository channelRepository;
    private final MembershipRepository membershipRepository;

    public LobbyController(
        LobbyRepository lobbyRepository,
        ChannelRepository channelRepository,
        MembershipRepository membershipRepository
    ) {
        this.lobbyRepository = lobbyRepository;
        this.channelRepository = channelRepository;
        this.membershipRepository = membershipRepository;
    }

    @GetMapping
    public ApiResponse<List<Lobby>> listLobbies(
        @RequestParam(required = false) String type,
        @RequestParam(required = false) String q
    ) {
        if (q != null && !q.isBlank()) {
            return ApiResponse.ok(lobbyRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q, q));
        }
        if (type != null && !type.isBlank()) {
            return ApiResponse.ok(lobbyRepository.findByLobbyType(type.toUpperCase()));
        }
        return ApiResponse.ok(lobbyRepository.findAll());
    }

    @GetMapping("/my")
    public ApiResponse<List<Lobby>> myLobbies(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        List<UUID> lobbyIds = membershipRepository.findByUserId(userId).stream()
            .map(Membership::getLobbyId)
            .toList();
        return ApiResponse.ok(lobbyRepository.findAllById(lobbyIds));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getLobby(@PathVariable UUID id) {
        Lobby lobby = lobbyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lobby not found"));
        List<Channel> channels = channelRepository.findByLobbyId(id);
        return ApiResponse.ok(Map.of("lobby", lobby, "channels", channels));
    }

    @PostMapping("/{id}/join")
    public ApiResponse<Membership> joinLobby(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Lobby lobby = lobbyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Lobby not found"));
        if (membershipRepository.existsByUserIdAndLobbyId(userId, id)) {
            throw new IllegalArgumentException("Already a member of this lobby");
        }
        Membership m = new Membership();
        m.setId(UUID.randomUUID());
        m.setUserId(userId);
        m.setLobbyId(id);
        membershipRepository.save(m);

        lobby.setMemberCount(lobby.getMemberCount() + 1);
        lobbyRepository.save(lobby);
        return ApiResponse.ok("Joined lobby", m);
    }

    @DeleteMapping("/{id}/leave")
    public ApiResponse<Void> leaveLobby(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Membership m = membershipRepository.findByUserIdAndLobbyId(userId, id)
            .orElseThrow(() -> new IllegalArgumentException("Not a member"));
        membershipRepository.delete(m);
        lobbyRepository.findById(id).ifPresent(l -> {
            l.setMemberCount(Math.max(0, l.getMemberCount() - 1));
            lobbyRepository.save(l);
        });
        return ApiResponse.ok("Left lobby", null);
    }
}

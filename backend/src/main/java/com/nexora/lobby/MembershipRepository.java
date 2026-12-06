package com.nexora.lobby;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository extends JpaRepository<Membership, UUID> {
    List<Membership> findByUserId(UUID userId);
    Optional<Membership> findByUserIdAndLobbyId(UUID userId, UUID lobbyId);
    boolean existsByUserIdAndLobbyId(UUID userId, UUID lobbyId);
}

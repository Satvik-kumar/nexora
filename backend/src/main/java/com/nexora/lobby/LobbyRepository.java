package com.nexora.lobby;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface LobbyRepository extends JpaRepository<Lobby, UUID> {
    List<Lobby> findByLobbyType(String lobbyType);
    List<Lobby> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);
}

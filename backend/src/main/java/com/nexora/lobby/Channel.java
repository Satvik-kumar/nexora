package com.nexora.lobby;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "channels")
public class Channel {
    @Id
    private UUID id;
    @Column(name = "lobby_id", nullable = false)
    private UUID lobbyId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String slug;
    private String description;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getLobbyId() { return lobbyId; }
    public void setLobbyId(UUID lobbyId) { this.lobbyId = lobbyId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

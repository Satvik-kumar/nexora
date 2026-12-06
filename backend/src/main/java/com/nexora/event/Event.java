package com.nexora.event;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {
    @Id
    private UUID id;
    @Column(name = "host_id", nullable = false)
    private UUID hostId;
    @Column(name = "lobby_id")
    private UUID lobbyId;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String description;
    @Column(name = "event_type", nullable = false)
    private String eventType;
    @Column(name = "is_virtual", nullable = false)
    private boolean isVirtual;
    @Column(name = "location_or_link", nullable = false)
    private String locationOrLink;
    @Column(name = "event_date", nullable = false)
    private Instant eventDate;
    @Column(nullable = false)
    private int capacity = 100;
    @Column(name = "attendee_count", nullable = false)
    private int attendeeCount = 0;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getHostId() { return hostId; }
    public void setHostId(UUID hostId) { this.hostId = hostId; }
    public UUID getLobbyId() { return lobbyId; }
    public void setLobbyId(UUID lobbyId) { this.lobbyId = lobbyId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public boolean isVirtual() { return isVirtual; }
    public void setVirtual(boolean virtual) { isVirtual = virtual; }
    public String getLocationOrLink() { return locationOrLink; }
    public void setLocationOrLink(String locationOrLink) { this.locationOrLink = locationOrLink; }
    public Instant getEventDate() { return eventDate; }
    public void setEventDate(Instant eventDate) { this.eventDate = eventDate; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getAttendeeCount() { return attendeeCount; }
    public void setAttendeeCount(int attendeeCount) { this.attendeeCount = attendeeCount; }
}

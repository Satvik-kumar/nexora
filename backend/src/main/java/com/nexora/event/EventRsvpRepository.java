package com.nexora.event;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventRsvpRepository extends JpaRepository<EventRsvp, UUID> {
    boolean existsByEventIdAndUserId(UUID eventId, UUID userId);
}

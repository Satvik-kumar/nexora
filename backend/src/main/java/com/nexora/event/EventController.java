package com.nexora.event;

import com.nexora.common.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventRepository eventRepository;
    private final EventRsvpRepository rsvpRepository;

    public EventController(EventRepository eventRepository, EventRsvpRepository rsvpRepository) {
        this.eventRepository = eventRepository;
        this.rsvpRepository = rsvpRepository;
    }

    public record CreateEventRequest(
        String title,
        String description,
        String eventType,
        boolean isVirtual,
        String locationOrLink,
        Instant eventDate,
        int capacity
    ) {}

    @GetMapping
    public ApiResponse<List<Event>> listEvents() {
        return ApiResponse.ok(eventRepository.findAllByOrderByEventDateAsc());
    }

    @PostMapping
    public ApiResponse<Event> createEvent(Authentication auth, @RequestBody CreateEventRequest req) {
        Event e = new Event();
        e.setId(UUID.randomUUID());
        e.setHostId(UUID.fromString(auth.getName()));
        e.setTitle(req.title());
        e.setDescription(req.description());
        e.setEventType(req.eventType().toUpperCase());
        e.setVirtual(req.isVirtual());
        e.setLocationOrLink(req.locationOrLink());
        e.setEventDate(req.eventDate() != null ? req.eventDate() : Instant.now().plusSeconds(86400 * 3));
        e.setCapacity(req.capacity() > 0 ? req.capacity() : 100);
        return ApiResponse.ok("Event created", eventRepository.save(e));
    }

    @PostMapping("/{id}/rsvp")
    public ApiResponse<Event> rsvp(@PathVariable UUID id, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        Event e = eventRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Event not found"));
        if (rsvpRepository.existsByEventIdAndUserId(id, userId)) {
            throw new IllegalArgumentException("Already RSVPed");
        }
        EventRsvp rsvp = new EventRsvp();
        rsvp.setId(UUID.randomUUID());
        rsvp.setEventId(id);
        rsvp.setUserId(userId);
        rsvpRepository.save(rsvp);

        e.setAttendeeCount(e.getAttendeeCount() + 1);
        return ApiResponse.ok("RSVP confirmed", eventRepository.save(e));
    }
}

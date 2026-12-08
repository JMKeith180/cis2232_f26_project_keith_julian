package ca.hccis.squash.rest;

import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Sprint 4 - the events service secured with OAuth 2 / JWT. Anything under /apisecure
 * needs a valid Google ID token (see SecurityConfig): no token or a bad/expired
 * token gives 401, a valid token that fails SecurityHelper gives 403.
 *
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/apisecure/EventService/v1/events")
@Tag(name = "Events (secured)", description = "Same data as the open service, needs a bearer JWT")
@SecurityRequirement(name = "bearerAuth")
public class EventSecureService {

    private final EventRepository repo;

    public EventSecureService(EventRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    @Operation(summary = "Get all events (JWT required)")
    public ResponseEntity<List<Event>> getAll() {
        List<Event> events = repo.findAll(Sort.by("eventStartDate", "eventStartTime"));
        return events.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    @Operation(summary = "Get one event (JWT required)")
    public ResponseEntity<Event> getById(@PathVariable Integer id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}

package ca.hccis.squash.rest;

import ca.hccis.squash.bo.EventApiBO;
import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sprint 4 - REST service for events. Path follows the class example
 * (/api/{Name}Service/v1/{plural}).
 *
 * Response codes: 200 ok, 201 created, 204 nothing to return, 400 invalid data,
 * 404 not found, 409 conflict (parent that still has child events).
 *
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/api/EventService/v1/events")
@Tag(name = "Events", description = "Day planner events")
public class EventService {

    private final EventRepository repo;

    @Autowired
    public EventService(EventRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    @Operation(summary = "Get all events", description = "Ordered by start date then start time. 204 if there are none.")
    public ResponseEntity<List<Event>> getAll() {
        List<Event> events = repo.findAll(Sort.by("eventStartDate", "eventStartTime"));
        if (events.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one event by id")
    @ApiResponse(responseCode = "404", description = "No event with that id")
    public ResponseEntity<Event> getById(@PathVariable Integer id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an event", description = "A parent event that still has child events cannot be deleted (409).")
    @ApiResponse(responseCode = "404", description = "No event with that id")
    @ApiResponse(responseCode = "409", description = "Event still has child events")
    public ResponseEntity<Object> delete(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (repo.existsByEventParentId(id)) {
            return error(HttpStatus.CONFLICT, List.of("Delete this event's child events first"));
        }
        repo.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    @Operation(summary = "Add an event", description = "Any eventId in the body is ignored. 400 with a list of messages if the data is invalid.")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "Invalid data values")
    public ResponseEntity<Object> create(@RequestBody Event event) {
        event.setEventId(null);
        List<String> errors = EventApiBO.validate(event, repo);
        if (!errors.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, errors);
        }
        Event saved = repo.save(event);
        return ResponseEntity.created(URI.create("/api/EventService/v1/events/" + saved.getEventId())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an event")
    @ApiResponse(responseCode = "400", description = "Invalid data values")
    @ApiResponse(responseCode = "404", description = "No event with that id")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody Event event) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        event.setEventId(id);
        List<String> errors = EventApiBO.validate(event, repo);
        if (!errors.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, errors);
        }
        return ResponseEntity.ok(repo.save(event));
    }

    /** Body that isn't valid JSON, or has text where a number belongs. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> unreadable(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST, List.of("Request body is not valid JSON for an event (check numbers and dates)"));
    }

    private static ResponseEntity<Object> error(HttpStatus status, List<String> messages) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("errors", messages);
        return ResponseEntity.status(status).body(body);
    }
}

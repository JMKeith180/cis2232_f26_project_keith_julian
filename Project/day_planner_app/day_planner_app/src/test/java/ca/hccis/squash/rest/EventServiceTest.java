package ca.hccis.squash.rest;

import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Sprint 4 - unit tests of the event REST service. The repository is mocked so no
 * database is needed.
 *
 * @since 2026-12-08
 */
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository repo;

    @InjectMocks
    private EventService service;

    private Event validEvent() {
        Event e = new Event();
        e.setEventName("Team meeting");
        e.setEventType("Meeting");
        e.setEventStartDate("2026-12-10");
        e.setEventEndDate("2026-12-10");
        e.setEventStartTime(930);
        e.setEventEndTime(1030);
        return e;
    }

    @Test
    void getById_unknownId_returns404() {
        when(repo.findById(99)).thenReturn(Optional.empty());

        ResponseEntity<Event> response = service.getById(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void create_validEvent_returns201AndSavedEvent() {
        when(repo.save(any(Event.class))).thenAnswer(invocation -> {
            Event saved = invocation.getArgument(0);
            saved.setEventId(7);
            return saved;
        });

        ResponseEntity<Object> response = service.create(validEvent());

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Event body = (Event) response.getBody();
        assertNotNull(body);
        assertEquals(7, body.getEventId());
        assertEquals("Team meeting", body.getEventName());
    }

    @Test
    void create_endDateBeforeStartDate_returns400AndNothingSaved() {
        Event bad = validEvent();
        bad.setEventEndDate("2026-12-09");

        ResponseEntity<Object> response = service.create(bad);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("End date cannot be before the start date"));
        verify(repo, never()).save(any(Event.class));
    }

    @Test
    void create_missingRequiredFields_returns400() {
        ResponseEntity<Object> response = service.create(new Event());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Event name is required"));
        verify(repo, never()).save(any(Event.class));
    }
}

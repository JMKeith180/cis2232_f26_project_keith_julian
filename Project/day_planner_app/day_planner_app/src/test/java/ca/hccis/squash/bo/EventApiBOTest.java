package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Sprint 5 - tests for the business rule that a day planner (child) event must be within its
 * parent event's dates. The repository is mocked so no database is needed.
 *
 * @author Julian
 * @since 2026-12-17
 */
@ExtendWith(MockitoExtension.class)
class EventApiBOTest {

    @Mock
    private EventRepository repo;

    private Event event(Integer id, Integer parentId, String start, String end) {
        Event e = new Event();
        e.setEventId(id);
        e.setEventParentId(parentId);
        e.setEventName("Event " + id);
        e.setEventType("Conference");
        e.setEventStartDate(start);
        e.setEventEndDate(end);
        e.setEventStartTime(900);
        e.setEventEndTime(1000);
        return e;
    }

    @Test
    void childInsideParentDatesIsValid() {
        Event parent = event(1, null, "2026-10-15", "2026-10-17");
        when(repo.findById(1)).thenReturn(Optional.of(parent));

        List<String> errors = new ArrayList<>();
        EventApiBO.validateParent(event(null, 1, "2026-10-16", "2026-10-16"), repo, errors);

        assertTrue(errors.isEmpty());
    }

    @Test
    void childOutsideParentDatesIsRejected() {
        Event parent = event(1, null, "2026-10-15", "2026-10-15");
        when(repo.findById(1)).thenReturn(Optional.of(parent));

        List<String> errors = new ArrayList<>();
        EventApiBO.validateParent(event(null, 1, "2026-10-20", "2026-10-20"), repo, errors);

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("A day planner event must be within its parent event's dates"));
    }

    @Test
    void parentCannotBeMovedAwayFromItsChildren() {
        Event child = event(2, 1, "2026-10-15", "2026-10-15");
        when(repo.findByEventParentId(1)).thenReturn(List.of(child));

        List<String> errors = new ArrayList<>();
        EventApiBO.validateParent(event(1, null, "2026-11-01", "2026-11-01"), repo, errors);

        assertEquals(1, errors.size());
    }
}

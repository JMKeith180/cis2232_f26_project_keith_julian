package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the cross-field event rules.
 *
 * @since 2026-11-21
 */
class EventValidationBOTest {

    private Event valid() {
        Event e = new Event();
        e.setEventName("Meeting");
        e.setEventType("Meeting");
        e.setEventStartDate("2026-11-03");
        e.setEventEndDate("2026-11-03");
        e.setEventStartTime(830);
        e.setEventEndTime(1000);
        return e;
    }

    @Test
    void validEventHasNoErrors() {
        assertTrue(EventValidationBO.validate(valid()).isEmpty());
    }

    @Test
    void endDateBeforeStartDateIsRejected() {
        Event e = valid();
        e.setEventEndDate("2026-11-02");
        ArrayList<String> errors = EventValidationBO.validate(e);
        assertEquals(1, errors.size());
    }

    @Test
    void endTimeBeforeStartTimeSameDayIsRejected() {
        Event e = valid();
        e.setEventEndTime(800);
        assertEquals(1, EventValidationBO.validate(e).size());
    }

    @Test
    void endTimeBeforeStartTimeAllowedOnLaterDay() {
        Event e = valid();
        e.setEventEndDate("2026-11-04");
        e.setEventEndTime(800);
        assertTrue(EventValidationBO.validate(e).isEmpty());
    }

    @Test
    void minutesOver59AreRejected() {
        Event e = valid();
        e.setEventStartTime(975);
        assertEquals(1, EventValidationBO.validate(e).size());
    }

    @Test
    void impossibleCalendarDateIsRejected() {
        Event e = valid();
        e.setEventStartDate("2026-02-30");
        e.setEventEndDate("2026-02-30");
        assertEquals(2, EventValidationBO.validate(e).size());
    }
}

package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the README calculations: event distance, event sorting and event count.
 *
 * @since 2026-12-17
 */
class EventCalculationBOTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 17, 10, 0);

    private Event event(String name, String startDate, int startTime, String endDate, int endTime) {
        Event e = new Event();
        e.setEventName(name);
        e.setEventType("Meeting");
        e.setEventStartDate(startDate);
        e.setEventStartTime(startTime);
        e.setEventEndDate(endDate);
        e.setEventEndTime(endTime);
        return e;
    }

    @Test
    void distanceInDaysWhenADayOrMoreAway() {
        Event e = event("Party", "2026-12-20", 1730, "2026-12-20", 2000);
        assertEquals("In 3 days", EventCalculationBO.distanceText(e, NOW));
    }

    @Test
    void distanceInHoursAndMinutesWhenLessThanADayAway() {
        Event e = event("Lunch", "2026-12-17", 1315, "2026-12-17", 1400);
        assertEquals("In 3 hours 15 minutes", EventCalculationBO.distanceText(e, NOW));
    }

    @Test
    void distanceForEventHappeningNowAndEnded() {
        Event now = event("Class", "2026-12-17", 900, "2026-12-17", 1100);
        Event past = event("Old", "2026-12-10", 900, "2026-12-15", 900);
        assertEquals("Happening now", EventCalculationBO.distanceText(now, NOW));
        assertEquals("Ended 2 days ago", EventCalculationBO.distanceText(past, NOW));
    }

    @Test
    void sortByStartDateThenTimeAndCount() {
        Event c = event("C", "2026-12-20", 900, "2026-12-20", 1000);
        Event a = event("A", "2026-12-05", 1400, "2026-12-05", 1500);
        Event b = event("B", "2026-12-05", 800, "2026-12-05", 900);

        List<Event> sorted = EventCalculationBO.sort(List.of(c, a, b));

        assertEquals(List.of("B", "A", "C"), sorted.stream().map(Event::getEventName).toList());
        assertEquals(3, EventCalculationBO.count(sorted));
    }

    @Test
    void multiDayEventIsInEveryMonthItTouches() {
        Event e = event("Trip", "2026-11-28", 900, "2026-12-02", 1700);
        assertTrue(EventCalculationBO.isInMonth(e, 2026, 11));
        assertTrue(EventCalculationBO.isInMonth(e, 2026, 12));
        assertFalse(EventCalculationBO.isInMonth(e, 2027, 1));
    }

    @Test
    void unsafeColourFallsBackToLightBlue() {
        assertEquals("Red", EventCalculationBO.safeColour("Red"));
        assertEquals("#87CEEB", EventCalculationBO.safeColour("red;background:url(x)"));
        assertEquals("#87CEEB", EventCalculationBO.safeColour(null));
    }
}

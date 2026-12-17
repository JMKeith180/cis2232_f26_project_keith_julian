package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The calculations listed in the README:
 * <ul>
 *     <li>Event distance - days until an event, or hours and minutes if it is less than one day away
 *     (shown when the user hovers over an event).</li>
 *     <li>Event sorting - sort the events for a month or a day planner page.</li>
 *     <li>Event count - number of events for a month or a day planner page.</li>
 * </ul>
 *
 * @since 2026-12-17
 */
public class EventCalculationBO {

    /** Accepts 2026-11-03 and 2026-11-3. */
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-M-d");

    private EventCalculationBO() {
    }

    /** @return the date, or null if it is missing or not a real date */
    public static LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) return null;
        try {
            return LocalDate.parse(date.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** @return hhmm (e.g. 930) as a LocalTime, midnight if missing */
    public static LocalTime toTime(Integer hhmm) {
        if (hhmm == null || hhmm < 0 || hhmm > 2359 || hhmm % 100 > 59) return LocalTime.MIDNIGHT;
        return LocalTime.of(hhmm / 100, hhmm % 100);
    }

    /** @return start date and time of the event, or null if the start date is invalid */
    public static LocalDateTime start(Event event) {
        LocalDate date = parseDate(event.getEventStartDate());
        return date == null ? null : LocalDateTime.of(date, toTime(event.getEventStartTime()));
    }

    /** @return end date and time of the event, or null if the end date is invalid */
    public static LocalDateTime end(Event event) {
        LocalDate date = parseDate(event.getEventEndDate());
        return date == null ? null : LocalDateTime.of(date, toTime(event.getEventEndTime()));
    }

    /**
     * Event distance. Examples: "In 12 days", "In 1 day", "In 3 hours 15 minutes", "In 45 minutes",
     * "Happening now", "Ended 2 days ago".
     *
     * @param event the event
     * @param now   the current date/time (passed in so it can be unit tested)
     * @return text describing how far away the event is
     */
    public static String distanceText(Event event, LocalDateTime now) {
        LocalDateTime start = start(event);
        if (start == null) return "";
        LocalDateTime end = end(event);

        if (start.isAfter(now)) {
            return "In " + describe(Duration.between(now, start));
        }
        if (end == null || !end.isBefore(now)) {
            return "Happening now";
        }
        return "Ended " + describe(Duration.between(end, now)) + " ago";
    }

    /** Whole days if a day or more, otherwise hours and minutes. */
    private static String describe(Duration d) {
        long days = d.toDays();
        if (days >= 1) {
            return plural(days, "day");
        }
        long hours = d.toHours();
        long minutes = d.toMinutesPart();
        if (hours == 0) {
            return plural(Math.max(minutes, 1), "minute");
        }
        return minutes == 0 ? plural(hours, "hour") : plural(hours, "hour") + " " + plural(minutes, "minute");
    }

    private static String plural(long n, String unit) {
        return n + " " + unit + (n == 1 ? "" : "s");
    }

    /** Event sorting - by start date, then start time, then name. Returns a new list. */
    public static List<Event> sort(List<Event> events) {
        List<Event> sorted = new ArrayList<>(events);
        sorted.sort(Comparator
                .comparing((Event e) -> parseDate(e.getEventStartDate()), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Event::getEventStartTime, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Event::getEventName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return sorted;
    }

    /** Event count. */
    public static int count(List<Event> events) {
        return events == null ? 0 : events.size();
    }

    /** @return true if the event runs on at least one day of the given month */
    public static boolean isInMonth(Event event, int year, int month) {
        LocalDate start = parseDate(event.getEventStartDate());
        if (start == null) return false;
        LocalDate end = parseDate(event.getEventEndDate());
        if (end == null || end.isBefore(start)) end = start;
        LocalDate first = LocalDate.of(year, month, 1);
        LocalDate last = first.withDayOfMonth(first.lengthOfMonth());
        return !start.isAfter(last) && !end.isBefore(first);
    }

    /** @return true if the event runs on the given day */
    public static boolean isOnDay(Event event, LocalDate day) {
        LocalDate start = parseDate(event.getEventStartDate());
        if (start == null) return false;
        LocalDate end = parseDate(event.getEventEndDate());
        if (end == null || end.isBefore(start)) end = start;
        return !day.isBefore(start) && !day.isAfter(end);
    }

    /**
     * The eventColour field is free text (e.g. "Blue"). Only simple colour names or #hex values
     * are used on the page; anything else falls back to the app's light blue.
     */
    public static String safeColour(String colour) {
        if (colour != null && colour.trim().matches("^(#[0-9A-Fa-f]{3,8}|[A-Za-z]{3,20})$")) {
            return colour.trim();
        }
        return "#87CEEB";
    }
}

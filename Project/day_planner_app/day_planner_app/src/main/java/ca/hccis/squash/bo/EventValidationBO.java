package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Business validation for events - the rules that span more than one field and
 * so cannot be written as a single annotation. Field level rules (required,
 * length, range) are annotations on the Event entity.
 *
 * @since 2026-11-21
 */
public class EventValidationBO {

    /**
     * @param event the event to check
     * @return list of error messages (empty if valid). Null/badly formatted
     *         fields are skipped here because the annotations already report them.
     */
    public static ArrayList<String> validate(Event event) {
        ArrayList<String> errors = new ArrayList<>();

        LocalDate start = parse(event.getEventStartDate());
        LocalDate end = parse(event.getEventEndDate());

        if (event.getEventStartDate() != null && event.getEventStartDate().matches("^\\d{4}-\\d{2}-\\d{2}$") && start == null) {
            errors.add("Start date is not a real calendar date");
        }
        if (event.getEventEndDate() != null && event.getEventEndDate().matches("^\\d{4}-\\d{2}-\\d{2}$") && end == null) {
            errors.add("End date is not a real calendar date");
        }

        boolean timesOk = true;
        if (!validTime(event.getEventStartTime())) {
            errors.add("Start time minutes must be 00-59 (e.g. 0930)");
            timesOk = false;
        }
        if (!validTime(event.getEventEndTime())) {
            errors.add("End time minutes must be 00-59 (e.g. 1030)");
            timesOk = false;
        }

        if (start != null && end != null) {
            if (end.isBefore(start)) {
                errors.add("End date cannot be before the start date");
            } else if (end.isEqual(start) && timesOk
                    && event.getEventStartTime() != null && event.getEventEndTime() != null
                    && event.getEventEndTime() < event.getEventStartTime()) {
                errors.add("End time cannot be before the start time on the same day");
            }
        }
        return errors;
    }

    private static LocalDate parse(String date) {
        if (date == null) return null;
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Time is stored as hhmm; null is reported by the @NotNull annotation, so treat as ok here. */
    private static boolean validTime(Integer hhmm) {
        if (hhmm == null) return true;
        return hhmm >= 0 && hhmm <= 2359 && hhmm % 100 < 60;
    }
}

package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Validation shared by the REST service and the GraphQL controller (Sprint 4).
 * The web form (Sprint 3) gets its field checks from @Valid; the API has no form
 * binding, so the same entity annotations are run here with a Validator, followed
 * by the cross-field rules in {@link EventValidationBO} and the parent rules.
 *
 * @since 2026-12-08
 */
public class EventApiBO {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private EventApiBO() {
    }

    /**
     * Blank optional text becomes null (same as the Sprint 3 controller), then every rule is checked.
     *
     * @param event the event to check (modified: blank subtype/colour set to null)
     * @param repo  used to check the parent event
     * @return error messages, empty if the event is valid
     */
    public static List<String> validate(Event event, EventRepository repo) {
        if (event.getEventSubtype() != null && event.getEventSubtype().isBlank()) event.setEventSubtype(null);
        if (event.getEventColour() != null && event.getEventColour().isBlank()) event.setEventColour(null);

        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<Event> v : VALIDATOR.validate(event)) {
            errors.add(v.getMessage());
        }
        errors.addAll(EventValidationBO.validate(event));
        validateParent(event, repo, errors);
        errors.sort(String::compareTo);
        return errors;
    }

    /**
     * Business rules about parent (calendar) and child (day planner) events. Used by the web form,
     * the REST service and GraphQL so all three apply the same rules.
     * <ul>
     *     <li>The parent must exist, be a top-level event, and not be the event itself.</li>
     *     <li>An event that has child events cannot become a child itself.</li>
     *     <li>Sprint 5: a day planner (child) event must fall within its parent event's dates.</li>
     *     <li>Sprint 5: a parent event's dates cannot be changed so that its child events fall outside them.</li>
     * </ul>
     *
     * @param event  the event being added or updated
     * @param repo   used to look up the parent and child events
     * @param errors list the error messages are added to
     * @author Julian
     * @since 2026-12-17
     */
    public static void validateParent(Event event, EventRepository repo, List<String> errors) {
        Integer parentId = event.getEventParentId();

        if (parentId == null) {
            validateChildrenStillFit(event, repo, errors);
            return;
        }
        if (parentId.equals(event.getEventId())) {
            errors.add("An event cannot be its own parent");
            return;
        }
        Optional<Event> parent = repo.findById(parentId);
        if (parent.isEmpty()) {
            errors.add("The selected parent event does not exist");
        } else if (parent.get().getEventParentId() != null) {
            errors.add("The parent must be a top-level event");
        } else if (event.getEventId() != null && repo.existsByEventParentId(event.getEventId())) {
            errors.add("This event has child events, so it cannot be made a child itself");
        } else if (!fitsInside(event, parent.get())) {
            errors.add("A day planner event must be within its parent event's dates ("
                    + parent.get().getEventStartDate() + " to " + parent.get().getEventEndDate() + ")");
        }
    }

    /** A parent being updated must still cover the dates of all of its child events. */
    private static void validateChildrenStillFit(Event parent, EventRepository repo, List<String> errors) {
        if (parent.getEventId() == null) {
            return;
        }
        for (Event child : repo.findByEventParentId(parent.getEventId())) {
            if (!fitsInside(child, parent)) {
                errors.add("The new dates leave out the day planner event '" + child.getEventName()
                        + "' (" + child.getEventStartDate() + ")");
            }
        }
    }

    /**
     * @return true if the child's start and end dates are within the parent's dates. Dates that are
     * missing or invalid are reported by the other rules, so they are treated as fitting here.
     */
    private static boolean fitsInside(Event child, Event parent) {
        LocalDate childStart = EventCalculationBO.parseDate(child.getEventStartDate());
        LocalDate childEnd = EventCalculationBO.parseDate(child.getEventEndDate());
        LocalDate parentStart = EventCalculationBO.parseDate(parent.getEventStartDate());
        LocalDate parentEnd = EventCalculationBO.parseDate(parent.getEventEndDate());
        if (childStart == null || childEnd == null || parentStart == null || parentEnd == null) {
            return true;
        }
        return !childStart.isBefore(parentStart) && !childEnd.isAfter(parentEnd);
    }
}

package ca.hccis.squash.bo;

import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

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

    /** Parent must exist, be a top-level event, and not be the event itself. */
    private static void validateParent(Event event, EventRepository repo, List<String> errors) {
        Integer parentId = event.getEventParentId();
        if (parentId == null) return;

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
        }
    }
}

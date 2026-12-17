package ca.hccis.squash.controllers;

import ca.hccis.squash.bo.EventApiBO;
import ca.hccis.squash.bo.EventValidationBO;
import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the event CRUD pages (Sprint 3) using Spring MVC, Spring Data JPA and
 * Spring Validation. Sprint 5 added the search by name/type on the list page.
 *
 * @author Julian
 * @since 2026-11-21
 */
@Controller
@RequestMapping("/events")
public class EventController {

    private static final Logger logger = LoggerFactory.getLogger(EventController.class);

    /** Sort order used for every event list: start date, then start time. */
    private static final Sort EVENT_ORDER = Sort.by("eventStartDate", "eventStartTime");

    private final EventRepository _er;

    /**
     * Constructor - the repository is injected by Spring.
     *
     * @param er repository for the events table
     * @author Julian
     * @since 2026-11-21
     */
    @Autowired
    public EventController(EventRepository er) {
        _er = er;
    }

    /**
     * List the events. When search text is given, only events whose name or type contains the
     * text are shown (uses the repository search method, not the id).
     *
     * @param search optional text to search for in the event name or type
     * @param model  the model for the view
     * @return the event list view
     * @author Julian
     * @since 2026-11-21
     */
    @GetMapping("")
    public String list(@RequestParam(required = false) String search, Model model) {
        List<Event> events;
        if (search == null || search.isBlank()) {
            events = _er.findAll(EVENT_ORDER);
        } else {
            String text = search.trim();
            logger.info("Searching events for '{}'", text);
            events = _er.findByEventNameContainingIgnoreCaseOrEventTypeContainingIgnoreCase(text, text, EVENT_ORDER);
            model.addAttribute("search", text);
        }
        model.addAttribute("events", events);
        return "events/list";
    }

    /**
     * Show the empty add form.
     *
     * @param parentId optional parent event id to pre-select (used by the day planner page)
     * @param model    the model for the view
     * @return the add/edit form view
     * @author Julian
     * @since 2026-11-21
     */
    @GetMapping("/add")
    public String add(@RequestParam(required = false) Integer parentId, Model model) {
        Event event = new Event();
        event.setEventParentId(parentId);
        model.addAttribute("event", event);
        model.addAttribute("parentOptions", parentOptions(null));
        return "events/form";
    }

    /**
     * Show the form filled in with an existing event so it can be updated.
     *
     * @param id    the id of the event to edit
     * @param model the model for the view
     * @param ra    used to send an error message back to the list
     * @return the add/edit form view, or the list if the event does not exist
     * @author Julian
     * @since 2026-11-21
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model, RedirectAttributes ra) {
        Optional<Event> found = _er.findById(id);
        if (found.isEmpty()) {
            ra.addFlashAttribute("messageError", "Could not find that event");
            return "redirect:/events";
        }
        model.addAttribute("event", found.get());
        model.addAttribute("parentOptions", parentOptions(id));
        return "events/form";
    }

    /**
     * Save an added or updated event. A non-null eventId (hidden field) means update. Field rules
     * come from the annotations on Event (@Valid); business rules come from EventValidationBO and
     * EventApiBO.
     *
     * @param event         the event from the form
     * @param bindingResult the Spring validation results
     * @param model         the model for the view
     * @param ra            used to send a message back to the list
     * @return the list view if saved, otherwise the form with the error messages
     * @author Julian
     * @since 2026-11-21
     */
    @PostMapping("/submit")
    public String submit(@Valid @ModelAttribute("event") Event event, BindingResult bindingResult,
                         Model model, RedirectAttributes ra) {

        // Blank optional text fields are stored as null, not "".
        if (event.getEventSubtype() != null && event.getEventSubtype().isBlank()) {
            event.setEventSubtype(null);
        }
        if (event.getEventColour() != null && event.getEventColour().isBlank()) {
            event.setEventColour(null);
        }

        boolean isUpdate = event.getEventId() != null;
        if (isUpdate && !_er.existsById(event.getEventId())) {
            ra.addFlashAttribute("messageError", "That event no longer exists");
            return "redirect:/events";
        }

        ArrayList<String> businessErrors = EventValidationBO.validate(event);
        EventApiBO.validateParent(event, _er, businessErrors);

        if (bindingResult.hasErrors() || !businessErrors.isEmpty()) {
            logger.debug("Event validation failed: {} field errors, {} business errors",
                    bindingResult.getErrorCount(), businessErrors.size());
            model.addAttribute("businessErrors", businessErrors);
            model.addAttribute("parentOptions", parentOptions(event.getEventId()));
            return "events/form";
        }

        _er.save(event);
        ra.addFlashAttribute("messageSuccess", isUpdate ? "Event updated" : "Event added");
        return "redirect:/events";
    }

    /**
     * Delete an event (POST only). A parent that still has child events cannot be deleted.
     *
     * @param id the id of the event to delete
     * @param ra used to send a message back to the list
     * @return redirect to the list view
     * @author Julian
     * @since 2026-11-21
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes ra) {
        if (_er.existsByEventParentId(id)) {
            ra.addFlashAttribute("messageError", "Delete this event's child events first");
        } else if (!_er.existsById(id)) {
            ra.addFlashAttribute("messageError", "Could not find that event");
        } else {
            _er.deleteById(id);
            ra.addFlashAttribute("messageSuccess", "Event deleted");
        }
        return "redirect:/events";
    }

    /**
     * Top-level events for the parent dropdown, without the event being edited.
     *
     * @param excludeId id of the event being edited, or null when adding
     * @return the parent events to offer
     * @author Julian
     * @since 2026-11-21
     */
    private List<Event> parentOptions(Integer excludeId) {
        List<Event> options = new ArrayList<>(_er.findByEventParentIdIsNullOrderByEventStartDateAscEventStartTimeAsc());
        if (excludeId != null) {
            options.removeIf(e -> excludeId.equals(e.getEventId()));
        }
        return options;
    }
}

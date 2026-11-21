package ca.hccis.squash.controllers;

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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Sprint 3 - CRUD for events using Spring MVC, Spring Data JPA and Spring Validation.
 *
 * @since 2026-11-21
 */
@Controller
@RequestMapping("/events")
public class EventController {

    private static final Logger logger = LoggerFactory.getLogger(EventController.class);

    private final EventRepository _er;

    @Autowired
    public EventController(EventRepository er) {
        _er = er;
    }

    /** List - all events ordered by start date then start time. */
    @GetMapping("")
    public String list(Model model) {
        model.addAttribute("events", _er.findAll(Sort.by("eventStartDate", "eventStartTime")));
        return "events/list";
    }

    /** Add - show the empty form. */
    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("event", new Event());
        model.addAttribute("parentOptions", parentOptions(null));
        return "events/form";
    }

    /** Update - show the form filled in with the existing event. */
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

    /** Add and Update submit. A non-null eventId (hidden field) means update. */
    @PostMapping("/submit")
    public String submit(@Valid @ModelAttribute("event") Event event, BindingResult bindingResult,
                         Model model, RedirectAttributes ra) {

        // blank optional text fields are stored as null, not ""
        if (event.getEventSubtype() != null && event.getEventSubtype().isBlank()) event.setEventSubtype(null);
        if (event.getEventColour() != null && event.getEventColour().isBlank()) event.setEventColour(null);

        boolean isUpdate = event.getEventId() != null;
        if (isUpdate && !_er.existsById(event.getEventId())) {
            ra.addFlashAttribute("messageError", "That event no longer exists");
            return "redirect:/events";
        }

        ArrayList<String> businessErrors = EventValidationBO.validate(event);
        validateParent(event, businessErrors);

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

    /** Delete - POST only. A parent that still has child events cannot be deleted. */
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

    /** Parent must exist, be a top-level event, and not be the event itself. */
    private void validateParent(Event event, List<String> errors) {
        Integer parentId = event.getEventParentId();
        if (parentId == null) return;

        if (parentId.equals(event.getEventId())) {
            errors.add("An event cannot be its own parent");
            return;
        }
        Optional<Event> parent = _er.findById(parentId);
        if (parent.isEmpty()) {
            errors.add("The selected parent event does not exist");
        } else if (parent.get().getEventParentId() != null) {
            errors.add("The parent must be a top-level event");
        } else if (event.getEventId() != null && _er.existsByEventParentId(event.getEventId())) {
            errors.add("This event has child events, so it cannot be made a child itself");
        }
    }

    /** Top-level events for the parent dropdown, excluding the event being edited. */
    private List<Event> parentOptions(Integer excludeId) {
        List<Event> options = new ArrayList<>(_er.findByEventParentIdIsNullOrderByEventStartDateAscEventStartTimeAsc());
        if (excludeId != null) {
            options.removeIf(e -> excludeId.equals(e.getEventId()));
        }
        return options;
    }
}

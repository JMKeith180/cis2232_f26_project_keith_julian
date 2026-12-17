package ca.hccis.squash.controllers;

import ca.hccis.squash.bo.EventCalculationBO;
import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Calendar and day planner pages described in the README.
 * <ul>
 *     <li>Calendar page: the user selects a month and every parent (calendar) event for that month is shown.</li>
 *     <li>Day planner page: clicking a parent event shows every event whose eventParentId is that event,
 *     listed with its name and hour/minute time.</li>
 * </ul>
 * Both pages show the event count, sort the events, and show the event distance when hovering over an event.
 *
 * @author Julian
 * @since 2026-12-17
 */
@Controller
@RequestMapping("/calendar")
public class CalendarController {

    private static final Logger logger = LoggerFactory.getLogger(CalendarController.class);

    private final EventRepository _er;

    /**
     * Constructor - the repository is injected by Spring.
     *
     * @param er repository for the events table
     * @author Julian
     * @since 2026-12-17
     */
    public CalendarController(EventRepository er) {
        _er = er;
    }

    /**
     * One square on the calendar grid. date is null for the blank squares before/after the month.
     *
     * @param date   the date of the square, or null for a blank square
     * @param events the calendar events on that day
     * @param today  true if the square is today
     */
    public record CalendarDay(LocalDate date, List<Event> events, boolean today) {

        /** @return the day of the month, or 0 for a blank square */
        public int getDayOfMonth() {
            return date == null ? 0 : date.getDayOfMonth();
        }
    }

    /**
     * Calendar page for the selected month (defaults to the current month).
     *
     * @param year  the year to show (optional)
     * @param month the month to show, 1-12 (optional)
     * @param model the model for the view
     * @return the calendar month view
     * @author Julian
     * @since 2026-12-17
     */
    @GetMapping("")
    public String month(@RequestParam(required = false) Integer year,
                        @RequestParam(required = false) Integer month,
                        Model model) {
        LocalDate today = LocalDate.now();
        YearMonth ym = YearMonth.from(today);
        if (year != null && month != null && year >= 2000 && year <= 2100 && month >= 1 && month <= 12) {
            ym = YearMonth.of(year, month);
        }
        logger.info("Calendar page for {}", ym);

        // Parent (calendar) events only - child events appear on their parent's day planner page.
        List<Event> monthEvents = new ArrayList<>();
        for (Event e : _er.findByEventParentIdIsNullOrderByEventStartDateAscEventStartTimeAsc()) {
            if (EventCalculationBO.isInMonth(e, ym.getYear(), ym.getMonthValue())) {
                monthEvents.add(e);
            }
        }
        monthEvents = EventCalculationBO.sort(monthEvents);

        model.addAttribute("year", ym.getYear());
        model.addAttribute("month", ym.getMonthValue());
        model.addAttribute("monthName", ym.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + ym.getYear());
        model.addAttribute("prev", ym.minusMonths(1));
        model.addAttribute("next", ym.plusMonths(1));
        model.addAttribute("weeks", buildWeeks(ym, monthEvents, today));
        model.addAttribute("events", monthEvents);
        model.addAttribute("eventCount", EventCalculationBO.count(monthEvents));
        model.addAttribute("childCounts", childCounts(monthEvents));
        addDisplayMaps(model, monthEvents);
        return "calendar/month";
    }

    /**
     * Day planner page for one parent event: lists every event whose eventParentId is that event.
     *
     * @param id    the id of the parent event
     * @param model the model for the view
     * @param ra    used to send an error message back to the calendar
     * @return the day planner view, or a redirect if the event does not exist or is a child event
     * @author Julian
     * @since 2026-12-17
     */
    @GetMapping("/day/{id}")
    public String dayPlanner(@PathVariable int id, Model model, RedirectAttributes ra) {
        Optional<Event> found = _er.findById(id);
        if (found.isEmpty()) {
            ra.addFlashAttribute("messageError", "Could not find that event");
            return "redirect:/calendar";
        }
        Event parent = found.get();
        if (parent.getEventParentId() != null) {
            // a child event was asked for - show the day planner it belongs to
            return "redirect:/calendar/day/" + parent.getEventParentId();
        }

        List<Event> children = EventCalculationBO.sort(_er.findByEventParentId(id));
        LocalDate start = EventCalculationBO.parseDate(parent.getEventStartDate());

        model.addAttribute("parent", parent);
        model.addAttribute("events", children);
        model.addAttribute("eventCount", EventCalculationBO.count(children));
        if (start != null) {
            model.addAttribute("backYear", start.getYear());
            model.addAttribute("backMonth", start.getMonthValue());
        }
        List<Event> all = new ArrayList<>(children);
        all.add(parent);
        addDisplayMaps(model, all);
        return "calendar/day";
    }

    /**
     * Add the event distance (hover text) and safe colour for each event to the model, keyed by eventId.
     *
     * @param model  the model for the view
     * @param events the events shown on the page
     */
    private void addDisplayMaps(Model model, List<Event> events) {
        LocalDateTime now = LocalDateTime.now();
        Map<Integer, String> distances = new HashMap<>();
        Map<Integer, String> colours = new HashMap<>();
        for (Event e : events) {
            distances.put(e.getEventId(), EventCalculationBO.distanceText(e, now));
            colours.put(e.getEventId(), EventCalculationBO.safeColour(e.getEventColour()));
        }
        model.addAttribute("distances", distances);
        model.addAttribute("colours", colours);
    }

    /**
     * @param parents the calendar events
     * @return the number of day planner events for each calendar event, keyed by eventId
     */
    private Map<Integer, Integer> childCounts(List<Event> parents) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (Event p : parents) {
            counts.put(p.getEventId(), _er.findByEventParentId(p.getEventId()).size());
        }
        return counts;
    }

    /**
     * Build the weeks (Sunday to Saturday) for the month grid.
     *
     * @param ym     the month to build
     * @param events the calendar events in that month
     * @param today  today's date, highlighted on the grid
     * @return the weeks, each a list of seven days
     */
    static List<List<CalendarDay>> buildWeeks(YearMonth ym, List<Event> events, LocalDate today) {
        List<List<CalendarDay>> weeks = new ArrayList<>();
        List<CalendarDay> week = new ArrayList<>();

        int blanks = ym.atDay(1).getDayOfWeek().getValue() % 7; // Sunday = 0
        for (int i = 0; i < blanks; i++) {
            week.add(new CalendarDay(null, List.of(), false));
        }
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            LocalDate date = ym.atDay(d);
            List<Event> onDay = new ArrayList<>();
            for (Event e : events) {
                if (EventCalculationBO.isOnDay(e, date)) onDay.add(e);
            }
            week.add(new CalendarDay(date, onDay, date.equals(today)));
            if (date.getDayOfWeek() == DayOfWeek.SATURDAY) {
                weeks.add(week);
                week = new ArrayList<>();
            }
        }
        if (!week.isEmpty()) {
            while (week.size() < 7) week.add(new CalendarDay(null, List.of(), false));
            weeks.add(week);
        }
        return weeks;
    }
}

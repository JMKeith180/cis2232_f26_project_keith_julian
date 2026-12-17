package ca.hccis.squash.controllers;

import ca.hccis.squash.bo.EventCalculationBO;
import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import ca.hccis.squash.util.CisUtility;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Base controller which control general functionality in the app.
 *
 * @since 20220624
 * @author BJM
 */
@Controller
public class BaseController {

    private final EventRepository _er;

    @Autowired
    public BaseController(EventRepository er) {
        _er = er;
    }

    /**
     * Send the user to the welcome view: upcoming calendar events (with event distance)
     * and a chart of the number of calendar events in each month of the current year.
     *
     * @since 20220624
     * @author BJM
     */
    @RequestMapping("/")
    public String home(HttpSession session, Model model) {

        //BJM 20200602 Issue#1 Set the current date in the session
        String currentDate = CisUtility.getCurrentDate("yyyy-MM-dd");
        session.setAttribute("currentDate", currentDate);

        LocalDateTime now = LocalDateTime.now();
        int year = now.getYear();

        List<Event> parents = _er.findByEventParentIdIsNullOrderByEventStartDateAscEventStartTimeAsc();

        // Upcoming (not yet ended) calendar events, next five
        List<Event> upcoming = new ArrayList<>();
        for (Event e : EventCalculationBO.sort(parents)) {
            LocalDateTime end = EventCalculationBO.end(e);
            if (end != null && !end.isBefore(now)) {
                upcoming.add(e);
            }
        }
        if (upcoming.size() > 5) upcoming = upcoming.subList(0, 5);

        Map<Integer, String> distances = new HashMap<>();
        for (Event e : upcoming) {
            distances.put(e.getEventId(), EventCalculationBO.distanceText(e, now));
        }

        // Event count per month for the chart
        List<Integer> perMonth = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            int count = 0;
            for (Event e : parents) {
                if (EventCalculationBO.isInMonth(e, year, m)) count++;
            }
            perMonth.add(count);
        }

        model.addAttribute("upcoming", upcoming);
        model.addAttribute("distances", distances);
        model.addAttribute("chartYear", year);
        model.addAttribute("perMonth", perMonth);
        model.addAttribute("today", LocalDate.now());
        return "index";
    }

    /**
     * Send the user to the about view.
     *
     * @since 20220624
     * @author BJM
     */
    @RequestMapping("/about")
    public String about() {
        return "other/about";
    }

    /**
     * Sprint 4 - browser client for testing the event REST services.
     */
    @RequestMapping("/apiclient")
    public String apiClient() {
        return "other/apiclient";
    }
}

package ca.hccis.travelBudgetPlanner.controller;

import ca.hccis.travelBudgetPlanner.analytics.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The Trip Analytics page (<code>/analytics</code>): pie charts and bar charts built from the trips in the database.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Controller
public class AnalyticsController {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsController.class);

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * Shows the charts. If the database can not be read the page explains that instead of showing an error page.
     *
     * @param model the data for the Thymeleaf page
     * @return the template name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/analytics")
    public String analytics(Model model) {
        try {
            model.addAttribute("report", analyticsService.buildReport());
        } catch (DataAccessException ex) {
            log.error("Could not read the trips for the analytics page", ex);
            model.addAttribute("error", "The trips could not be read from the database. "
                    + "Check that MySQL is running in XAMPP and that createDatabase.sql was run.");
        }
        return "analytics";
    }
}

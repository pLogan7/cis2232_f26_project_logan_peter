package ca.hccis.travelBudgetPlanner.controller;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.dao.TripReportDAO;
import ca.hccis.travelBudgetPlanner.model.TripReportRow;
import ca.hccis.travelBudgetPlanner.service.ReportFileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller for the trip reports (Sprint 2). Three reports are provided:
 * <ol>
 *   <li>View All Trips</li>
 *   <li>Filter by Destination (drop-down input form, then a results view)</li>
 *   <li>Filter by Number of Travelers (drop-down input form, then a results view)</li>
 * </ol>
 * Every report is shown on screen AND written to a text file (see {@link ReportFileService}).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Controller
public class ReportController {

    private final TripReportDAO tripReportDAO;
    private final ReportFileService reportFileService;

    public ReportController(TripReportDAO tripReportDAO, ReportFileService reportFileService) {
        this.tripReportDAO = tripReportDAO;
        this.reportFileService = reportFileService;
    }

    /**
     * Shows the View All Trips report and saves it to a file.
     *
     * @param model Spring model passed to the view
     * @return the report view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/report/all")
    public String viewAllTrips(Model model) {
        List<TripReportRow> rows = tripReportDAO.getAllTrips();
        fillReport(model, rows, "TripSummaryAllTrips", "None (all trips)");
        return "reportAllTrips";
    }

    /**
     * Shows the input form for the destination report.
     *
     * @param model Spring model passed to the view
     * @return the input view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/report")
    public String showReportInput(Model model) {
        model.addAttribute("destinations", tripReportDAO.findDistinctDestinations());
        return "reportInput";
    }

    /**
     * Runs the destination report, then shows the results view. The report is also written to a file.
     *
     * @param destination selected destination (blank = all)
     * @param model Spring model passed to the view
     * @return the results view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @PostMapping("/report")
    public String processReport(@RequestParam(required = false) String destination, Model model) {
        List<TripReportRow> rows = tripReportDAO.getTripSummaryByDestination(destination);
        boolean all = destination == null || destination.isBlank();
        fillReport(model, rows, "TripSummaryByDestination", "Destination = " + (all ? "All" : destination));
        model.addAttribute("destination", all ? "" : destination);
        return "reportResults";
    }

    /**
     * Shows the input form for the travelers report.
     *
     * @param model Spring model passed to the view
     * @return the input view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @GetMapping("/report/travelers")
    public String showTravelersInput(Model model) {
        model.addAttribute("travelerCounts", tripReportDAO.findDistinctNumberOfTravelers());
        return "reportTravelersInput";
    }

    /**
     * Runs the travelers report, then shows the results view. The report is also written to a file.
     *
     * @param numberOfTravelers selected number of travelers (null = all)
     * @param model Spring model passed to the view
     * @return the results view name
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @PostMapping("/report/travelers")
    public String processTravelersReport(@RequestParam(required = false) Integer numberOfTravelers, Model model) {
        List<TripReportRow> rows = tripReportDAO.getTripSummaryByTravelers(numberOfTravelers);
        boolean all = numberOfTravelers == null || numberOfTravelers <= 0;
        fillReport(model, rows, "TripSummaryByTravelers", "Number of travelers = " + (all ? "Any" : numberOfTravelers));
        model.addAttribute("numberOfTravelers", all ? null : numberOfTravelers);
        return "reportTravelersResults";
    }

    /** Adds the rows, the summary statistics and the saved file name to the model, and writes the report file. */
    private void fillReport(Model model, List<TripReportRow> rows, String reportType, String criteria) {
        double totalCombinedCost = 0;
        for (TripReportRow row : rows) {
            totalCombinedCost += row.getTotalCost();
        }
        totalCombinedCost = TripBO.round(totalCombinedCost);
        double averageCost = rows.isEmpty() ? 0 : TripBO.round(totalCombinedCost / rows.size());

        model.addAttribute("reportData", rows);
        model.addAttribute("totalTrips", rows.size());
        model.addAttribute("totalCombinedCost", totalCombinedCost);
        model.addAttribute("averageCost", averageCost);
        model.addAttribute("reportFile",
                reportFileService.writeReport(reportType, criteria, rows, totalCombinedCost, averageCost));
    }
}

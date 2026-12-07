package ca.hccis.travelBudgetPlanner.service;

import ca.hccis.travelBudgetPlanner.model.TripReportRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Writes a report to a text file. The folder comes from the <code>app.report.folder</code> property
 * (default <code>c:/cis2232/</code>) and is CREATED if it does not exist yet.
 * File name = report type + current date/time, e.g. <code>TripSummaryByDestination20261105153000.txt</code>.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Service
public class ReportFileService {

    private final String folder;

    public ReportFileService(@Value("${app.report.folder:c:/cis2232/}") String folder) {
        this.folder = folder;
    }

    /**
     * Writes the report file.
     *
     * @param reportType file name prefix and title, e.g. TripSummaryAllTrips
     * @param criteria text describing the filter used
     * @param rows the report rows
     * @param totalCombinedCost sum of the total costs
     * @param averageCost average cost per trip
     * @return the full path of the file that was written, or null if it could not be written
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public String writeReport(String reportType, String criteria, List<TripReportRow> rows,
                              double totalCombinedCost, double averageCost) {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Path file = Paths.get(folder, reportType + stamp + ".txt");
        try {
            Files.createDirectories(file.getParent());
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
                String line = "=".repeat(78);
                w.println(line);
                w.println("TRAVEL BUDGET PLANNER - " + reportType);
                w.println(line);
                w.println("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                w.println("Criteria : " + criteria);
                w.println();
                w.println(String.format(Locale.US, "%-6s %-26s %-10s %-6s %-14s %-14s",
                        "ID", "Destination", "Travelers", "Days", "Total Cost", "Cost/Person"));
                w.println("-".repeat(78));
                for (TripReportRow r : rows) {
                    w.println(String.format(Locale.US, "%-6d %-26s %-10d %-6d $%-13.2f $%-13.2f",
                            r.getId(), r.getDestinationName(), r.getNumberOfTravelers(), r.getNumberOfDays(),
                            r.getTotalCost(), r.getCostPerPerson()));
                }
                w.println("-".repeat(78));
                w.println("Total Trips         : " + rows.size());
                w.println(String.format(Locale.US, "Total Combined Cost : $%.2f", totalCombinedCost));
                w.println(String.format(Locale.US, "Average Cost / Trip : $%.2f", averageCost));
                w.println(line);
            }
            return file.toString();
        } catch (IOException e) {
            System.err.println("Could not write report file " + file + ": " + e.getMessage());
            return null;
        }
    }
}

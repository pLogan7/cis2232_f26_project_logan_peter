package ca.hccis.travelBudgetPlanner.analytics;

import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import org.springframework.stereotype.Service;

/**
 * Reads the trips from the database and builds the analytics report.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Service
public class AnalyticsService {

    private final TripRepository tripRepository;

    public AnalyticsService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    /**
     * Reads every trip from the database and works out the charts.
     *
     * @return the report for the page
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public AnalyticsReport buildReport() {
        return AnalyticsReport.from(tripRepository.findAll());
    }
}

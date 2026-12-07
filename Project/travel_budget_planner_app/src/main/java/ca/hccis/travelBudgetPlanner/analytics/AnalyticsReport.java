package ca.hccis.travelBudgetPlanner.analytics;

import ca.hccis.travelBudgetPlanner.entity.Trip;

import java.util.List;

/**
 * Everything the Trip Analytics page shows: the headline numbers and the five charts. Built from the list of trips by
 * {@link #from(List)}.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class AnalyticsReport {

    /** The bar charts show at most this many destinations so they stay readable. */
    public static final int MAX_BARS = 12;

    private int totalTrips;
    private int destinationCount;
    private int totalTravelers;
    private String totalBudgetText = "";
    private String averagePerPersonText = "";
    private String topDestinationText = "-";
    private BarChart averagePerPersonChart;
    private BarChart averagePerPersonPerDayChart;
    private BarChart totalBudgetChart;
    private PieChart categoryChart;
    private PieChart groupSizeChart;

    /**
     * Works out every chart from the trips.
     *
     * @param trips the trips read from the database (may be empty or null)
     * @return the finished report
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static AnalyticsReport from(List<Trip> trips) {
        AnalyticsReport report = new AnalyticsReport();
        report.totalTrips = trips == null ? 0 : (int) trips.stream().filter(t -> t != null).count();
        report.destinationCount = TripAnalytics.destinationCount(trips);
        report.totalTravelers = TripAnalytics.totalTravelers(trips);
        double budget = TripAnalytics.totalBudget(trips);
        report.totalBudgetText = ChartFactory.formatValue(budget, "$", "", 2);
        report.averagePerPersonText = report.totalTravelers > 0
                ? ChartFactory.formatValue(budget / report.totalTravelers, "$", "", 2) : "$0.00";

        List<ChartItem> perPerson = TripAnalytics.averageCostPerPersonByDestination(trips);
        if (!perPerson.isEmpty()) {
            ChartItem top = perPerson.get(0);
            report.topDestinationText = top.getLabel() + " (" + ChartFactory.formatValue(top.getValue(), "$", "", 2)
                    + " per person)";
        }

        report.averagePerPersonChart = ChartFactory.bar("Average cost per person by destination",
                "Total cost of all trips to a destination divided by all travelers who go there. Top "
                        + MAX_BARS + " destinations.",
                perPerson, MAX_BARS, "$", "", 2);
        report.averagePerPersonPerDayChart = ChartFactory.bar("Average cost per person per day by destination",
                "Total cost divided by (travelers x days): what one person spends in one day. Top " + MAX_BARS
                        + " destinations.",
                TripAnalytics.averageCostPerPersonPerDayByDestination(trips), MAX_BARS, "$", "", 2);
        report.totalBudgetChart = ChartFactory.bar("Total budget by destination",
                "All trips to the same destination added together. Top " + MAX_BARS + " destinations.",
                TripAnalytics.totalBudgetByDestination(trips), MAX_BARS, "$", "", 2);
        report.categoryChart = ChartFactory.pie("Where the money goes",
                "All trips together, split by the cost categories of the budget formula.",
                TripAnalytics.spendingByCategory(trips), "$", "", 2);
        report.groupSizeChart = ChartFactory.pie("Trips by group size",
                "How many trips were planned for one person, two people, small and large groups.",
                TripAnalytics.tripsByGroupSize(trips), "", " trips", 0);
        return report;
    }

    /** @return true when there are no trips in the database */
    public boolean isEmpty() { return totalTrips == 0; }

    public int getTotalTrips() { return totalTrips; }
    public int getDestinationCount() { return destinationCount; }
    public int getTotalTravelers() { return totalTravelers; }
    public String getTotalBudgetText() { return totalBudgetText; }
    public String getAveragePerPersonText() { return averagePerPersonText; }
    public String getTopDestinationText() { return topDestinationText; }
    public BarChart getAveragePerPersonChart() { return averagePerPersonChart; }
    public BarChart getAveragePerPersonPerDayChart() { return averagePerPersonPerDayChart; }
    public BarChart getTotalBudgetChart() { return totalBudgetChart; }
    public PieChart getCategoryChart() { return categoryChart; }
    public PieChart getGroupSizeChart() { return groupSizeChart; }
}

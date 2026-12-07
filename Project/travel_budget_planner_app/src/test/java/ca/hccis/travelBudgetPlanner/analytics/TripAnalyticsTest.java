package ca.hccis.travelBudgetPlanner.analytics;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the numbers behind the charts. No database and no web server: the trips are made in the test.
 * <p>
 * Test data (worked out by hand with the BA formula):
 * <ul>
 *   <li>Paris A: 2 travelers, 7 days, total 6550.00</li>
 *   <li>Paris B: 1 traveler, 3 days, total 950.00</li>
 *   <li>Tokyo: 1 traveler, 10 days, total 5050.00</li>
 * </ul>
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class TripAnalyticsTest {

    private Trip trip(int travelId, String destination, int travelers, int days, double flight, double hotel,
                      double food, double transport, double activities, double insurance, double other) {
        Trip trip = new Trip();
        trip.setTravelId(travelId);
        trip.setDestinationName(destination);
        trip.setNumberOfTravelers(travelers);
        trip.setNumberOfDays(days);
        trip.setFlightCost(flight);
        trip.setHotelCostPerNight(hotel);
        trip.setFoodCostPerDay(food);
        trip.setTransportationCost(transport);
        trip.setActivitiesCost(activities);
        trip.setTravelInsurance(insurance);
        trip.setOtherExpenses(other);
        return trip;
    }

    private List<Trip> sampleTrips() {
        List<Trip> trips = new ArrayList<>();
        trips.add(trip(10001, "Paris, France", 2, 7, 950, 180, 60, 150, 400, 120, 100));
        trips.add(trip(10002, "Paris, France", 1, 3, 500, 100, 50, 0, 0, 0, 0));
        trips.add(trip(10003, "Tokyo, Japan", 1, 10, 1950, 140, 50, 200, 600, 150, 250));
        return trips;
    }

    private double valueOf(List<ChartItem> items, String label) {
        for (ChartItem item : items) {
            if (item.getLabel().equals(label)) {
                return item.getValue();
            }
        }
        throw new AssertionError("no item named " + label);
    }

    @Test
    void averageCostPerPersonIsTotalCostDividedByTotalTravelers() {
        List<ChartItem> items = TripAnalytics.averageCostPerPersonByDestination(sampleTrips());

        assertEquals(2, items.size());
        // Paris: (6550 + 950) / (2 + 1) = 2500.00 - NOT the average of the two trips' own averages
        assertEquals(2500.00, valueOf(items, "Paris, France"), 0.001);
        assertEquals(5050.00, valueOf(items, "Tokyo, Japan"), 0.001);
    }

    @Test
    void theMostExpensiveDestinationComesFirst() {
        List<ChartItem> items = TripAnalytics.averageCostPerPersonByDestination(sampleTrips());

        assertEquals("Tokyo, Japan", items.get(0).getLabel());
        assertEquals("Paris, France", items.get(1).getLabel());
    }

    @Test
    void averageCostPerPersonPerDayDividesByTravelersTimesDays() {
        List<ChartItem> items = TripAnalytics.averageCostPerPersonPerDayByDestination(sampleTrips());

        // Paris: 7500 / (2*7 + 1*3) = 7500 / 17 = 441.18 ; Tokyo: 5050 / 10 = 505.00
        assertEquals(441.18, valueOf(items, "Paris, France"), 0.001);
        assertEquals(505.00, valueOf(items, "Tokyo, Japan"), 0.001);
    }

    @Test
    void totalBudgetAddsUpEveryTripToTheSameDestination() {
        List<ChartItem> items = TripAnalytics.totalBudgetByDestination(sampleTrips());

        assertEquals("Paris, France", items.get(0).getLabel());
        assertEquals(7500.00, items.get(0).getValue(), 0.001);
        assertEquals(5050.00, items.get(1).getValue(), 0.001);
    }

    @Test
    void spendingByCategoryHasSevenCategoriesThatAddUpToTheTotalBudget() {
        List<ChartItem> items = TripAnalytics.spendingByCategory(sampleTrips());

        assertEquals(7, items.size());
        assertEquals(4350.00, valueOf(items, "Flights"), 0.001);
        assertEquals(4220.00, valueOf(items, "Hotels"), 0.001);
        assertEquals(1490.00, valueOf(items, "Food"), 0.001);
        assertEquals(1400.00, valueOf(items, "Activities"), 0.001);
        assertEquals(390.00, valueOf(items, "Travel insurance"), 0.001);
        assertEquals(350.00, valueOf(items, "Local transportation"), 0.001);
        assertEquals(350.00, valueOf(items, "Other expenses"), 0.001);
        double sum = 0;
        for (ChartItem item : items) {
            sum += item.getValue();
        }
        assertEquals(TripAnalytics.totalBudget(sampleTrips()), sum, 0.001);
    }

    @Test
    void tripsAreCountedByGroupSize() {
        List<ChartItem> items = TripAnalytics.tripsByGroupSize(sampleTrips());

        assertEquals(2, valueOf(items, "Solo (1)"), 0.001);
        assertEquals(1, valueOf(items, "Couple (2)"), 0.001);
        assertEquals(0, valueOf(items, "Small group (3-5)"), 0.001);
        assertEquals(0, valueOf(items, "Large group (6+)"), 0.001);
    }

    @Test
    void groupSizeBoundariesAre1_2_5_and_6() {
        List<Trip> trips = new ArrayList<>();
        trips.add(trip(10001, "A", 3, 1, 0, 0, 0, 0, 0, 0, 0));
        trips.add(trip(10002, "A", 5, 1, 0, 0, 0, 0, 0, 0, 0));
        trips.add(trip(10003, "A", 6, 1, 0, 0, 0, 0, 0, 0, 0));
        List<ChartItem> items = TripAnalytics.tripsByGroupSize(trips);

        assertEquals(2, valueOf(items, "Small group (3-5)"), 0.001);
        assertEquals(1, valueOf(items, "Large group (6+)"), 0.001);
    }

    @Test
    void headlineNumbers() {
        assertEquals(2, TripAnalytics.destinationCount(sampleTrips()));
        assertEquals(4, TripAnalytics.totalTravelers(sampleTrips()));
        assertEquals(12550.00, TripAnalytics.totalBudget(sampleTrips()), 0.001);
    }

    // ---- boundary conditions

    @Test
    void noTripsGivesEmptyListsAndZeros() {
        List<Trip> none = new ArrayList<>();

        assertTrue(TripAnalytics.averageCostPerPersonByDestination(none).isEmpty());
        assertTrue(TripAnalytics.averageCostPerPersonPerDayByDestination(none).isEmpty());
        assertTrue(TripAnalytics.totalBudgetByDestination(none).isEmpty());
        assertEquals(0.0, TripAnalytics.totalBudget(none), 0.001);
        assertEquals(0, TripAnalytics.destinationCount(none));
        for (ChartItem item : TripAnalytics.spendingByCategory(none)) {
            assertEquals(0.0, item.getValue(), 0.001);
        }
    }

    @Test
    void aNullListIsTreatedLikeAnEmptyList() {
        assertTrue(TripAnalytics.averageCostPerPersonByDestination(null).isEmpty());
        assertEquals(0, TripAnalytics.totalTravelers(null));
        assertEquals(4, TripAnalytics.tripsByGroupSize(null).size());
    }

    @Test
    void theSameDestinationInADifferentLetterCaseIsOneDestination() {
        List<Trip> trips = new ArrayList<>();
        trips.add(trip(10001, "Paris, France", 1, 1, 100, 0, 0, 0, 0, 0, 0));
        trips.add(trip(10002, "  paris, france ", 1, 1, 300, 0, 0, 0, 0, 0, 0));

        List<ChartItem> items = TripAnalytics.averageCostPerPersonByDestination(trips);

        assertEquals(1, items.size());
        assertEquals("Paris, France", items.get(0).getLabel());
        assertEquals(200.00, items.get(0).getValue(), 0.001);
    }

    @Test
    void aDestinationWithNoTravelersIsLeftOutOfThePerPersonCharts() {
        List<Trip> trips = new ArrayList<>();
        trips.add(trip(10001, "Nowhere", 0, 5, 100, 0, 0, 0, 0, 0, 0));

        assertTrue(TripAnalytics.averageCostPerPersonByDestination(trips).isEmpty());
        assertTrue(TripAnalytics.averageCostPerPersonPerDayByDestination(trips).isEmpty());
    }

    @Test
    void aTripWithMissingFieldsDoesNotCrashTheCalculations() {
        List<Trip> trips = new ArrayList<>();
        trips.add(new Trip());
        trips.add(null);

        assertEquals(0.0, TripAnalytics.totalBudget(trips), 0.001);
        assertEquals(1, TripAnalytics.destinationCount(trips));
        assertEquals(1, valueOf(TripAnalytics.tripsByGroupSize(trips), "Solo (1)"), 0.001);
    }

    @Test
    void theReportCountsTripsAndBuildsAllFiveCharts() {
        AnalyticsReport report = AnalyticsReport.from(sampleTrips());

        assertEquals(3, report.getTotalTrips());
        assertEquals(2, report.getDestinationCount());
        assertEquals(4, report.getTotalTravelers());
        assertEquals("$12,550.00", report.getTotalBudgetText());
        assertEquals("$3,137.50", report.getAveragePerPersonText());
        assertEquals("Tokyo, Japan ($5,050.00 per person)", report.getTopDestinationText());
        assertEquals(2, report.getAveragePerPersonChart().getBars().size());
        assertEquals(2, report.getAveragePerPersonPerDayChart().getBars().size());
        assertEquals(2, report.getTotalBudgetChart().getBars().size());
        assertEquals(7, report.getCategoryChart().getSlices().size());
        assertEquals(2, report.getGroupSizeChart().getSlices().size());
    }

    @Test
    void theReportForAnEmptyDatabaseIsEmpty() {
        AnalyticsReport report = AnalyticsReport.from(new ArrayList<>());

        assertTrue(report.isEmpty());
        assertEquals("$0.00", report.getAveragePerPersonText());
        assertTrue(report.getAveragePerPersonChart().isEmpty());
        assertTrue(report.getCategoryChart().isEmpty());
    }
}

package ca.hccis.travelBudgetPlanner.analytics;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The calculations behind the charts. Every method takes the list of trips read from the database and returns plain
 * numbers, so they can be tested without a database or a web server.
 * <p>
 * All costs use the BA formula in {@link TripBO}. An "average" is always a weighted average: total money divided by
 * total people (or total person-days), not an average of averages.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public final class TripAnalytics {

    private TripAnalytics() {
    }

    private static double d(Double value) {
        return value == null ? 0.0 : value;
    }

    private static int n(Integer value) {
        return value == null ? 0 : value;
    }

    /** Running totals for one destination. */
    private static class Totals {
        String label;
        double cost;
        int travelers;
        int personDays;
    }

    private static Map<String, Totals> groupByDestination(List<Trip> trips) {
        Map<String, Totals> map = new LinkedHashMap<>();
        if (trips == null) {
            return map;
        }
        for (Trip trip : trips) {
            if (trip == null) {
                continue;
            }
            String name = trip.getDestinationName();
            String label = (name == null || name.isBlank()) ? "(no destination)" : name.trim();
            Totals totals = map.computeIfAbsent(label.toLowerCase(Locale.ROOT), key -> {
                Totals created = new Totals();
                created.label = label;
                return created;
            });
            totals.cost += TripBO.calculateTripCost(trip);
            totals.travelers += n(trip.getNumberOfTravelers());
            totals.personDays += n(trip.getNumberOfTravelers()) * n(trip.getNumberOfDays());
        }
        return map;
    }

    /** Biggest value first; the label breaks ties so the order is always the same. */
    private static List<ChartItem> sortHighToLow(List<ChartItem> items) {
        items.sort(Comparator.comparingDouble(ChartItem::getValue).reversed().thenComparing(ChartItem::getLabel));
        return items;
    }

    /**
     * Average price per person for each destination: total cost of all trips there divided by all travelers there.
     *
     * @param trips the trips from the database
     * @return one item per destination, most expensive first (destinations with no travelers are left out)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<ChartItem> averageCostPerPersonByDestination(List<Trip> trips) {
        List<ChartItem> items = new ArrayList<>();
        for (Totals totals : groupByDestination(trips).values()) {
            if (totals.travelers > 0) {
                items.add(new ChartItem(totals.label, TripBO.round(totals.cost / totals.travelers)));
            }
        }
        return sortHighToLow(items);
    }

    /**
     * Average price per person per day for each destination: total cost divided by (travelers x days).
     * Shows which places are expensive day to day, whatever the length of the trip.
     *
     * @param trips the trips from the database
     * @return one item per destination, most expensive first
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<ChartItem> averageCostPerPersonPerDayByDestination(List<Trip> trips) {
        List<ChartItem> items = new ArrayList<>();
        for (Totals totals : groupByDestination(trips).values()) {
            if (totals.personDays > 0) {
                items.add(new ChartItem(totals.label, TripBO.round(totals.cost / totals.personDays)));
            }
        }
        return sortHighToLow(items);
    }

    /**
     * Total money planned for each destination (all trips added together).
     *
     * @param trips the trips from the database
     * @return one item per destination, biggest total first
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<ChartItem> totalBudgetByDestination(List<Trip> trips) {
        List<ChartItem> items = new ArrayList<>();
        for (Totals totals : groupByDestination(trips).values()) {
            items.add(new ChartItem(totals.label, TripBO.round(totals.cost)));
        }
        return sortHighToLow(items);
    }

    /**
     * Where the money goes: all trips split into the cost categories of the BA formula. Per-person costs are
     * multiplied by the number of travelers, so the categories add up to the total budget.
     *
     * @param trips the trips from the database
     * @return seven items in a fixed order (flights, hotels, food, activities, insurance, transportation, other)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<ChartItem> spendingByCategory(List<Trip> trips) {
        double flights = 0, hotels = 0, food = 0, activities = 0, insurance = 0, transportation = 0, other = 0;
        if (trips != null) {
            for (Trip trip : trips) {
                if (trip == null) {
                    continue;
                }
                int travelers = n(trip.getNumberOfTravelers());
                int days = n(trip.getNumberOfDays());
                flights += d(trip.getFlightCost()) * travelers;
                hotels += d(trip.getHotelCostPerNight()) * days * travelers;
                food += d(trip.getFoodCostPerDay()) * days * travelers;
                activities += d(trip.getActivitiesCost()) * travelers;
                insurance += d(trip.getTravelInsurance()) * travelers;
                transportation += d(trip.getTransportationCost());
                other += d(trip.getOtherExpenses());
            }
        }
        List<ChartItem> items = new ArrayList<>();
        items.add(new ChartItem("Flights", TripBO.round(flights)));
        items.add(new ChartItem("Hotels", TripBO.round(hotels)));
        items.add(new ChartItem("Food", TripBO.round(food)));
        items.add(new ChartItem("Activities", TripBO.round(activities)));
        items.add(new ChartItem("Travel insurance", TripBO.round(insurance)));
        items.add(new ChartItem("Local transportation", TripBO.round(transportation)));
        items.add(new ChartItem("Other expenses", TripBO.round(other)));
        return items;
    }

    /**
     * How many trips were planned for each group size.
     *
     * @param trips the trips from the database
     * @return four items in a fixed order: solo (1), couple (2), small group (3-5), large group (6 or more)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<ChartItem> tripsByGroupSize(List<Trip> trips) {
        int solo = 0, couple = 0, small = 0, large = 0;
        if (trips != null) {
            for (Trip trip : trips) {
                if (trip == null) {
                    continue;
                }
                int travelers = n(trip.getNumberOfTravelers());
                if (travelers <= 1) {
                    solo++;
                } else if (travelers == 2) {
                    couple++;
                } else if (travelers <= 5) {
                    small++;
                } else {
                    large++;
                }
            }
        }
        List<ChartItem> items = new ArrayList<>();
        items.add(new ChartItem("Solo (1)", solo));
        items.add(new ChartItem("Couple (2)", couple));
        items.add(new ChartItem("Small group (3-5)", small));
        items.add(new ChartItem("Large group (6+)", large));
        return items;
    }

    /**
     * The total cost of every trip added together.
     *
     * @param trips the trips from the database
     * @return the total budget, rounded to cents
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static double totalBudget(List<Trip> trips) {
        double sum = 0;
        if (trips != null) {
            for (Trip trip : trips) {
                if (trip != null) {
                    sum += TripBO.calculateTripCost(trip);
                }
            }
        }
        return TripBO.round(sum);
    }

    /**
     * The number of people who travel, counted trip by trip.
     *
     * @param trips the trips from the database
     * @return the sum of numberOfTravelers
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static int totalTravelers(List<Trip> trips) {
        int sum = 0;
        if (trips != null) {
            for (Trip trip : trips) {
                if (trip != null) {
                    sum += n(trip.getNumberOfTravelers());
                }
            }
        }
        return sum;
    }

    /**
     * How many different destinations there are (the same name in a different letter case counts once).
     *
     * @param trips the trips from the database
     * @return the number of destinations
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static int destinationCount(List<Trip> trips) {
        return groupByDestination(trips).size();
    }
}

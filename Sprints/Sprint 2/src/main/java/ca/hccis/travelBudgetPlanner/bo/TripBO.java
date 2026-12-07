package ca.hccis.travelBudgetPlanner.bo;

import ca.hccis.travelBudgetPlanner.model.Trip;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Business object holding the Travel Budget Planner calculations.
 * <p>
 * The formula comes from the BA's README:
 * <pre>
 * perPersonCost = flightCost + (days x hotelCostPerNight) + (days x foodCostPerDay)
 *                 + activitiesCost + travelInsurance
 * totalCost     = (perPersonCost x numberOfTravelers) + transportationCost + otherExpenses
 * </pre>
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class TripBO {

    private TripBO() {
        // static helper class - not meant to be instantiated
    }

    /**
     * Calculates what ONE traveler pays for flight, hotel, food, activities and insurance.
     *
     * @param trip the trip holding the cost variables
     * @return the per person cost (0 if the trip is null)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static double calculatePerPersonCost(Trip trip) {
        if (trip == null) {
            return 0;
        }
        int days = value(trip.getNumberOfDays());
        double perPerson = value(trip.getFlightCost())
                + days * value(trip.getHotelCostPerNight())
                + days * value(trip.getFoodCostPerDay())
                + value(trip.getActivitiesCost())
                + value(trip.getTravelInsurance());
        return round(perPerson);
    }

    /**
     * Calculates the total estimated cost of the whole trip (all travelers).
     *
     * @param trip the trip holding the cost variables
     * @return the total cost rounded to cents (0 if the trip is null)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static double calculateTripCost(Trip trip) {
        if (trip == null) {
            return 0;
        }
        double total = calculatePerPersonCost(trip) * value(trip.getNumberOfTravelers())
                + value(trip.getTransportationCost())
                + value(trip.getOtherExpenses());
        return round(total);
    }

    /**
     * Calculates the total cost divided across the travelers. Safe when travelers is 0 or missing.
     *
     * @param trip the trip holding the cost variables
     * @return the cost for each traveler, or 0 when there are no travelers
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static double calculateCostPerTraveler(Trip trip) {
        if (trip == null || value(trip.getNumberOfTravelers()) <= 0) {
            return 0;
        }
        return round(calculateTripCost(trip) / trip.getNumberOfTravelers());
    }

    /**
     * Rounds a money value to 2 decimal places (half up) so floating point noise like 0.1+0.2 never reaches the database.
     *
     * @param amount the raw amount
     * @return the amount rounded to cents
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static double round(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Checks the business rules for a trip. Used where Spring validation annotations are not available (the Sprint 2 JDBC version).
     *
     * @param trip the trip to check
     * @return a list of error messages - empty when the trip is valid
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static List<String> validate(Trip trip) {
        List<String> errors = new ArrayList<>();
        if (trip == null) {
            errors.add("Trip is required");
            return errors;
        }
        if (trip.getTravelId() == null || trip.getTravelId() < 10000 || trip.getTravelId() > 99999) {
            errors.add("Travel ID must be between 10000 and 99999");
        }
        if (trip.getDestinationName() == null || trip.getDestinationName().isBlank()) {
            errors.add("Destination name is required");
        } else if (trip.getDestinationName().length() > 30) {
            errors.add("Destination name must be at most 30 characters");
        }
        if (trip.getNumberOfTravelers() == null || trip.getNumberOfTravelers() < 1 || trip.getNumberOfTravelers() > 100) {
            errors.add("Number of travelers must be between 1 and 100");
        }
        if (trip.getNumberOfDays() == null || trip.getNumberOfDays() < 1 || trip.getNumberOfDays() > 365) {
            errors.add("Number of days must be between 1 and 365");
        }
        checkMoney(errors, "Flight cost", trip.getFlightCost());
        checkMoney(errors, "Hotel cost per night", trip.getHotelCostPerNight());
        checkMoney(errors, "Food cost per day", trip.getFoodCostPerDay());
        checkMoney(errors, "Transportation cost", trip.getTransportationCost());
        checkMoney(errors, "Activities cost", trip.getActivitiesCost());
        checkMoney(errors, "Travel insurance", trip.getTravelInsurance());
        checkMoney(errors, "Other expenses", trip.getOtherExpenses());
        return errors;
    }

    private static void checkMoney(List<String> errors, String label, Double value) {
        if (value == null) {
            errors.add(label + " is required");
        } else if (value < 0) {
            errors.add(label + " cannot be negative");
        } else if (value > 999999.99) {
            errors.add(label + " is too large");
        }
    }

    private static double value(Double d) {
        return d == null ? 0 : d;
    }

    private static int value(Integer i) {
        return i == null ? 0 : i;
    }
}

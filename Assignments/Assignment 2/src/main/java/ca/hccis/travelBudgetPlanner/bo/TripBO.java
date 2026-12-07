package ca.hccis.travelBudgetPlanner.bo;

import ca.hccis.travelBudgetPlanner.entity.Trip;

/**
 * Determines the cost of a trip based on the trip variables.
 * Business Object class for the Travel Budget Planner application.
 * <p>
 * The calculation is the one specified in the project README:
 * <pre>
 * perPersonCost = flightCost
 *               + (numberOfDays x hotelCostPerNight)
 *               + (numberOfDays x foodCostPerDay)
 *               + activitiesCost
 *               + travelInsurance
 *
 * totalCost     = (perPersonCost x numberOfTravelers)
 *               + transportationCost
 *               + otherExpenses
 * </pre>
 * Flight, hotel, food, activities and insurance are per-traveler amounts. Transportation
 * and other expenses are totals for the whole group. Results are rounded to cents.
 *
 * @author Peter Logan
 * @since 2026-10-04
 */
public class TripBO {

    /**
     * Calculates what one traveler is expected to spend (everything except the
     * group-wide transportation and other expenses).
     *
     * @param trip the Trip entity containing all cost variables
     * @return the per-person cost, or 0 if the trip is null
     */
    public static double calculatePerPersonCost(Trip trip) {
        if (trip == null) {
            return 0;
        }
        return roundToCents(rawPerPersonCost(trip));
    }

    /**
     * Calculates the total estimated cost of a trip based on all entered variables.
     *
     * @param trip the Trip entity containing all cost variables
     * @return the total estimated cost of the trip, or 0 if the trip is null
     */
    public static double calculateTripCost(Trip trip) {
        if (trip == null) {
            return 0;
        }
        double totalCost = (rawPerPersonCost(trip) * trip.getNumberOfTravelers())
                + trip.getTransportationCost()
                + trip.getOtherExpenses();
        return roundToCents(totalCost);
    }

    /**
     * Calculates the estimated cost for each traveler: the total trip cost shared equally
     * between the travelers (so the group-wide expenses are included).
     *
     * @param trip the Trip entity containing all cost variables
     * @return the total cost divided by the number of travelers, or 0 if there are no travelers
     */
    public static double calculateCostPerTraveler(Trip trip) {
        if (trip == null || trip.getNumberOfTravelers() <= 0) {
            return 0;
        }
        return roundToCents(calculateTripCost(trip) / trip.getNumberOfTravelers());
    }

    /** The per-person cost before rounding, so rounding only happens once at the end. */
    private static double rawPerPersonCost(Trip trip) {
        return trip.getFlightCost()
                + (trip.getNumberOfDays() * trip.getHotelCostPerNight())
                + (trip.getNumberOfDays() * trip.getFoodCostPerDay())
                + trip.getActivitiesCost()
                + trip.getTravelInsurance();
    }

    /** Rounds an amount to cents so floating point noise (0.30000000000000004) is never shown or stored. */
    private static double roundToCents(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}

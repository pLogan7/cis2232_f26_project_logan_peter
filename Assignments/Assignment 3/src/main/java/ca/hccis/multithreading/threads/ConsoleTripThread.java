package ca.hccis.multithreading.threads;

import ca.hccis.multithreading.SafeIO;
import ca.hccis.multithreading.TripAccumulator;
import ca.hccis.multithreading.TripFileWriter;
import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.util.CisUtility;

/**
 * Console-based thread for trip entry. Extends Thread to demonstrate thread creation via
 * inheritance. Gets the trip data from System.in, calculates the cost, updates the shared
 * accumulator, and writes the trip to the file.
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class ConsoleTripThread extends Thread {

    private static final int MAX_TRIPS = 3;
    private static final double MAX_COST = 999999.99;

    public ConsoleTripThread() {
        super("ConsoleThread");
    }

    @Override
    public void run() {
        SafeIO.println("[Console Thread] Starting...");
        SafeIO.println("[Console Thread] You will enter " + MAX_TRIPS + " trips below.");
        SafeIO.println();

        for (int i = 0; i < MAX_TRIPS; i++) {
            try {
                Trip trip = collectTripData();
                processTrip(trip);
            } catch (RuntimeException e) {
                // e.g. the input stream was closed - stop asking
                SafeIO.println("[Console Thread] Error: " + e.getMessage());
                break;
            }
        }

        SafeIO.println();
        SafeIO.println("[Console Thread] Finished. " + TripAccumulator.summary());
    }

    /** Collects trip data from the user via console input (every value is range-checked). */
    private Trip collectTripData() {
        Trip trip = new Trip();

        trip.setDestination(CisUtility.getInputString("[Console Thread] Destination", 1, 50));
        trip.setNumberOfTravelers(CisUtility.getInputInt("[Console Thread] Number of Travelers (1-100)", 1, 100));
        trip.setNumberOfDays(CisUtility.getInputInt("[Console Thread] Number of Days (1-365)", 1, 365));
        trip.setFlightCost(CisUtility.getInputDouble("[Console Thread] Flight Cost (per traveler)", 0, MAX_COST));
        trip.setHotelCostPerNight(CisUtility.getInputDouble("[Console Thread] Hotel Cost Per Night (per person)", 0, MAX_COST));
        trip.setFoodCostPerDay(CisUtility.getInputDouble("[Console Thread] Food Cost Per Day (per person)", 0, MAX_COST));
        trip.setTransportationCost(CisUtility.getInputDouble("[Console Thread] Transportation Cost (group total)", 0, MAX_COST));
        trip.setActivitiesCost(CisUtility.getInputDouble("[Console Thread] Activities Cost (per traveler)", 0, MAX_COST));
        trip.setTravelInsurance(CisUtility.getInputDouble("[Console Thread] Travel Insurance (per traveler)", 0, MAX_COST));
        trip.setOtherExpenses(CisUtility.getInputDouble("[Console Thread] Other Expenses (group total)", 0, MAX_COST));

        return trip;
    }

    /** Calculates the cost, updates the accumulator, shows the result and writes the trip to the file. */
    private void processTrip(Trip trip) {
        double totalCost = TripBO.calculateTripCost(trip);
        trip.setTotalCost(totalCost);
        trip.setId(TripAccumulator.record(totalCost));

        SafeIO.println();
        SafeIO.println("-----------------------------------------------------------");
        SafeIO.println("[Console Thread] Trip #" + trip.getId() + " - " + trip.getDestination());
        SafeIO.println("[Console Thread] Total Cost: $" + String.format("%.2f", totalCost));
        SafeIO.println("[Console Thread] Cost Per Person: $"
                + String.format("%.2f", TripBO.calculateCostPerTraveler(trip)));
        SafeIO.println("[Console Thread] Accumulator - " + TripAccumulator.summary());
        SafeIO.println("-----------------------------------------------------------");

        if (TripFileWriter.writeTripToFile(trip, getName())) {
            SafeIO.println("[Console Thread] Trip #" + trip.getId() + " written to file.");
        }
    }
}

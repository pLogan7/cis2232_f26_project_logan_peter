package ca.hccis.multithreading.threads;

import ca.hccis.multithreading.SafeIO;
import ca.hccis.multithreading.TripAccumulator;
import ca.hccis.multithreading.TripFileWriter;
import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;

/**
 * JOptionPane-based thread for trip entry. Implements Runnable to demonstrate thread creation
 * via the Runnable interface. Gets the trip data from dialogs, calculates the cost, updates the
 * shared accumulator, and writes the trip to the file.
 * <p>
 * Pressing Cancel on any dialog abandons the trip being entered (the original version treated
 * Cancel as a 0 and carried on, which produced trips with 0 travelers).
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class DialogTripThread implements Runnable {

    private static final int MAX_TRIPS = 3;
    private static final double MAX_COST = 999999.99;
    private static final String TITLE = "Travel Budget Planner";
    private static final String THREAD_NAME = "DialogThread";

    /** Thrown when the user presses Cancel (or closes) a dialog. */
    private static class CancelledException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        CancelledException() {
            super("cancelled");
        }
    }

    @Override
    public void run() {
        SafeIO.println("[Dialog Thread] Starting...");

        if (GraphicsEnvironment.isHeadless()) {
            SafeIO.println("[Dialog Thread] No display available - dialog input skipped.");
            return;
        }

        JOptionPane.showMessageDialog(null,
                "Dialog Thread: Enter trip details in the dialogs.\n"
                        + "You will enter up to " + MAX_TRIPS + " trips (Cancel skips a trip).",
                TITLE + " - Dialog Thread", JOptionPane.INFORMATION_MESSAGE);

        for (int i = 0; i < MAX_TRIPS; i++) {
            try {
                Trip trip = collectTripData();
                processTrip(trip);
            } catch (CancelledException e) {
                SafeIO.println("[Dialog Thread] Trip entry cancelled.");
            }
        }

        SafeIO.println();
        SafeIO.println("[Dialog Thread] Finished. " + TripAccumulator.summary());

        JOptionPane.showMessageDialog(null,
                "Dialog Thread Complete!\n\nTotal Entries: " + TripAccumulator.getTotalTripEntries()
                        + "\nTotal Combined Cost: $" + String.format("%.2f", TripAccumulator.getTotalCombinedCost()),
                TITLE + " - Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Collects trip data from the user via JOptionPane dialogs. */
    private Trip collectTripData() {
        Trip trip = new Trip();

        trip.setDestination(askString("Destination (1-50 characters):", 1, 50));
        trip.setNumberOfTravelers((int) askNumber("Number of Travelers (1-100):", 1, 100, true));
        trip.setNumberOfDays((int) askNumber("Number of Days (1-365):", 1, 365, true));
        trip.setFlightCost(askNumber("Flight Cost (per traveler):", 0, MAX_COST, false));
        trip.setHotelCostPerNight(askNumber("Hotel Cost Per Night (per person):", 0, MAX_COST, false));
        trip.setFoodCostPerDay(askNumber("Food Cost Per Day (per person):", 0, MAX_COST, false));
        trip.setTransportationCost(askNumber("Transportation Cost (group total):", 0, MAX_COST, false));
        trip.setActivitiesCost(askNumber("Activities Cost (per traveler):", 0, MAX_COST, false));
        trip.setTravelInsurance(askNumber("Travel Insurance (per traveler):", 0, MAX_COST, false));
        trip.setOtherExpenses(askNumber("Other Expenses (group total):", 0, MAX_COST, false));

        return trip;
    }

    /** Calculates the cost, updates the accumulator, shows the result and writes the trip to the file. */
    private void processTrip(Trip trip) {
        double totalCost = TripBO.calculateTripCost(trip);
        trip.setTotalCost(totalCost);
        trip.setId(TripAccumulator.record(totalCost));
        double perPerson = TripBO.calculateCostPerTraveler(trip);

        String resultMessage = String.format(
                "Trip #%d - %s%nTotal Cost: $%.2f%nCost Per Person: $%.2f%n%nAccumulator - %s",
                trip.getId(), trip.getDestination(), totalCost, perPerson, TripAccumulator.summary());
        JOptionPane.showMessageDialog(null, resultMessage,
                "Trip Result - Dialog Thread", JOptionPane.INFORMATION_MESSAGE);

        SafeIO.println();
        SafeIO.println("-----------------------------------------------------------");
        SafeIO.println("[Dialog Thread] Trip #" + trip.getId() + " - " + trip.getDestination());
        SafeIO.println("[Dialog Thread] Total Cost: $" + String.format("%.2f", totalCost));
        SafeIO.println("[Dialog Thread] Cost Per Person: $" + String.format("%.2f", perPerson));
        SafeIO.println("[Dialog Thread] Accumulator - " + TripAccumulator.summary());
        SafeIO.println("-----------------------------------------------------------");

        if (TripFileWriter.writeTripToFile(trip, THREAD_NAME)) {
            SafeIO.println("[Dialog Thread] Trip #" + trip.getId() + " written to file.");
        }
    }

    // =========================================================================
    // Helper methods for JOptionPane input
    // =========================================================================

    /** Asks for text of a given length; asks again if the length is wrong; Cancel throws CancelledException. */
    private String askString(String prompt, int minLength, int maxLength) {
        while (true) {
            String input = JOptionPane.showInputDialog(null, prompt, TITLE, JOptionPane.QUESTION_MESSAGE);
            if (input == null) {
                throw new CancelledException();
            }
            input = input.trim();
            if (input.length() >= minLength && input.length() <= maxLength) {
                return input;
            }
            JOptionPane.showMessageDialog(null,
                    "Please enter " + minLength + " to " + maxLength + " characters.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Asks for a number within a range; asks again if it is not a valid number or is out of range;
     * Cancel throws CancelledException.
     *
     * @param wholeNumber true if only whole numbers are accepted
     */
    private double askNumber(String prompt, double min, double max, boolean wholeNumber) {
        while (true) {
            String input = JOptionPane.showInputDialog(null, prompt, TITLE, JOptionPane.QUESTION_MESSAGE);
            if (input == null) {
                throw new CancelledException();
            }
            try {
                double value = wholeNumber ? Integer.parseInt(input.trim()) : Double.parseDouble(input.trim());
                if (!Double.isNaN(value) && !Double.isInfinite(value) && value >= min && value <= max) {
                    return value;
                }
                JOptionPane.showMessageDialog(null,
                        "Please enter a value between " + min + " and " + max + ".",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null,
                        wholeNumber ? "Please enter a whole number." : "Please enter a valid number.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}

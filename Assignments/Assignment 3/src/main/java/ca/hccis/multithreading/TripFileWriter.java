package ca.hccis.multithreading;

import ca.hccis.travelBudgetPlanner.entity.Trip;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles writing Trip entries to a file. Thread-safe so both threads can write entries without
 * corrupting the file. One file is created per run of the program and every entry from both the
 * console thread and the dialog thread is appended to it.
 *
 * @author Peter Logan
 * @since 2026-10-18
 */
public class TripFileWriter {

    private static final String FOLDER = "c:\\cis2232\\";
    private static final String FILE_PREFIX = "TravelBudgetTrips";

    /** Fixed when the class is first used, so every write of this run goes to the same file. */
    private static final String FULL_PATH = FOLDER + FILE_PREFIX
            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".txt";

    /**
     * Appends a Trip entry to the report file (creating the folder and file if needed).
     *
     * @param trip       the Trip object to write to file
     * @param threadName identifies which thread created this entry
     * @return true if the entry was written
     */
    public static synchronized boolean writeTripToFile(Trip trip, String threadName) {
        try {
            Path folder = Paths.get(FOLDER);
            Files.createDirectories(folder);

            try (PrintWriter writer = new PrintWriter(new FileWriter(FULL_PATH, true))) {
                writer.println("-----------------------------------------------------------");
                writer.println("Source: " + threadName);
                writer.println("Timestamp: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                writer.println("-----------------------------------------------------------");
                writer.println("ID: " + trip.getId());
                writer.println("Destination: " + trip.getDestination());
                writer.println("Number of Travelers: " + trip.getNumberOfTravelers());
                writer.println("Number of Days: " + trip.getNumberOfDays());
                writer.println("Flight Cost (per traveler): $" + String.format("%.2f", trip.getFlightCost()));
                writer.println("Hotel Cost Per Night (per person): $" + String.format("%.2f", trip.getHotelCostPerNight()));
                writer.println("Food Cost Per Day (per person): $" + String.format("%.2f", trip.getFoodCostPerDay()));
                writer.println("Transportation Cost (group): $" + String.format("%.2f", trip.getTransportationCost()));
                writer.println("Activities Cost (per traveler): $" + String.format("%.2f", trip.getActivitiesCost()));
                writer.println("Travel Insurance (per traveler): $" + String.format("%.2f", trip.getTravelInsurance()));
                writer.println("Other Expenses (group): $" + String.format("%.2f", trip.getOtherExpenses()));
                writer.println("Total Cost: $" + String.format("%.2f", trip.getTotalCost()));
                double perPerson = trip.getNumberOfTravelers() > 0 ? trip.getTotalCost() / trip.getNumberOfTravelers() : 0;
                writer.println("Cost Per Person: $" + String.format("%.2f", perPerson));
                writer.println();
            }
            return true;
        } catch (IOException e) {
            SafeIO.println("[ERROR] Could not write to file: " + e.getMessage());
            return false;
        }
    }

    /** @return the full path of the file this run writes to */
    public static String getFilePath() {
        return FULL_PATH;
    }
}

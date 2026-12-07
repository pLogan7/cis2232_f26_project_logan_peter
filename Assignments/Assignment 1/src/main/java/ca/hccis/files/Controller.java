/**
 * CIS2232 Assignment 1
 * Travel Budget Planner
 *
 * @author Peter Logan
 * @BA/BusinessClient Yasir Al Muhib
 * @ProjectManager/QA Bivan Fedha
 * @since 09/21/2026
 */

package ca.hccis.files;

import ca.hccis.files.entity.Trip;
import ca.hccis.files.util.CisUtility;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.TreeMap;

/**
 * Controls the overall flow of the program.
 * Trips are kept in a map (keyed by travel id) and saved to / read from a
 * JSON file (one JSON object per line) using Gson.
 *
 * @author Peter Logan
 * @since 2026-09-17
 */
public class Controller {

    // Constants for color to set console output to Teal (the project base color)
    private static final String TEAL = "\u001B[36m";
    private static final String RESET = "\u001B[0m";

    public static final String EXIT = "X";

    public static final String MENU = TEAL + "A) Add" + System.lineSeparator()
            + "E) Edit" + System.lineSeparator()
            + "V) View" + System.lineSeparator()
            + EXIT + ") Exit"
            + System.lineSeparator() + RESET;

    public static final String MESSAGE_ERROR = "Error";
    public static final String MESSAGE_EXIT = "Goodbye";
    public static final String MESSAGE_SUCCESS = "Success";

    // TreeMap keeps the trips sorted by travel id when they are displayed.
    private static final Map<Integer, Trip> tripMap = new TreeMap<>();
    private static final Gson gson = new Gson();

    public static final String PATH_NAME = "c:\\cis2232\\data_Logan_Peter.json";

    public static void main(String[] args) {

        initialize();

        String menuOption;

        do {
            menuOption = CisUtility.getInputString(MENU).trim().toUpperCase();

            switch (menuOption) {
                case EXIT:
                    System.out.println(MESSAGE_EXIT);
                    break; // Break out of the loop as we're finished.
                case "A":
                    add();
                    break;
                case "E":
                    edit();
                    break;
                case "V":
                    viewAll();
                    break;
                default:
                    System.out.println(MESSAGE_ERROR);
                    break;
            }
        } while (!menuOption.equals(EXIT));
    }

    /**
     * Processing for menu option A (Add). Asks for the travel id first so that a
     * duplicate can be handled before the user has to type in every other value.
     */
    public static void add() {
        System.out.print(TEAL);
        try {
            System.out.println("--Add Trip--");
            int travelId = CisUtility.getInputInt("Enter unique travel ID ("
                    + Trip.MIN_TRAVEL_ID + "-" + Trip.MAX_TRAVEL_ID + ")",
                    Trip.MIN_TRAVEL_ID, Trip.MAX_TRAVEL_ID);

            Trip existing = tripMap.get(travelId);
            if (existing != null) {
                boolean answer = CisUtility.getInputBoolean("Travel ID already exists. Overwrite?");
                if (!answer) {
                    System.out.println("Trip was not added.");
                    return;
                }
            }

            Trip newTrip = new Trip();
            newTrip.setTravelId(travelId);
            // Keep the id of an overwritten trip, otherwise use the next free id.
            newTrip.setId(existing != null ? existing.getId() : nextId());
            newTrip.getInformation();

            tripMap.put(newTrip.getTravelId(), newTrip);
            writeAll();
            System.out.println(MESSAGE_SUCCESS);
        } finally {
            System.out.print(RESET);
        }
    }

    /** Processing for menu option E (Edit). */
    public static void edit() {
        System.out.print(TEAL);
        try {
            System.out.println("--Edit Trip--");
            int travelId = CisUtility.getInputInt("Enter the travel ID of the trip to edit");
            Trip editingTrip = tripMap.get(travelId);

            if (editingTrip == null) {
                System.out.println("No trip found with travel ID " + travelId + ".");
                return;
            }

            System.out.println("Editing: " + editingTrip);
            editingTrip.edit();
            writeAll(); // save to file
            System.out.println(MESSAGE_SUCCESS);
        } finally {
            System.out.print(RESET);
        }
    }

    /** Processing for menu option V (View All). The latest information is read from the file first. */
    public static void viewAll() {
        System.out.print(TEAL);
        try {
            readAll();

            System.out.println("--All Trips--");
            if (tripMap.isEmpty()) {
                System.out.println("No trips found.");
                return;
            }

            for (Trip current : tripMap.values()) {
                System.out.println(current);
            }
        } finally {
            System.out.print(RESET);
        }
    }

    /** Write all of the trips in the map to the JSON file (one JSON object per line). */
    public static void writeAll() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PATH_NAME, false))) {
            for (Trip current : tripMap.values()) {
                writer.append(gson.toJson(current));
                writer.append(System.lineSeparator());
            }
            System.out.println("Successfully written JSON string to file.");
        } catch (IOException e) {
            System.out.println("Unable to write to " + PATH_NAME + ": " + e.getMessage());
        }
    }

    /**
     * Read all of the trips from the JSON file into the map. The map is replaced so that
     * it always matches the file. A line that is not valid JSON is skipped.
     */
    public static void readAll() {
        if (!Files.exists(Paths.get(PATH_NAME))) {
            return;
        }

        Map<Integer, Trip> fromFile = new TreeMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(PATH_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // ignore empty lines
                }
                try {
                    Trip tripFromJson = gson.fromJson(line, Trip.class);
                    if (tripFromJson != null) {
                        fromFile.put(tripFromJson.getTravelId(), tripFromJson);
                    }
                } catch (JsonSyntaxException e) {
                    System.out.println("Skipping a line that could not be read: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Unable to read " + PATH_NAME + ": " + e.getMessage());
            return; // keep what we have in memory
        }

        tripMap.clear();
        tripMap.putAll(fromFile);
    }

    /**
     * Set up the data file. Creates the c:\cis2232 folder if needed and either loads the
     * existing trips or creates the file with some sample trips.
     */
    public static void initialize() {

        Path path = Paths.get(PATH_NAME);

        Path directory = path.getParent();
        if (directory != null) {
            try {
                Files.createDirectories(directory);
            } catch (IOException e) {
                System.out.println("Unable to create directory " + directory + ": " + e.getMessage());
                return;
            }
        }

        if (Files.exists(path)) {
            System.out.println("Trips exist.");
            readAll();
        } else {
            Trip trip1 = new Trip(1, 10123, "Miami", 2, 4, 450.00, 160.00, 55.00, 90.00, 120.00, 35.00, 60.00);
            Trip trip2 = new Trip(2, 10145, "Toronto", 1, 4, 275.00, 120.00, 45.00, 40.00, 100.00, 20.00, 25.00);
            Trip trip3 = new Trip(3, 12489, "Sydney", 3, 3, 1900.00, 170.00, 65.00, 150.00, 200.00, 60.00, 80.00);
            Trip trip4 = new Trip(4, 31772, "New York City", 5, 5, 380.00, 210.00, 70.00, 120.00, 150.00, 30.00, 100.00);
            Trip trip5 = new Trip(5, 24782, "Charlottetown", 2, 10, 0.00, 140.00, 50.00, 200.00, 180.00, 0.00, 50.00);

            tripMap.put(trip1.getTravelId(), trip1);
            tripMap.put(trip2.getTravelId(), trip2);
            tripMap.put(trip3.getTravelId(), trip3);
            tripMap.put(trip4.getTravelId(), trip4);
            tripMap.put(trip5.getTravelId(), trip5);

            writeAll();
        }
    }

    /** @return the next unused id */
    private static int nextId() {
        int max = 0;
        for (Trip current : tripMap.values()) {
            max = Math.max(max, current.getId());
        }
        return max + 1;
    }
}

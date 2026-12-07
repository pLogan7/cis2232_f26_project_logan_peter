package ca.hccis.travelBudgetPlanner.client;

import ca.hccis.travelBudgetPlanner.client.model.Trip;
import ca.hccis.travelBudgetPlanner.client.util.CisUtility;
import ca.hccis.travelBudgetPlanner.client.util.UtilityRest;
import ca.hccis.travelBudgetPlanner.client.util.UtilityRest.Result;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;


/**
 * Console client for the Trip REST service. Menu: View all, Get one, Add, Update, Delete, secure Profile, eXit.
 * Start the web application first, then run this class.
 * <p>
 * A different server can be given as the first program argument, e.g.
 * <code>http://localhost:8080/api/TripService/v1/trips</code>
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class Controller {

    private static final String DEFAULT_URL = "http://localhost:8080/api/TripService/v1/trips";
    private static final String MENU = "\nMain Menu\n"
            + "V) View all trips\n"
            + "G) Get one trip\n"
            + "A) Add a trip\n"
            + "U) Update a trip\n"
            + "D) Delete a trip\n"
            + "S) Secure service (needs a Google JWT)\n"
            + "X) eXit";
    private static final Gson GSON = new Gson();
    private static String baseUrl = DEFAULT_URL;

    public static void main(String[] args) {
        if (args.length > 0) {
            baseUrl = args[0];
        }
        System.out.println("Using service: " + baseUrl);
        boolean done = false;
        do {
            System.out.println(MENU);
            String choice = CisUtility.getInputString("Choice").trim().toUpperCase();
            switch (choice) {
                case "V" -> viewAll();
                case "G" -> getOne();
                case "A" -> add();
                case "U" -> update();
                case "D" -> delete();
                case "S" -> secureProfile();
                case "X" -> done = true;
                default -> System.out.println("INVALID OPTION");
            }
        } while (!done);
        System.out.println("Goodbye");
    }

    private static void viewAll() {
        Result r = UtilityRest.get(baseUrl);
        if (r.is(204)) {
            System.out.println("The service has no trips.");
        } else if (r.is(200)) {
            Trip[] trips = parse(r.body(), Trip[].class);
            if (trips != null) {
                for (Trip t : trips) {
                    System.out.println(t.toSummary());
                }
                System.out.println(trips.length + " trip(s)");
            }
        } else {
            report(r);
        }
    }

    private static void getOne() {
        int id = CisUtility.getInputInt("Database id of the trip");
        Result r = UtilityRest.get(baseUrl + "/" + id);
        if (r.is(200)) {
            System.out.println(parse(r.body(), Trip.class));
        } else if (r.is(404)) {
            System.out.println("No trip with id " + id);
        } else {
            report(r);
        }
    }

    private static void add() {
        Trip trip = new Trip();
        trip.getInformation();
        Result r = UtilityRest.send("POST", baseUrl, GSON.toJson(trip), null);
        if (r.is(201)) {
            System.out.println("Added: " + parse(r.body(), Trip.class));
        } else if (r.is(400)) {
            System.out.println("The server rejected the data (400 Bad Request): " + r.body());
        } else if (r.is(409)) {
            System.out.println("Not added - duplicate (409 Conflict): " + r.body());
        } else {
            report(r);
        }
    }

    private static void update() {
        int id = CisUtility.getInputInt("Database id of the trip to update");
        Result current = UtilityRest.get(baseUrl + "/" + id);
        if (current.is(404)) {
            System.out.println("No trip with id " + id);
            return;
        }
        if (!current.is(200)) {
            report(current);
            return;
        }
        System.out.println("Current: " + parse(current.body(), Trip.class));
        System.out.println("Enter the NEW values:");
        Trip trip = new Trip();
        trip.getInformation();
        Result r = UtilityRest.send("PUT", baseUrl + "/" + id, GSON.toJson(trip), null);
        if (r.is(200)) {
            System.out.println("Updated: " + parse(r.body(), Trip.class));
        } else if (r.is(400)) {
            System.out.println("The server rejected the data (400 Bad Request): " + r.body());
        } else if (r.is(409)) {
            System.out.println("Not updated - duplicate (409 Conflict): " + r.body());
        } else {
            report(r);
        }
    }

    private static void delete() {
        int id = CisUtility.getInputInt("Database id of the trip to delete");
        Result r = UtilityRest.send("DELETE", baseUrl + "/" + id, null, null);
        if (r.is(204)) {
            System.out.println("Deleted trip " + id);
        } else if (r.is(404)) {
            System.out.println("No trip with id " + id);
        } else {
            report(r);
        }
    }

    /** Calls the secured service. 401 = no/invalid token, 403 = valid token but not allowed, 200 = success. */
    private static void secureProfile() {
        String secureUrl = baseUrl.replace("/api/TripService/v1/trips", "/apisecure/v1/user-profile");
        String token = CisUtility.getInputString("Paste a Google ID token (JWT), or press Enter to call WITHOUT one");
        Result r = UtilityRest.send("GET", secureUrl, null, token);
        switch (r.status()) {
            case 200 -> System.out.println("Accepted (200): " + r.body());
            case 401 -> System.out.println("Rejected (401 Unauthorized): missing, expired or invalid token");
            case 403 -> System.out.println("Rejected (403 Forbidden): valid token, but this e-mail is not allowed");
            default -> report(r);
        }
    }

    private static <T> T parse(String json, Class<T> type) {
        try {
            return GSON.fromJson(json, type);
        } catch (JsonSyntaxException e) {
            System.out.println("The server sent JSON this client could not read: " + e.getMessage());
            return null;
        }
    }

    private static void report(Result r) {
        System.out.println("Unexpected response (" + r.status() + "): " + r.body());
    }
}

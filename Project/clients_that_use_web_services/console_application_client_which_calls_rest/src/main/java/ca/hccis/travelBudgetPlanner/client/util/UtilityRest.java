package ca.hccis.travelBudgetPlanner.client.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Sends the HTTP calls to the REST service and gives back the status code and body.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public final class UtilityRest {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();

    private UtilityRest() {
    }

    /** Status code + body of a response. Status -1 means the server could not be reached at all. */
    public record Result(int status, String body) {
        public boolean is(int code) {
            return status == code;
        }
    }

    /**
     * Calls the service.
     *
     * @param method GET, POST, PUT or DELETE
     * @param url the full URL
     * @param jsonBody JSON to send (null for GET and DELETE)
     * @param bearerToken JWT for the secure services (null if not needed)
     * @return the status and body
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static Result send(String method, String url, String jsonBody, String bearerToken) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json");
            if (bearerToken != null && !bearerToken.isBlank()) {
                builder.header("Authorization", "Bearer " + bearerToken.trim());
            }
            if (jsonBody != null) {
                builder.header("Content-Type", "application/json");
                builder.method(method, HttpRequest.BodyPublishers.ofString(jsonBody));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new Result(response.statusCode(), response.body());
        } catch (IOException e) {
            return new Result(-1, "Could not reach the server: " + e.getMessage()
                    + "\nIs the Travel Budget Planner web application running?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Result(-1, "The call was interrupted");
        } catch (IllegalArgumentException e) {
            return new Result(-1, "Bad URL: " + url);
        }
    }

    public static Result get(String url) {
        return send("GET", url, null, null);
    }
}

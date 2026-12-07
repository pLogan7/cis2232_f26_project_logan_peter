package ca.hccis.travelBudgetPlanner.insights.client;

import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Real JSON downloader using the JDK HttpClient. Has timeouts so a slow API can never freeze a web page.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Component
public class HttpJsonFetcher implements JsonFetcher {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Override
    public String fetch(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .header("User-Agent", "CIS2232-TravelBudgetPlanner/1.0")
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new InsightsException("The service answered with HTTP " + response.statusCode() + " for " + url);
            }
            return response.body();
        } catch (IOException e) {
            throw new InsightsException("Could not reach the service: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InsightsException("The call was interrupted", e);
        } catch (IllegalArgumentException e) {
            throw new InsightsException("Bad URL: " + url, e);
        }
    }
}

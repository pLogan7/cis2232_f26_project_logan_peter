package ca.hccis.travelBudgetPlanner.insights.service;

import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import ca.hccis.travelBudgetPlanner.insights.client.JsonFetcher;
import ca.hccis.travelBudgetPlanner.insights.SampleJson;
import ca.hccis.travelBudgetPlanner.insights.model.DestinationInsights;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the service with a FAKE fetcher, so the tests need no internet connection.
 *
 * @author Peter Logan
 * @since 2026-11-26
 */
class DestinationInsightsServiceTest {

    private static final String G = "http://fake/geo";
    private static final String F = "http://fake/forecast";
    private static final String C = "http://fake/country";
    private static final String X = "http://fake/exchange";

    private DestinationInsightsService serviceWith(JsonFetcher fetcher) {
        return new DestinationInsightsService(fetcher, G, F, C, X);
    }

    /** Answers each URL with the sample JSON from the parser test. */
    private JsonFetcher workingFetcher(List<String> calledUrls) {
        return url -> {
            calledUrls.add(url);
            if (url.startsWith(G)) return SampleJson.GEO_JSON;
            if (url.startsWith(F)) return SampleJson.WEATHER_JSON;
            if (url.startsWith(C)) return SampleJson.COUNTRY_JSON;
            if (url.startsWith(X)) return SampleJson.RATE_JSON;
            throw new InsightsException("unexpected url " + url);
        };
    }

    @Test
    void lookupChainsTheFourApisUsingEachResultInTheNextCall() {
        List<String> urls = new ArrayList<>();
        DestinationInsights result = serviceWith(workingFetcher(urls)).lookup("Paris, France", "CAD");

        assertEquals("Paris", result.getLocation().getName());
        assertEquals("Overcast", result.getWeather().getCurrentDescription());
        assertEquals("France", result.getCountry().getCommonName());
        assertEquals(0.64, result.getExchangeRate().getRate(), 0.0001);
        assertTrue(result.getWarnings().isEmpty());
        // only the city part (before the comma) is sent to the geocoder
        assertTrue(urls.get(0).contains("name=Paris&"));
        // the coordinates from call 1 are used in call 2, and the country code from call 1 in call 3
        assertTrue(urls.get(1).contains("latitude=48.85341"));
        assertTrue(urls.get(2).endsWith("/FR"));
        assertTrue(urls.get(3).contains("base=CAD&symbols=EUR"));
    }

    @Test
    void aFailingOptionalApiBecomesAWarningNotACrash() {
        JsonFetcher fetcher = url -> {
            if (url.startsWith(G)) return SampleJson.GEO_JSON;
            if (url.startsWith(C)) return SampleJson.COUNTRY_JSON;
            throw new InsightsException("HTTP 500");
        };
        DestinationInsights result = serviceWith(fetcher).lookup("Paris", "CAD");

        assertNotNull(result.getLocation());
        assertNull(result.getWeather());
        assertNull(result.getExchangeRate());
        assertEquals(2, result.getWarnings().size());
    }

    @Test
    void aBlankDestinationIsRejected() {
        assertThrows(InsightsException.class, () -> serviceWith(url -> "{}").lookup("  ", "CAD"));
    }

    @Test
    void cityPartKeepsOnlyTheTextBeforeTheComma() {
        assertEquals("Cape Town", DestinationInsightsService.cityPart("Cape Town, South Africa"));
        assertEquals("Rome", DestinationInsightsService.cityPart(" Rome "));
    }
}

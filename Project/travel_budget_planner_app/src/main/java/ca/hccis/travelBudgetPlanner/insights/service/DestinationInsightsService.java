package ca.hccis.travelBudgetPlanner.insights.service;

import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import ca.hccis.travelBudgetPlanner.insights.client.JsonFetcher;
import ca.hccis.travelBudgetPlanner.insights.model.CountryInfo;
import ca.hccis.travelBudgetPlanner.insights.model.DestinationInsights;
import ca.hccis.travelBudgetPlanner.insights.model.ExchangeRate;
import ca.hccis.travelBudgetPlanner.insights.model.GeoLocation;
import ca.hccis.travelBudgetPlanner.insights.model.WeatherReport;
import ca.hccis.travelBudgetPlanner.insights.parser.InsightsParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Looks up a destination using three free APIs (no API key needed):
 * <ol>
 *   <li>Open-Meteo geocoding - city name to latitude/longitude/country code</li>
 *   <li>Open-Meteo forecast - current weather and 7 day forecast for those coordinates</li>
 *   <li>ApiCountries - facts about the country (capital, languages, currency, flag)</li>
 *   <li>Frankfurter - exchange rate from the home currency (CAD) to the country's currency</li>
 * </ol>
 * Each call depends on the one before it (the geocoding result feeds the other three).
 * Only the geocoding step is required; if a later step fails the page still shows the rest plus a warning.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Service
public class DestinationInsightsService {

    private final JsonFetcher fetcher;
    private final String geocodingUrl;
    private final String forecastUrl;
    private final String countryUrl;
    private final String exchangeUrl;

    public DestinationInsightsService(JsonFetcher fetcher,
            @Value("${app.insights.geocoding-url:https://geocoding-api.open-meteo.com/v1/search}") String geocodingUrl,
            @Value("${app.insights.forecast-url:https://api.open-meteo.com/v1/forecast}") String forecastUrl,
            @Value("${app.insights.country-url:https://www.apicountries.com/alpha}") String countryUrl,
            @Value("${app.insights.exchange-url:https://api.frankfurter.dev/v1/latest}") String exchangeUrl) {
        this.fetcher = fetcher;
        this.geocodingUrl = geocodingUrl;
        this.forecastUrl = forecastUrl;
        this.countryUrl = countryUrl;
        this.exchangeUrl = exchangeUrl;
    }

    /**
     * Reduces a saved destination name like Paris, France to the city part used for searching.
     *
     * @param destination text typed by the user or stored with a trip
     * @return the text before the first comma, trimmed
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static String cityPart(String destination) {
        if (destination == null) {
            return "";
        }
        int comma = destination.indexOf(',');
        return (comma >= 0 ? destination.substring(0, comma) : destination).trim();
    }

    /**
     * Looks the destination up. The location is required; weather, country and exchange rate are optional extras.
     *
     * @param destination city name, e.g. Paris or Paris, France
     * @param homeCurrency the 3 letter currency to convert FROM, e.g. CAD
     * @return everything that could be found
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public DestinationInsights lookup(String destination, String homeCurrency) {
        String city = cityPart(destination);
        if (city.isEmpty()) {
            throw new InsightsException("Please enter a destination");
        }

        DestinationInsights insights = new DestinationInsights();

        // 1. Geocoding (required)
        String geoJson = fetcher.fetch(geocodingUrl + "?name=" + encode(city) + "&count=1&language=en&format=json");
        GeoLocation location = InsightsParser.parseGeoLocation(geoJson);
        insights.setLocation(location);

        // 2. Weather (uses the coordinates from step 1)
        try {
            String weatherJson = fetcher.fetch(forecastUrl + "?latitude=" + location.getLatitude()
                    + "&longitude=" + location.getLongitude()
                    + "&current=temperature_2m,weather_code,wind_speed_10m"
                    + "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum"
                    + "&timezone=auto&forecast_days=7");
            WeatherReport weather = InsightsParser.parseWeather(weatherJson);
            insights.setWeather(weather);
        } catch (InsightsException e) {
            insights.getWarnings().add("Weather is not available right now (" + e.getMessage() + ")");
        }

        // 3. Country (uses the country code from step 1)
        CountryInfo country = null;
        try {
            String code = location.getCountryCode();
            if (code == null || code.isEmpty()) {
                throw new InsightsException("the place has no country code");
            }
            String countryJson = fetcher.fetch(countryUrl + "/" + encode(code));
            country = InsightsParser.parseCountry(countryJson);
            insights.setCountry(country);
        } catch (InsightsException e) {
            insights.getWarnings().add("Country facts are not available right now (" + e.getMessage() + ")");
        }

        // 4. Exchange rate (uses the currency code from step 3)
        if (country != null && country.getCurrencyCode() != null && !country.getCurrencyCode().isEmpty()) {
            String target = country.getCurrencyCode();
            if (target.equalsIgnoreCase(homeCurrency)) {
                ExchangeRate same = new ExchangeRate();
                same.setBase(homeCurrency);
                same.setTarget(target);
                same.setRate(1.0);
                insights.setExchangeRate(same);
            } else {
                try {
                    String rateJson = fetcher.fetch(exchangeUrl + "?base=" + encode(homeCurrency)
                            + "&symbols=" + encode(target));
                    insights.setExchangeRate(InsightsParser.parseExchangeRate(rateJson, target));
                } catch (InsightsException e) {
                    insights.getWarnings().add("Exchange rate to " + target + " is not available (" + e.getMessage() + ")");
                }
            }
        }
        return insights;
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}

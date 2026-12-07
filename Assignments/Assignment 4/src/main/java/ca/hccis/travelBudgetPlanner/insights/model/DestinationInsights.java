package ca.hccis.travelBudgetPlanner.insights.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything learned about one destination. A part is null when its API call failed (see warnings).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class DestinationInsights {

    private GeoLocation location;
    private WeatherReport weather;
    private CountryInfo country;
    private ExchangeRate exchangeRate;
    private List<String> warnings = new ArrayList<>();

    public GeoLocation getLocation() { return location; }
    public void setLocation(GeoLocation location) { this.location = location; }

    public WeatherReport getWeather() { return weather; }
    public void setWeather(WeatherReport weather) { this.weather = weather; }

    public CountryInfo getCountry() { return country; }
    public void setCountry(CountryInfo country) { this.country = country; }

    public ExchangeRate getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(ExchangeRate exchangeRate) { this.exchangeRate = exchangeRate; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
}

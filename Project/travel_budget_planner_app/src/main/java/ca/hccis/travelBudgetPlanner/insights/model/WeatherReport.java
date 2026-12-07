package ca.hccis.travelBudgetPlanner.insights.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Current weather plus the daily forecast from the Open-Meteo forecast API.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class WeatherReport {

    private double currentTemperature;
    private double currentWindSpeed;
    private int currentWeatherCode;
    private String currentDescription;
    private String observedAt;
    private String temperatureUnit;
    private String windUnit;
    private String precipitationUnit;
    private List<DailyForecast> days = new ArrayList<>();

    public double getCurrentTemperature() { return currentTemperature; }
    public void setCurrentTemperature(double currentTemperature) { this.currentTemperature = currentTemperature; }

    public double getCurrentWindSpeed() { return currentWindSpeed; }
    public void setCurrentWindSpeed(double currentWindSpeed) { this.currentWindSpeed = currentWindSpeed; }

    public int getCurrentWeatherCode() { return currentWeatherCode; }
    public void setCurrentWeatherCode(int currentWeatherCode) { this.currentWeatherCode = currentWeatherCode; }

    public String getCurrentDescription() { return currentDescription; }
    public void setCurrentDescription(String currentDescription) { this.currentDescription = currentDescription; }

    public String getObservedAt() { return observedAt; }
    public void setObservedAt(String observedAt) { this.observedAt = observedAt; }

    public String getTemperatureUnit() { return temperatureUnit; }
    public void setTemperatureUnit(String temperatureUnit) { this.temperatureUnit = temperatureUnit; }

    public String getWindUnit() { return windUnit; }
    public void setWindUnit(String windUnit) { this.windUnit = windUnit; }

    public String getPrecipitationUnit() { return precipitationUnit; }
    public void setPrecipitationUnit(String precipitationUnit) { this.precipitationUnit = precipitationUnit; }

    public List<DailyForecast> getDays() { return days; }
    public void setDays(List<DailyForecast> days) { this.days = days; }
}

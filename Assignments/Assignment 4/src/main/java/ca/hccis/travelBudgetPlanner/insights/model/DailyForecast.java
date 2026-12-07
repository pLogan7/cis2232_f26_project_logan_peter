package ca.hccis.travelBudgetPlanner.insights.model;

/**
 * One day of the forecast.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class DailyForecast {

    private String date;
    private int weatherCode;
    private String description;
    private double maxTemp;
    private double minTemp;
    private double precipitation;

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getWeatherCode() { return weatherCode; }
    public void setWeatherCode(int weatherCode) { this.weatherCode = weatherCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getMaxTemp() { return maxTemp; }
    public void setMaxTemp(double maxTemp) { this.maxTemp = maxTemp; }

    public double getMinTemp() { return minTemp; }
    public void setMinTemp(double minTemp) { this.minTemp = minTemp; }

    public double getPrecipitation() { return precipitation; }
    public void setPrecipitation(double precipitation) { this.precipitation = precipitation; }
}

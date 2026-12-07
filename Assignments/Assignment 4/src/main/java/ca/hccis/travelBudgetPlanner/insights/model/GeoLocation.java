package ca.hccis.travelBudgetPlanner.insights.model;

/**
 * A place found by the Open-Meteo geocoding API.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class GeoLocation {

    private String name;
    private String country;
    private String countryCode;
    private String region;
    private double latitude;
    private double longitude;
    private String timezone;
    private long population;
    private double elevation;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public long getPopulation() { return population; }
    public void setPopulation(long population) { this.population = population; }

    public double getElevation() { return elevation; }
    public void setElevation(double elevation) { this.elevation = elevation; }
}

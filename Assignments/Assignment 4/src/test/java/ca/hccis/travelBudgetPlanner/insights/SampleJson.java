package ca.hccis.travelBudgetPlanner.insights;

/**
 * Sample JSON texts with the same shape as the real API responses. Shared by the insights tests
 * so no internet connection is needed to run them.
 *
 * @author Peter Logan
 * @since 2026-11-26
 */
public final class SampleJson {

    private SampleJson() {
    }

    public static final String GEO_JSON = "{\"results\":[{\"id\":2988507,\"name\":\"Paris\",\"latitude\":48.85341,"
            + "\"longitude\":2.3488,\"elevation\":42.0,\"feature_code\":\"PPLC\",\"country_code\":\"FR\","
            + "\"timezone\":\"Europe/Paris\",\"population\":2138551,\"country\":\"France\","
            + "\"admin1\":\"Ile-de-France\"}],\"generationtime_ms\":0.6}";

    public static final String WEATHER_JSON = "{\"latitude\":48.86,\"longitude\":2.36,\"timezone\":\"Europe/Paris\","
            + "\"current_units\":{\"time\":\"iso8601\",\"temperature_2m\":\"\u00b0C\",\"weather_code\":\"wmo code\","
            + "\"wind_speed_10m\":\"km/h\"},"
            + "\"current\":{\"time\":\"2026-12-05T10:00\",\"interval\":900,\"temperature_2m\":6.1,"
            + "\"weather_code\":3,\"wind_speed_10m\":11.2},"
            + "\"daily_units\":{\"time\":\"iso8601\",\"precipitation_sum\":\"mm\"},"
            + "\"daily\":{\"time\":[\"2026-12-05\",\"2026-12-06\"],\"weather_code\":[3,61],"
            + "\"temperature_2m_max\":[8.2,7.9],\"temperature_2m_min\":[3.1,4.0],\"precipitation_sum\":[0.0,2.4]}}";

    public static final String COUNTRY_JSON = "[{\"name\":{\"common\":\"France\",\"official\":\"French Republic\"},"
            + "\"capital\":[\"Paris\"],\"region\":\"Europe\",\"subregion\":\"Western Europe\","
            + "\"population\":67391582,\"languages\":{\"fra\":\"French\"},"
            + "\"currencies\":{\"EUR\":{\"name\":\"Euro\",\"symbol\":\"\u20ac\"}},"
            + "\"timezones\":[\"UTC+01:00\"],\"flags\":{\"png\":\"https://flagcdn.com/w320/fr.png\"}}]";

    public static final String RATE_JSON = "{\"amount\":1.0,\"base\":\"CAD\",\"date\":\"2026-12-04\",\"rates\":{\"EUR\":0.64}}";
}

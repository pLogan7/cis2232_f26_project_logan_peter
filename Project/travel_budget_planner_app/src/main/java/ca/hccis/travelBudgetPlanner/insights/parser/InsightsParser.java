package ca.hccis.travelBudgetPlanner.insights.parser;

import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import ca.hccis.travelBudgetPlanner.insights.model.CountryInfo;
import ca.hccis.travelBudgetPlanner.insights.model.DailyForecast;
import ca.hccis.travelBudgetPlanner.insights.model.ExchangeRate;
import ca.hccis.travelBudgetPlanner.insights.model.GeoLocation;
import ca.hccis.travelBudgetPlanner.insights.model.WeatherReport;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the JSON text of each external API into plain Java objects using org.json.
 * <p>
 * The JSON is more than one level deep (objects inside objects, arrays of objects, and parallel arrays), e.g.
 * <pre>
 * geocoding : { "results": [ { "name": "Paris", "latitude": 48.85, "country_code": "FR" ... } ] }
 * forecast  : { "current": { "temperature_2m": 6.1 }, "daily": { "time": [..], "temperature_2m_max": [..] } }
 * country   : [ { "name": { "common": "France" }, "currencies": { "EUR": { "name": "Euro" } }, "languages": { "fra": "French" } } ]
 * exchange  : { "base": "CAD", "rates": { "EUR": 0.64 } }
 * </pre>
 * The <code>opt...</code> methods are used on purpose: they return a default instead of throwing when a key is missing,
 * so a small change in an API's response does not crash the page.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public final class InsightsParser {

    private InsightsParser() {
    }

    /**
     * Parses the geocoding response and returns the best (first) match.
     *
     * @param json response of geocoding-api.open-meteo.com/v1/search
     * @return the first location
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static GeoLocation parseGeoLocation(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray results = root.optJSONArray("results");
            if (results == null || results.length() == 0) {
                throw new InsightsException("No place with that name was found");
            }
            JSONObject first = results.getJSONObject(0);
            GeoLocation g = new GeoLocation();
            g.setName(first.optString("name", ""));
            g.setCountry(first.optString("country", ""));
            g.setCountryCode(first.optString("country_code", ""));
            g.setRegion(first.optString("admin1", ""));
            g.setLatitude(first.optDouble("latitude", 0));
            g.setLongitude(first.optDouble("longitude", 0));
            g.setTimezone(first.optString("timezone", ""));
            g.setPopulation(first.optLong("population", 0));
            g.setElevation(first.optDouble("elevation", 0));
            return g;
        } catch (JSONException e) {
            throw new InsightsException("The location data could not be read", e);
        }
    }

    /**
     * Parses the forecast response (current conditions + daily arrays).
     *
     * @param json response of api.open-meteo.com/v1/forecast
     * @return the weather report
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static WeatherReport parseWeather(String json) {
        try {
            JSONObject root = new JSONObject(json);
            WeatherReport report = new WeatherReport();

            JSONObject current = root.optJSONObject("current");
            JSONObject currentUnits = root.optJSONObject("current_units");
            if (current != null) {
                report.setCurrentTemperature(current.optDouble("temperature_2m", Double.NaN));
                report.setCurrentWindSpeed(current.optDouble("wind_speed_10m", Double.NaN));
                report.setCurrentWeatherCode(current.optInt("weather_code", -1));
                report.setCurrentDescription(describeWeatherCode(report.getCurrentWeatherCode()));
                report.setObservedAt(current.optString("time", ""));
            }
            if (currentUnits != null) {
                report.setTemperatureUnit(currentUnits.optString("temperature_2m", "\u00b0C"));
                report.setWindUnit(currentUnits.optString("wind_speed_10m", "km/h"));
            }
            JSONObject dailyUnits = root.optJSONObject("daily_units");
            report.setPrecipitationUnit(dailyUnits == null ? "mm" : dailyUnits.optString("precipitation_sum", "mm"));

            JSONObject daily = root.optJSONObject("daily");
            if (daily != null) {
                JSONArray dates = daily.optJSONArray("time");
                JSONArray codes = daily.optJSONArray("weather_code");
                JSONArray maxes = daily.optJSONArray("temperature_2m_max");
                JSONArray mins = daily.optJSONArray("temperature_2m_min");
                JSONArray rain = daily.optJSONArray("precipitation_sum");
                int count = dates == null ? 0 : dates.length();
                List<DailyForecast> days = new ArrayList<>();
                // The API sends one array per measurement; index i of every array belongs to the same day
                for (int i = 0; i < count; i++) {
                    DailyForecast day = new DailyForecast();
                    day.setDate(dates.optString(i, ""));
                    day.setWeatherCode(codes == null ? -1 : codes.optInt(i, -1));
                    day.setDescription(describeWeatherCode(day.getWeatherCode()));
                    day.setMaxTemp(maxes == null ? Double.NaN : maxes.optDouble(i, Double.NaN));
                    day.setMinTemp(mins == null ? Double.NaN : mins.optDouble(i, Double.NaN));
                    day.setPrecipitation(rain == null ? 0 : rain.optDouble(i, 0));
                    days.add(day);
                }
                report.setDays(days);
            }
            return report;
        } catch (JSONException e) {
            throw new InsightsException("The weather data could not be read", e);
        }
    }

    /**
     * Parses the country response (REST Countries v3.1 style, newer wrapped style, or a simple flat style). The service sends an array with one country, but an object is accepted too.
     *
     * @param json response of the country service /alpha/{code}
     * @return the country facts
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static CountryInfo parseCountry(String json) {
        try {
            JSONObject c = unwrapCountry(json == null ? "" : json.trim());
            CountryInfo info = new CountryInfo();

            // v3.1 sends "name": {"common": ..}; the newer v5 style sends "names": {"common": ..}
            JSONObject name = c.optJSONObject("name") != null ? c.optJSONObject("name") : c.optJSONObject("names");
            if (name != null) {
                info.setCommonName(name.optString("common", ""));
                info.setOfficialName(name.optString("official", ""));
            } else {
                info.setCommonName(c.optString("name", ""));   // simple style: "name": "Italy"
            }
            info.setCapital(firstText(c, "capital"));
            info.setRegion(c.optString("region", ""));
            info.setSubregion(c.optString("subregion", ""));
            info.setPopulation(c.optLong("population", 0));

            info.setLanguages(readLanguages(c));
            readCurrency(c, info);

            JSONArray zones = c.optJSONArray("timezones");
            List<String> zoneNames = new ArrayList<>();
            for (int i = 0; zones != null && i < zones.length(); i++) {
                zoneNames.add(zones.optString(i, ""));
            }
            info.setTimezones(zoneNames);

            JSONObject flags = c.optJSONObject("flags") != null ? c.optJSONObject("flags") : c.optJSONObject("flag");
            if (flags != null) {
                String png = flags.optString("png", flags.optString("url_png", ""));
                info.setFlagUrl(png.isEmpty() ? flags.optString("svg", "") : png);
            } else {
                info.setFlagUrl(c.optString("flag", ""));   // simple style: "flag": "https://..."
            }

            // If NOTHING useful was found the JSON did not have the shape we expected: say so instead of showing a blank card
            boolean nothingFound = blank(info.getCommonName()) && blank(info.getCapital())
                    && info.getPopulation() == 0 && info.getLanguages().isEmpty() && info.getCurrencyCode() == null;
            if (nothingFound) {
                String text = json == null ? "" : json.trim();
                throw new InsightsException("The country service sent data in an unexpected format: "
                        + (text.length() > 120 ? text.substring(0, 120) + "..." : text));
            }
            return info;
        } catch (JSONException e) {
            throw new InsightsException("The country data could not be read", e);
        }
    }

    /** Finds the country object: [ {..} ] (v3.1 by code), {..}, or {"data": {"objects": [ {..} ]}} (v5 style). */
    private static JSONObject unwrapCountry(String text) {
        if (text.startsWith("[")) {
            JSONArray array = new JSONArray(text);
            if (array.length() == 0) {
                throw new InsightsException("No country data was returned");
            }
            return array.getJSONObject(0);
        }
        JSONObject root = new JSONObject(text);
        JSONObject data = root.optJSONObject("data");
        JSONArray objects = data != null ? data.optJSONArray("objects") : root.optJSONArray("objects");
        if (objects != null && objects.length() > 0) {
            return objects.getJSONObject(0);
        }
        return root;
    }

    private static boolean blank(String text) {
        return text == null || text.isEmpty();
    }

    /** Reads a value that may be an array (first item) or a plain string. */
    private static String firstText(JSONObject o, String key) {
        JSONArray array = o.optJSONArray(key);
        if (array != null) {
            return array.length() == 0 ? "" : array.optString(0, "");
        }
        return o.optString(key, "");
    }

    /** languages is an OBJECT {"fra": "French"} in v3.1 but an ARRAY of objects/strings in newer versions. */
    private static List<String> readLanguages(JSONObject c) {
        List<String> names = new ArrayList<>();
        JSONObject asObject = c.optJSONObject("languages");
        if (asObject != null) {
            for (String code : asObject.keySet()) {
                names.add(asObject.optString(code, code));
            }
            return names;
        }
        JSONArray asArray = c.optJSONArray("languages");
        for (int i = 0; asArray != null && i < asArray.length(); i++) {
            JSONObject item = asArray.optJSONObject(i);
            String text = item == null ? asArray.optString(i, "")
                    : item.optString("name", item.optString("english_name", ""));
            if (!text.isEmpty()) {
                names.add(text);
            }
        }
        return names;
    }

    /** currencies is an object of objects {"EUR": {"name": "Euro"}} in v3.1, or an array of objects with a "code". */
    private static void readCurrency(JSONObject c, CountryInfo info) {
        JSONObject asObject = c.optJSONObject("currencies");
        if (asObject != null && !asObject.keySet().isEmpty()) {
            String code = asObject.keySet().iterator().next();
            JSONObject currency = asObject.optJSONObject(code);
            info.setCurrencyCode(code);
            info.setCurrencyName(currency == null ? "" : currency.optString("name", ""));
            info.setCurrencySymbol(currency == null ? "" : currency.optString("symbol", ""));
            return;
        }
        JSONArray asArray = c.optJSONArray("currencies");
        JSONObject first = asArray == null ? null : asArray.optJSONObject(0);
        if (first != null && !first.optString("code", "").isEmpty()) {
            info.setCurrencyCode(first.optString("code", ""));
            info.setCurrencyName(first.optString("name", ""));
            info.setCurrencySymbol(first.optString("symbol", ""));
        }
    }

    /**
     * Parses the Frankfurter exchange rate response.
     *
     * @param json response of /latest?base=XXX&symbols=YYY
     * @param target the currency code that must be present in rates
     * @return the exchange rate
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static ExchangeRate parseExchangeRate(String json, String target) {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject rates = root.optJSONObject("rates");
            if (rates == null || !rates.has(target)) {
                throw new InsightsException("No exchange rate is available for " + target);
            }
            ExchangeRate rate = new ExchangeRate();
            rate.setBase(root.optString("base", ""));
            rate.setTarget(target);
            rate.setRate(rates.optDouble(target, 0));
            rate.setDate(root.optString("date", ""));
            return rate;
        } catch (JSONException e) {
            throw new InsightsException("The exchange rate data could not be read", e);
        }
    }

    /**
     * Translates a WMO weather code (used by Open-Meteo) into words.
     *
     * @param code the WMO code
     * @return a short description
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public static String describeWeatherCode(int code) {
        switch (code) {
            case 0: return "Clear sky";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: case 48: return "Fog";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: return "Light rain";
            case 63: return "Rain";
            case 65: return "Heavy rain";
            case 66: case 67: return "Freezing rain";
            case 71: case 73: case 75: return "Snow";
            case 77: return "Snow grains";
            case 80: case 81: case 82: return "Rain showers";
            case 85: case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96: case 99: return "Thunderstorm with hail";
            default: return "Unknown";
        }
    }
}

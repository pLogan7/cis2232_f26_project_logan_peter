package ca.hccis.travelBudgetPlanner.insights.parser;

import ca.hccis.travelBudgetPlanner.insights.InsightsException;
import ca.hccis.travelBudgetPlanner.insights.model.CountryInfo;
import ca.hccis.travelBudgetPlanner.insights.model.ExchangeRate;
import ca.hccis.travelBudgetPlanner.insights.model.GeoLocation;
import ca.hccis.travelBudgetPlanner.insights.model.WeatherReport;
import org.junit.jupiter.api.Test;

import static ca.hccis.travelBudgetPlanner.insights.SampleJson.COUNTRY_JSON;
import static ca.hccis.travelBudgetPlanner.insights.SampleJson.GEO_JSON;
import static ca.hccis.travelBudgetPlanner.insights.SampleJson.RATE_JSON;
import static ca.hccis.travelBudgetPlanner.insights.SampleJson.WEATHER_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that the multi level JSON of each API is turned into the right Java values.
 * The JSON texts below have the same shape as the real responses.
 *
 * @author Peter Logan
 * @since 2026-11-26
 */
class InsightsParserTest {

    @Test
    void geocodingJsonBecomesALocation() {
        GeoLocation g = InsightsParser.parseGeoLocation(GEO_JSON);
        assertEquals("Paris", g.getName());
        assertEquals("FR", g.getCountryCode());
        assertEquals(48.85341, g.getLatitude(), 0.00001);
        assertEquals(2138551L, g.getPopulation());
    }

    @Test
    void geocodingWithNoResultsIsAFriendlyError() {
        InsightsException e = assertThrows(InsightsException.class,
                () -> InsightsParser.parseGeoLocation("{\"generationtime_ms\":0.3}"));
        assertTrue(e.getMessage().contains("No place"));
    }

    @Test
    void weatherJsonReadsCurrentValuesAndTheParallelDailyArrays() {
        WeatherReport w = InsightsParser.parseWeather(WEATHER_JSON);
        assertEquals(6.1, w.getCurrentTemperature(), 0.001);
        assertEquals("Overcast", w.getCurrentDescription());
        assertEquals(2, w.getDays().size());
        assertEquals("2026-12-06", w.getDays().get(1).getDate());
        assertEquals("Light rain", w.getDays().get(1).getDescription());
        assertEquals(7.9, w.getDays().get(1).getMaxTemp(), 0.001);
        assertEquals(2.4, w.getDays().get(1).getPrecipitation(), 0.001);
        assertEquals("mm", w.getPrecipitationUnit());
    }

    @Test
    void countryJsonReadsNestedObjectsAndArrays() {
        CountryInfo c = InsightsParser.parseCountry(COUNTRY_JSON);
        assertEquals("France", c.getCommonName());
        assertEquals("Paris", c.getCapital());
        assertEquals("French", c.getLanguages().get(0));
        assertEquals("EUR", c.getCurrencyCode());
        assertEquals("Euro", c.getCurrencyName());
        assertEquals("https://flagcdn.com/w320/fr.png", c.getFlagUrl());
    }

    @Test
    void countryJsonThatIsASingleObjectIsAlsoAccepted() {
        String single = COUNTRY_JSON.substring(1, COUNTRY_JSON.length() - 1);
        assertEquals("France", InsightsParser.parseCountry(single).getCommonName());
    }

    @Test
    void countryJsonInTheNewerWrappedStyleIsAlsoUnderstood() {
        String v5 = "{\"data\":{\"objects\":[{\"names\":{\"common\":\"Italy\"},\"capital\":\"Rome\","
                + "\"population\":58850717,\"languages\":[{\"name\":\"Italian\"}],"
                + "\"currencies\":[{\"code\":\"EUR\",\"name\":\"Euro\"}],"
                + "\"flag\":{\"url_png\":\"https://example.org/it.png\"}}]}}";
        CountryInfo c = InsightsParser.parseCountry(v5);
        assertEquals("Italy", c.getCommonName());
        assertEquals("Rome", c.getCapital());
        assertEquals("Italian", c.getLanguages().get(0));
        assertEquals("EUR", c.getCurrencyCode());
        assertEquals("https://example.org/it.png", c.getFlagUrl());
    }

    @Test
    void countryJsonWithNothingRecognisableIsReportedNotShownBlank() {
        InsightsException e = assertThrows(InsightsException.class,
                () -> InsightsParser.parseCountry("{\"message\":\"something else\"}"));
        assertTrue(e.getMessage().contains("unexpected format"));
    }

    @Test
    void countryJsonInTheSimpleFlatStyleIsAlsoUnderstood() {
        String flat = "{\"name\":\"Italy\",\"capital\":\"Rome\",\"region\":\"Europe\",\"population\":59000000,"
                + "\"languages\":[{\"name\":\"Italian\"}],"
                + "\"currencies\":[{\"code\":\"EUR\",\"name\":\"Euro\",\"symbol\":\"EUR\"}],"
                + "\"flags\":{\"png\":\"https://example.org/it.png\"}}";
        CountryInfo c = InsightsParser.parseCountry(flat);
        assertEquals("Italy", c.getCommonName());
        assertEquals("Rome", c.getCapital());
        assertEquals("EUR", c.getCurrencyCode());
    }

    @Test
    void exchangeRateIsReadFromTheRatesObject() {
        ExchangeRate r = InsightsParser.parseExchangeRate(RATE_JSON, "EUR");
        assertEquals(0.64, r.getRate(), 0.0001);
        assertEquals("CAD", r.getBase());
    }

    @Test
    void exchangeRateForAMissingCurrencyIsAFriendlyError() {
        assertThrows(InsightsException.class, () -> InsightsParser.parseExchangeRate(RATE_JSON, "XYZ"));
    }

    @Test
    void weatherCodesAreTranslated() {
        assertEquals("Clear sky", InsightsParser.describeWeatherCode(0));
        assertEquals("Thunderstorm", InsightsParser.describeWeatherCode(95));
        assertEquals("Unknown", InsightsParser.describeWeatherCode(1234));
    }
}

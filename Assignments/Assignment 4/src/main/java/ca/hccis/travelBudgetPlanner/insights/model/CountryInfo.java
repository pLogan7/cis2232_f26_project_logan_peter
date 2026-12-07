package ca.hccis.travelBudgetPlanner.insights.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Facts about a country from the ApiCountries API.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class CountryInfo {

    private String commonName;
    private String officialName;
    private String capital;
    private String region;
    private String subregion;
    private long population;
    private List<String> languages = new ArrayList<>();
    private String currencyCode;
    private String currencyName;
    private String currencySymbol;
    private List<String> timezones = new ArrayList<>();
    private String flagUrl;

    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }

    public String getOfficialName() { return officialName; }
    public void setOfficialName(String officialName) { this.officialName = officialName; }

    public String getCapital() { return capital; }
    public void setCapital(String capital) { this.capital = capital; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getSubregion() { return subregion; }
    public void setSubregion(String subregion) { this.subregion = subregion; }

    public long getPopulation() { return population; }
    public void setPopulation(long population) { this.population = population; }

    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }

    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public String getCurrencyName() { return currencyName; }
    public void setCurrencyName(String currencyName) { this.currencyName = currencyName; }

    public String getCurrencySymbol() { return currencySymbol; }
    public void setCurrencySymbol(String currencySymbol) { this.currencySymbol = currencySymbol; }

    public List<String> getTimezones() { return timezones; }
    public void setTimezones(List<String> timezones) { this.timezones = timezones; }

    public String getFlagUrl() { return flagUrl; }
    public void setFlagUrl(String flagUrl) { this.flagUrl = flagUrl; }
}

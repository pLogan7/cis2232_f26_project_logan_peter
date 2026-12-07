package ca.hccis.travelBudgetPlanner.client.model;

import ca.hccis.travelBudgetPlanner.client.util.CisUtility;

/**
 * Client side copy of a Trip (what the REST service sends and receives as JSON).
 * totalCost is left null when adding or updating: the SERVER calculates it.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class Trip {

    private Integer id;
    private Integer travelId;
    private String destinationName;
    private Integer numberOfTravelers;
    private Integer numberOfDays;
    private Double flightCost;
    private Double hotelCostPerNight;
    private Double foodCostPerDay;
    private Double transportationCost;
    private Double activitiesCost;
    private Double travelInsurance;
    private Double otherExpenses;
    private Double totalCost;

    /**
     * Asks the user for every value the server needs. Each prompt re-asks until the value is in range.
     *
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public void getInformation() {
        travelId = CisUtility.getInputInt("Travel id (10000-99999)", 10000, 99999);
        destinationName = CisUtility.getInputString("Destination name (max 30 characters)", 1, 30);
        numberOfTravelers = CisUtility.getInputInt("Number of travelers (1-100)", 1, 100);
        numberOfDays = CisUtility.getInputInt("Number of days (1-365)", 1, 365);
        flightCost = CisUtility.getInputDouble("Flight cost per traveler", 0, 999999.99);
        hotelCostPerNight = CisUtility.getInputDouble("Hotel cost per night", 0, 999999.99);
        foodCostPerDay = CisUtility.getInputDouble("Food cost per traveler, per day", 0, 999999.99);
        activitiesCost = CisUtility.getInputDouble("Activities cost per traveler", 0, 999999.99);
        travelInsurance = CisUtility.getInputDouble("Travel insurance per traveler (0 for none)", 0, 999999.99);
        transportationCost = CisUtility.getInputDouble("Transportation cost (whole group)", 0, 999999.99);
        otherExpenses = CisUtility.getInputDouble("Other expenses (whole group)", 0, 999999.99);
        totalCost = null;
    }

    /** One line summary used in the "view" list. */
    public String toSummary() {
        return String.format("%-5s %-7s %-26s %-3s travelers %-3s days  total %s", id, travelId, destinationName,
                numberOfTravelers, numberOfDays, totalCost == null ? "-" : CisUtility.toCurrency(totalCost));
    }

    @Override
    public String toString() {
        return "Trip{id=" + id + ", travelId=" + travelId + ", destinationName='" + destinationName
                + "', travelers=" + numberOfTravelers + ", days=" + numberOfDays + ", flight=" + flightCost
                + ", hotel/night=" + hotelCostPerNight + ", food/day=" + foodCostPerDay
                + ", activities=" + activitiesCost + ", insurance=" + travelInsurance
                + ", transportation=" + transportationCost + ", other=" + otherExpenses
                + ", totalCost=" + totalCost + "}";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getTravelId() { return travelId; }
    public String getDestinationName() { return destinationName; }
    public Double getTotalCost() { return totalCost; }
}

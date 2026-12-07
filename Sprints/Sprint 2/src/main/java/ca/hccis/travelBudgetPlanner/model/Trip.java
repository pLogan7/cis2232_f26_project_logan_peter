package ca.hccis.travelBudgetPlanner.model;

/**
 * Plain Java model for a Trip (used by the JDBC DAO in Sprint 2 - no JPA annotations).
 * <p>
 * Business meaning of the cost fields (see README "Calculation"):
 * flight, hotel (per night), food (per day), activities and insurance are PER TRAVELER;
 * transportation and other expenses are totals for the whole group.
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

    public Trip() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
    public Integer getTravelId() {
        return travelId;
    }

    public void setTravelId(Integer travelId) {
        this.travelId = travelId;
    }
    public String getDestinationName() {
        return destinationName;
    }

    public void setDestinationName(String destinationName) {
        this.destinationName = destinationName;
    }
    public Integer getNumberOfTravelers() {
        return numberOfTravelers;
    }

    public void setNumberOfTravelers(Integer numberOfTravelers) {
        this.numberOfTravelers = numberOfTravelers;
    }
    public Integer getNumberOfDays() {
        return numberOfDays;
    }

    public void setNumberOfDays(Integer numberOfDays) {
        this.numberOfDays = numberOfDays;
    }
    public Double getFlightCost() {
        return flightCost;
    }

    public void setFlightCost(Double flightCost) {
        this.flightCost = flightCost;
    }
    public Double getHotelCostPerNight() {
        return hotelCostPerNight;
    }

    public void setHotelCostPerNight(Double hotelCostPerNight) {
        this.hotelCostPerNight = hotelCostPerNight;
    }
    public Double getFoodCostPerDay() {
        return foodCostPerDay;
    }

    public void setFoodCostPerDay(Double foodCostPerDay) {
        this.foodCostPerDay = foodCostPerDay;
    }
    public Double getTransportationCost() {
        return transportationCost;
    }

    public void setTransportationCost(Double transportationCost) {
        this.transportationCost = transportationCost;
    }
    public Double getActivitiesCost() {
        return activitiesCost;
    }

    public void setActivitiesCost(Double activitiesCost) {
        this.activitiesCost = activitiesCost;
    }
    public Double getTravelInsurance() {
        return travelInsurance;
    }

    public void setTravelInsurance(Double travelInsurance) {
        this.travelInsurance = travelInsurance;
    }
    public Double getOtherExpenses() {
        return otherExpenses;
    }

    public void setOtherExpenses(Double otherExpenses) {
        this.otherExpenses = otherExpenses;
    }
    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return "Trip{id=" + id + ", travelId=" + travelId + ", destinationName='" + destinationName
                + "', numberOfTravelers=" + numberOfTravelers + ", numberOfDays=" + numberOfDays
                + ", totalCost=" + totalCost + "}";
    }
}

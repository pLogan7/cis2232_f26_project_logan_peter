package ca.hccis.travelBudgetPlanner.graphql;

import ca.hccis.travelBudgetPlanner.entity.Trip;

/**
 * Input object for the GraphQL createTrip / updateTrip mutations (matches TripInput in trip.graphqls).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class TripInput {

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

    public Integer getTravelId() { return travelId; }
    public void setTravelId(Integer travelId) { this.travelId = travelId; }

    public String getDestinationName() { return destinationName; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }

    public Integer getNumberOfTravelers() { return numberOfTravelers; }
    public void setNumberOfTravelers(Integer numberOfTravelers) { this.numberOfTravelers = numberOfTravelers; }

    public Integer getNumberOfDays() { return numberOfDays; }
    public void setNumberOfDays(Integer numberOfDays) { this.numberOfDays = numberOfDays; }

    public Double getFlightCost() { return flightCost; }
    public void setFlightCost(Double flightCost) { this.flightCost = flightCost; }

    public Double getHotelCostPerNight() { return hotelCostPerNight; }
    public void setHotelCostPerNight(Double hotelCostPerNight) { this.hotelCostPerNight = hotelCostPerNight; }

    public Double getFoodCostPerDay() { return foodCostPerDay; }
    public void setFoodCostPerDay(Double foodCostPerDay) { this.foodCostPerDay = foodCostPerDay; }

    public Double getTransportationCost() { return transportationCost; }
    public void setTransportationCost(Double transportationCost) { this.transportationCost = transportationCost; }

    public Double getActivitiesCost() { return activitiesCost; }
    public void setActivitiesCost(Double activitiesCost) { this.activitiesCost = activitiesCost; }

    public Double getTravelInsurance() { return travelInsurance; }
    public void setTravelInsurance(Double travelInsurance) { this.travelInsurance = travelInsurance; }

    public Double getOtherExpenses() { return otherExpenses; }
    public void setOtherExpenses(Double otherExpenses) { this.otherExpenses = otherExpenses; }

    /** Copies the input into a new Trip entity (the id and totalCost are set by the controller). */
    public Trip toEntity() {
        Trip t = new Trip();
        t.setTravelId(travelId);
        t.setDestinationName(destinationName);
        t.setNumberOfTravelers(numberOfTravelers);
        t.setNumberOfDays(numberOfDays);
        t.setFlightCost(flightCost);
        t.setHotelCostPerNight(hotelCostPerNight);
        t.setFoodCostPerDay(foodCostPerDay);
        t.setTransportationCost(transportationCost);
        t.setActivitiesCost(activitiesCost);
        t.setTravelInsurance(travelInsurance);
        t.setOtherExpenses(otherExpenses);
        return t;
    }
}

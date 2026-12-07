package ca.hccis.travelBudgetPlanner.entity;

import ca.hccis.travelBudgetPlanner.util.CisUtility;

/**
 * Represents a single trip entry for the Travel Budget Planner application.
 * Stores destination details, traveler count, duration, and various expense fields
 * used to calculate the total estimated trip cost.
 *
 * @author Peter Logan
 * @since 2026-10-04
 */
public class Trip {

    private static final double MAX_COST = 999999.99;

    private int id;
    private String destination;
    private int numberOfTravelers;
    private int numberOfDays;
    private double flightCost;
    private double hotelCostPerNight;
    private double foodCostPerDay;
    private double transportationCost;
    private double activitiesCost;
    private double travelInsurance;
    private double otherExpenses;
    private double totalCost;

    public Trip() {
    }

    public Trip(int id, String destination, int numberOfTravelers, int numberOfDays,
                double flightCost, double hotelCostPerNight, double foodCostPerDay,
                double transportationCost, double activitiesCost,
                double travelInsurance, double otherExpenses, double totalCost) {
        this.id = id;
        this.destination = destination;
        this.numberOfTravelers = numberOfTravelers;
        this.numberOfDays = numberOfDays;
        this.flightCost = flightCost;
        this.hotelCostPerNight = hotelCostPerNight;
        this.foodCostPerDay = foodCostPerDay;
        this.transportationCost = transportationCost;
        this.activitiesCost = activitiesCost;
        this.travelInsurance = travelInsurance;
        this.otherExpenses = otherExpenses;
        this.totalCost = totalCost;
    }

    /**
     * Prompts the user to enter trip details via the console. Every value is validated
     * (the user is asked again for anything out of range).
     */
    public void getInformation() {
        this.destination = CisUtility.getInputString("Destination", 1, 50);
        this.numberOfTravelers = CisUtility.getInputInt("Number of Travelers (1-100)", 1, 100);
        this.numberOfDays = CisUtility.getInputInt("Number of Days (1-365)", 1, 365);
        this.flightCost = CisUtility.getInputDouble("Flight Cost (per traveler)", 0, MAX_COST);
        this.hotelCostPerNight = CisUtility.getInputDouble("Hotel Cost Per Night (per person)", 0, MAX_COST);
        this.foodCostPerDay = CisUtility.getInputDouble("Food Cost Per Day (per person)", 0, MAX_COST);
        this.transportationCost = CisUtility.getInputDouble("Other Transportation Cost (total for the group)", 0, MAX_COST);
        this.activitiesCost = CisUtility.getInputDouble("Activities Cost (per traveler)", 0, MAX_COST);
        this.travelInsurance = CisUtility.getInputDouble("Travel Insurance Cost (per traveler)", 0, MAX_COST);
        this.otherExpenses = CisUtility.getInputDouble("Other Expenses (total for the group)", 0, MAX_COST);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public int getNumberOfTravelers() { return numberOfTravelers; }
    public void setNumberOfTravelers(int numberOfTravelers) { this.numberOfTravelers = numberOfTravelers; }
    public int getNumberOfDays() { return numberOfDays; }
    public void setNumberOfDays(int numberOfDays) { this.numberOfDays = numberOfDays; }
    public double getFlightCost() { return flightCost; }
    public void setFlightCost(double flightCost) { this.flightCost = flightCost; }
    public double getHotelCostPerNight() { return hotelCostPerNight; }
    public void setHotelCostPerNight(double hotelCostPerNight) { this.hotelCostPerNight = hotelCostPerNight; }
    public double getFoodCostPerDay() { return foodCostPerDay; }
    public void setFoodCostPerDay(double foodCostPerDay) { this.foodCostPerDay = foodCostPerDay; }
    public double getTransportationCost() { return transportationCost; }
    public void setTransportationCost(double transportationCost) { this.transportationCost = transportationCost; }
    public double getActivitiesCost() { return activitiesCost; }
    public void setActivitiesCost(double activitiesCost) { this.activitiesCost = activitiesCost; }
    public double getTravelInsurance() { return travelInsurance; }
    public void setTravelInsurance(double travelInsurance) { this.travelInsurance = travelInsurance; }
    public double getOtherExpenses() { return otherExpenses; }
    public void setOtherExpenses(double otherExpenses) { this.otherExpenses = otherExpenses; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    @Override
    public String toString() {
        return String.format(
                "Trip: id=%d, destination='%s', travelers=%d, days=%d, "
                        + "flightCost=%.2f, hotelCostPerNight=%.2f, foodCostPerDay=%.2f, "
                        + "transportationCost=%.2f, activitiesCost=%.2f, "
                        + "travelInsurance=%.2f, otherExpenses=%.2f, totalCost=%.2f",
                id, destination, numberOfTravelers, numberOfDays,
                flightCost, hotelCostPerNight, foodCostPerDay,
                transportationCost, activitiesCost,
                travelInsurance, otherExpenses, totalCost);
    }
}

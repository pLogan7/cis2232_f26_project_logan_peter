package ca.hccis.files.entity;

import ca.hccis.files.util.CisUtility;

/**
 * Class that represents one Trip for the Travel Budget Planner.
 * <p>
 * The fields are the ones specified by the business client (see the project README).
 * The total cost follows the README calculation:
 * <pre>
 * perPersonCost = flightCost + (numberOfDays x hotelCostPerNight) + (numberOfDays x foodCostPerDay)
 *               + activitiesCost + travelInsurance
 * totalCost     = (perPersonCost x numberOfTravelers) + transportationCost + otherExpenses
 * </pre>
 *
 * @author Peter Logan
 * @since 2026-09-21
 */
public class Trip {

    /** Smallest accepted travel id. */
    public static final int MIN_TRAVEL_ID = 10000;
    /** Largest accepted travel id. */
    public static final int MAX_TRAVEL_ID = 99999;
    private static final double MAX_COST = 999999.99;

    // Data fields (names match the README / BA required fields)
    private int id;
    private int travelId;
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

    /** Default constructor (used when a Trip is read back from the JSON file). */
    public Trip() {
    }

    /**
     * Constructor used to build a complete trip (for example the sample data).
     * The total cost is calculated from the other values.
     */
    public Trip(int id, int travelId, String destination, int numberOfTravelers, int numberOfDays,
                double flightCost, double hotelCostPerNight, double foodCostPerDay,
                double transportationCost, double activitiesCost, double travelInsurance,
                double otherExpenses) {
        this.id = id;
        this.travelId = travelId;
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
        calculateTotalCost();
    }

    /**
     * Ask the user for the trip details (everything except the travel id, which the
     * controller asks for first so a duplicate can be detected early) and calculate the total cost.
     */
    public void getInformation() {
        destination = CisUtility.getInputString("Enter destination", 1, 50);
        numberOfTravelers = CisUtility.getInputInt("Enter number of travelers (1-100)", 1, 100);
        numberOfDays = CisUtility.getInputInt("Enter number of days traveling (1-365)", 1, 365);
        flightCost = CisUtility.getInputDouble("Enter flight cost (per traveler)", 0, MAX_COST);
        hotelCostPerNight = CisUtility.getInputDouble("Enter hotel cost (per person, per night)", 0, MAX_COST);
        foodCostPerDay = CisUtility.getInputDouble("Enter food cost (per person, per day)", 0, MAX_COST);
        transportationCost = CisUtility.getInputDouble("Enter other transportation cost (total for the group)", 0, MAX_COST);
        activitiesCost = CisUtility.getInputDouble("Enter activities cost (per traveler)", 0, MAX_COST);
        travelInsurance = CisUtility.getInputDouble("Enter travel insurance cost (per traveler)", 0, MAX_COST);
        otherExpenses = CisUtility.getInputDouble("Enter other expenses (total for the group)", 0, MAX_COST);
        calculateTotalCost();
    }

    /**
     * Edit an existing trip. The travel id (the key of the trip) cannot be changed, everything
     * else is asked for again and the total cost is recalculated.
     */
    public void edit() {
        getInformation();
    }

    /**
     * Calculate (and store) the total cost using the formula from the project README.
     *
     * @return the total cost, rounded to cents
     */
    public final double calculateTotalCost() {
        double perPersonCost = flightCost
                + (numberOfDays * hotelCostPerNight)
                + (numberOfDays * foodCostPerDay)
                + activitiesCost
                + travelInsurance;
        double total = (perPersonCost * numberOfTravelers) + transportationCost + otherExpenses;
        totalCost = Math.round(total * 100.0) / 100.0;
        return totalCost;
    }

    /** @return the total cost divided by the number of travelers (0 if there are no travelers) */
    public double getCostPerPerson() {
        if (numberOfTravelers <= 0) {
            return 0;
        }
        return Math.round(totalCost / numberOfTravelers * 100.0) / 100.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTravelId() { return travelId; }
    public void setTravelId(int travelId) { this.travelId = travelId; }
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
                "Trip: id=%d, travelId=%d, destination='%s', travelers=%d, days=%d, "
                        + "flight=%.2f, hotel/night=%.2f, food/day=%.2f, transportation=%.2f, "
                        + "activities=%.2f, insurance=%.2f, other=%.2f, total=%.2f (%.2f per person)",
                id, travelId, destination, numberOfTravelers, numberOfDays,
                flightCost, hotelCostPerNight, foodCostPerDay, transportationCost,
                activitiesCost, travelInsurance, otherExpenses, totalCost, getCostPerPerson());
    }
}

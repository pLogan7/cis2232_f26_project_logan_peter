package ca.hccis.travelBudgetPlanner.bo;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Service / business-logic tests: the cost calculation (the BA formula) with no database and no web server.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class TripBOTest {

    private Trip parisTrip() {
        Trip trip = new Trip();
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(7);
        trip.setFlightCost(950.00);
        trip.setHotelCostPerNight(180.00);
        trip.setFoodCostPerDay(60.00);
        trip.setActivitiesCost(400.00);
        trip.setTravelInsurance(120.00);
        trip.setTransportationCost(150.00);
        trip.setOtherExpenses(100.00);
        return trip;
    }

    @Test
    void perPersonCostFollowsTheBaFormula() {
        // 950 + 7*180 + 7*60 + 400 + 120 = 3150.00
        assertEquals(3150.00, TripBO.calculatePerPersonCost(parisTrip()), 0.001);
    }

    @Test
    void totalCostMultipliesPerPersonByTravelersThenAddsGroupCosts() {
        // 3150 * 2 + 150 + 100 = 6550.00
        assertEquals(6550.00, TripBO.calculateTripCost(parisTrip()), 0.001);
    }

    @Test
    void costPerTravelerIsTheTotalDividedByTheTravelers() {
        assertEquals(3275.00, TripBO.calculateCostPerTraveler(parisTrip()), 0.001);
    }

    @Test
    void insuranceIsChargedPerTravelerNotAsAFlatFee() {
        Trip withInsurance = parisTrip();
        Trip withoutInsurance = parisTrip();
        withoutInsurance.setTravelInsurance(0.0);
        // 120 per traveler x 2 travelers = 240 difference
        assertEquals(240.00, TripBO.calculateTripCost(withInsurance) - TripBO.calculateTripCost(withoutInsurance), 0.001);
    }

    // ---- boundary conditions

    @Test
    void costPerTravelerIsZeroWhenThereAreNoTravelers() {
        Trip trip = parisTrip();
        trip.setNumberOfTravelers(0);
        assertEquals(0.0, TripBO.calculateCostPerTraveler(trip), 0.001);
    }

    @Test
    void costPerTravelerIsZeroForANullTrip() {
        assertEquals(0.0, TripBO.calculateCostPerTraveler(null), 0.001);
    }

    @Test
    void anEmptyTripCostsNothing() {
        assertEquals(0.0, TripBO.calculateTripCost(new Trip()), 0.001);
    }

    @Test
    void smallestPossibleTripOneTravelerOneDay() {
        Trip trip = new Trip();
        trip.setNumberOfTravelers(1);
        trip.setNumberOfDays(1);
        trip.setFlightCost(100.0);
        trip.setHotelCostPerNight(50.0);
        trip.setFoodCostPerDay(20.0);
        trip.setActivitiesCost(0.0);
        trip.setTravelInsurance(0.0);
        trip.setTransportationCost(0.0);
        trip.setOtherExpenses(0.0);
        assertEquals(170.00, TripBO.calculateTripCost(trip), 0.001);
    }

    @Test
    void roundingUsesHalfUpToTheCent() {
        assertEquals(10.01, TripBO.round(10.005), 0.0001);
        assertEquals(2.00, TripBO.round(2.004), 0.0001);
    }
}

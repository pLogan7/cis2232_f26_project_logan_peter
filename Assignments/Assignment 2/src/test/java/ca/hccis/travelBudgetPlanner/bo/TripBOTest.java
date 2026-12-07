package ca.hccis.travelBudgetPlanner.bo;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the TripBO calculations.
 * Tests 1-3 were created following a Test Driven Development (TDD) approach by Peter Logan.
 * The remaining tests were generated using AI (Claude) based on the project requirements
 * and the entity class.
 * <p>
 * Revision note: every expected value was recalculated by hand from the README formula:
 * <pre>
 * perPersonCost = flight + days*hotel + days*food + activities + insurance
 * totalCost     = perPersonCost*travelers + transportation + other
 * </pre>
 * Several different assert methods are used (assertEquals, assertTrue, assertFalse, assertNotEquals).
 *
 * @author Peter Logan
 * @since 2026-10-04
 */
class TripBOTest {

    // =========================================================================
    // Tests 1-3: Created by Peter Logan following Test Driven Development (TDD)
    // =========================================================================

    /**
     * Test 1 (TDD). Basic trip with insurance.
     * Per person: 500 + 7*180 (1260) + 7*60 (420) + 400 + 120 = 2700
     * Total: 2700*2 (5400) + 150 + 100 = 5650
     */
    @Test
    void testCalculateTripCost_WithInsurance() {
        Trip trip = new Trip();
        trip.setDestination("Paris, France");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(7);
        trip.setFlightCost(500.0);
        trip.setHotelCostPerNight(180.0);
        trip.setFoodCostPerDay(60.0);
        trip.setTransportationCost(150.0);
        trip.setActivitiesCost(400.0);
        trip.setTravelInsurance(120.0);
        trip.setOtherExpenses(100.0);

        assertEquals(5650.00, TripBO.calculateTripCost(trip), 0.01,
                "Total trip cost with insurance should match the README formula");
    }

    /**
     * Test 2 (TDD). Trip with no insurance (0).
     * Per person: 275 + 4*120 (480) + 4*45 (180) + 75 + 0 = 1010
     * Total: 1010*4 (4040) + 80 + 50 = 4170
     */
    @Test
    void testCalculateTripCost_WithoutInsurance() {
        Trip trip = new Trip();
        trip.setDestination("Toronto, Canada");
        trip.setNumberOfTravelers(4);
        trip.setNumberOfDays(4);
        trip.setFlightCost(275.0);
        trip.setHotelCostPerNight(120.0);
        trip.setFoodCostPerDay(45.0);
        trip.setTransportationCost(80.0);
        trip.setActivitiesCost(75.0);
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(50.0);

        assertEquals(4170.00, TripBO.calculateTripCost(trip), 0.01,
                "Total trip cost without insurance should not include an insurance amount");
    }

    /**
     * Test 3 (TDD). A null trip returns 0 and does not throw.
     */
    @Test
    void testCalculateTripCost_NullTrip() {

        double actual = TripBO.calculateTripCost(null);
        assertEquals(0, actual, 0.01, "Null trip should return 0 cost");
        assertTrue(actual >= 0, "Cost returned for null trip should be non-negative");
    }

    // =========================================================================
    // The following tests were generated using AI (Claude).
    // =========================================================================

    /**
     * AI-Generated: single traveler, single day. 100 + 80 + 30 + 50 + 0 = 260, + 20 transport = 280
     */
    @Test
    void testCalculateTripCost_SingleTravelerSingleDay() {
        Trip trip = new Trip();
        trip.setDestination("Montreal, Canada");
        trip.setNumberOfTravelers(1);
        trip.setNumberOfDays(1);
        trip.setFlightCost(100.0);
        trip.setHotelCostPerNight(80.0);
        trip.setFoodCostPerDay(30.0);
        trip.setTransportationCost(20.0);
        trip.setActivitiesCost(50.0);
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(0.0);

        assertEquals(280.00, TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: large group.
     * Per person: 1200 + 14*200 (2800) + 14*75 (1050) + 200 + 150 = 5400
     * Total: 5400*10 (54000) + 500 + 300 = 54800
     */
    @Test
    void testCalculateTripCost_LargeGroup() {
        Trip trip = new Trip();
        trip.setDestination("Tokyo, Japan");
        trip.setNumberOfTravelers(10);
        trip.setNumberOfDays(14);
        trip.setFlightCost(1200.0);
        trip.setHotelCostPerNight(200.0);
        trip.setFoodCostPerDay(75.0);
        trip.setTransportationCost(500.0);
        trip.setActivitiesCost(200.0);
        trip.setTravelInsurance(150.0);
        trip.setOtherExpenses(300.0);

        double actual = TripBO.calculateTripCost(trip);
        assertEquals(54800.00, actual, 0.01);
        assertTrue(actual > 50000, "Large group trip cost should exceed 50000");
    }

    /**
     * AI-Generated: all expenses zero gives zero.
     */
    @Test
    void testCalculateTripCost_ZeroExpenses() {
        Trip trip = new Trip();
        trip.setDestination("Local City");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(3);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(0.00, TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: hotel scales with days and travelers. 100 * 5 * 3 = 1500
     */
    @Test
    void testCalculateTripCost_HotelCostScaling() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(3);
        trip.setNumberOfDays(5);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(100.0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(1500.00, TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: food scales with days and travelers. 50 * 5 * 4 = 1000
     */
    @Test
    void testCalculateTripCost_FoodCostScaling() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(5);
        trip.setNumberOfDays(4);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(50.0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(1000.00, TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: flight scales with travelers only. 300 * 6 = 1800
     */
    @Test
    void testCalculateTripCost_FlightCostScaling() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(6);
        trip.setNumberOfDays(10);
        trip.setFlightCost(300.0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(1800.00, TripBO.calculateTripCost(trip), 0.01,
                "Flight cost should scale with travelers only, not days");
    }

    /**
     * AI-Generated: activities are per traveler. 500 * 3 = 1500
     */
    @Test
    void testCalculateTripCost_ActivitiesPerTraveler() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(3);
        trip.setNumberOfDays(7);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(500.0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(1500.00, TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: insurance is a per-traveler amount. 149.99 * 8 = 1199.92
     */
    @Test
    void testCalculateTripCost_InsurancePerTraveler() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(8);
        trip.setNumberOfDays(10);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(149.99);
        trip.setOtherExpenses(0);

        assertEquals(1199.92, TripBO.calculateTripCost(trip), 0.001);
    }

    /**
     * AI-Generated: transportation (200) and other (75.50) are NOT multiplied by travelers.
     */
    @Test
    void testCalculateTripCost_TransportationAndOtherAreGroupTotals() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(4);
        trip.setNumberOfDays(5);
        trip.setFlightCost(0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(200.0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(75.5);

        assertEquals(275.50, TripBO.calculateTripCost(trip), 0.001);
    }

    /**
     * AI-Generated: floating point noise is removed. 0.10 * 3 travelers = 0.30
     */
    @Test
    void testCalculateTripCost_RoundsToCents() {
        Trip trip = new Trip();
        trip.setDestination("Test Destination");
        trip.setNumberOfTravelers(3);
        trip.setNumberOfDays(1);
        trip.setFlightCost(0.1);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        assertEquals(0.30, TripBO.calculateTripCost(trip), 0.0);
    }

    /**
     * AI-Generated: per-person cost for the Paris trip (see test 1) is 2700.
     */
    @Test
    void testCalculatePerPersonCost() {
        Trip trip = new Trip();
        trip.setDestination("Paris, France");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(7);
        trip.setFlightCost(500.0);
        trip.setHotelCostPerNight(180.0);
        trip.setFoodCostPerDay(60.0);
        trip.setTransportationCost(150.0);
        trip.setActivitiesCost(400.0);
        trip.setTravelInsurance(120.0);
        trip.setOtherExpenses(100.0);

        assertEquals(2700.00, TripBO.calculatePerPersonCost(trip), 0.01);
        assertNotEquals(TripBO.calculatePerPersonCost(trip), TripBO.calculateTripCost(trip), 0.01);
    }

    /**
     * AI-Generated: total 5650 shared by 2 travelers = 2825
     */
    @Test
    void testCalculateCostPerTraveler() {
        Trip trip = new Trip();
        trip.setDestination("Paris, France");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(7);
        trip.setFlightCost(500.0);
        trip.setHotelCostPerNight(180.0);
        trip.setFoodCostPerDay(60.0);
        trip.setTransportationCost(150.0);
        trip.setActivitiesCost(400.0);
        trip.setTravelInsurance(120.0);
        trip.setOtherExpenses(100.0);

        assertEquals(2825.00, TripBO.calculateCostPerTraveler(trip), 0.01);
    }

    /**
     * AI-Generated: zero travelers returns 0 (no NaN / Infinity).
     */
    @Test
    void testCalculateCostPerTraveler_ZeroTravelers() {
        Trip trip = new Trip();
        trip.setDestination("Nowhere");
        trip.setNumberOfTravelers(0);
        trip.setNumberOfDays(3);
        trip.setFlightCost(100.0);
        trip.setHotelCostPerNight(0);
        trip.setFoodCostPerDay(0);
        trip.setTransportationCost(0);
        trip.setActivitiesCost(0);
        trip.setTravelInsurance(0);
        trip.setOtherExpenses(0);

        double actual = TripBO.calculateCostPerTraveler(trip);
        assertEquals(0.0, actual, 0.0);
        assertFalse(Double.isNaN(actual) || Double.isInfinite(actual));
    }
}

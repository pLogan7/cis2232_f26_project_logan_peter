package ca.hccis.travelBudgetPlanner.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validation tests: invalid input must be rejected (these same rules produce the 400 answers of the REST service
 * and the red messages on the web form).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class TripValidationTest {

    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private Trip validTrip() {
        Trip trip = new Trip();
        trip.setTravelId(20001);
        trip.setDestinationName("Halifax, Canada");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(3);
        trip.setFlightCost(300.0);
        trip.setHotelCostPerNight(100.0);
        trip.setFoodCostPerDay(50.0);
        trip.setTransportationCost(40.0);
        trip.setActivitiesCost(60.0);
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(10.0);
        return trip;
    }

    private Set<String> messages(Trip trip) {
        return validator.validate(trip).stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }

    @Test
    void aCompleteTripHasNoViolations() {
        assertTrue(validator.validate(validTrip()).isEmpty());
    }

    @Test
    void aTripWithNothingFilledInBreaksEveryRequiredField() {
        // travelId, destination, travelers, days, flight, hotel, food, transportation, activities, insurance, other
        assertEquals(11, validator.validate(new Trip()).size());
    }

    @Test
    void aBlankDestinationIsRejected() {
        Trip trip = validTrip();
        trip.setDestinationName("   ");
        assertTrue(messages(trip).contains("Destination name is required"));
    }

    @Test
    void aDestinationOver30CharactersIsRejected() {
        Trip trip = validTrip();
        trip.setDestinationName("A".repeat(31));
        assertTrue(messages(trip).contains("Destination name must be at most 30 characters"));
    }

    @Test
    void theTravelIdMustBeBetween10000And99999() {
        Trip low = validTrip();
        low.setTravelId(9999);
        Trip high = validTrip();
        high.setTravelId(100000);
        assertTrue(messages(low).contains("Travel ID must be at least 10000"));
        assertTrue(messages(high).contains("Travel ID must be at most 99999"));
    }

    @Test
    void theTravelersAndDaysBoundariesAreEnforced() {
        Trip atTheLimit = validTrip();
        atTheLimit.setNumberOfTravelers(100);
        atTheLimit.setNumberOfDays(365);
        assertTrue(validator.validate(atTheLimit).isEmpty());

        Trip overTheLimit = validTrip();
        overTheLimit.setNumberOfTravelers(101);
        overTheLimit.setNumberOfDays(366);
        Set<String> messages = messages(overTheLimit);
        assertTrue(messages.contains("Maximum 100 travelers allowed"));
        assertTrue(messages.contains("Maximum 365 days allowed"));

        Trip underTheLimit = validTrip();
        underTheLimit.setNumberOfTravelers(0);
        underTheLimit.setNumberOfDays(0);
        Set<String> low = messages(underTheLimit);
        assertTrue(low.contains("At least 1 traveler is required"));
        assertTrue(low.contains("At least 1 day is required"));
    }

    @Test
    void aNegativeCostIsRejected() {
        Trip trip = validTrip();
        trip.setFlightCost(-1.0);
        assertTrue(messages(trip).contains("Flight cost cannot be negative"));
    }

    @Test
    void zeroIsAllowedForInsuranceAndOtherExpenses() {
        Trip trip = validTrip();
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(0.0);
        assertTrue(validator.validate(trip).isEmpty());
    }
}

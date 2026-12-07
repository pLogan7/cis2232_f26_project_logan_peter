package ca.hccis.travelBudgetPlanner.graphql;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Exception handling tests for the GraphQL controller: bad input and duplicates must be rejected with a clear
 * message (the controller's <code>@GraphQlExceptionHandler</code> turns that message into a GraphQL error).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@ExtendWith(MockitoExtension.class)
class TripGraphQLControllerTest {

    @Mock
    private TripRepository repo;

    private TripGraphQLController controller;

    @BeforeEach
    void setUp() {
        controller = new TripGraphQLController(repo, Validation.buildDefaultValidatorFactory().getValidator());
    }

    private TripInput validInput() {
        TripInput input = new TripInput();
        input.setTravelId(20001);
        input.setDestinationName("Halifax, Canada");
        input.setNumberOfTravelers(2);
        input.setNumberOfDays(3);
        input.setFlightCost(300.0);
        input.setHotelCostPerNight(100.0);
        input.setFoodCostPerDay(50.0);
        input.setTransportationCost(40.0);
        input.setActivitiesCost(60.0);
        input.setTravelInsurance(0.0);
        input.setOtherExpenses(10.0);
        return input;
    }

    @Test
    void createTripSavesTheTripAndCalculatesTheTotal() {
        when(repo.existsByTravelId(20001)).thenReturn(false);
        when(repo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        Trip saved = controller.createTrip(validInput());

        assertEquals(1670.00, saved.getTotalCost(), 0.001);
    }

    @Test
    void createTripWithInvalidDataIsRejectedWithTheValidationMessage() {
        TripInput input = validInput();
        input.setDestinationName("");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.createTrip(input));

        assertTrue(ex.getMessage().contains("Destination name is required"));
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void createTripWithADuplicateTravelIdIsRejected() {
        when(repo.existsByTravelId(20001)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.createTrip(validInput()));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void updateTripForAnUnknownIdIsRejected() {
        when(repo.existsById(404)).thenReturn(false);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.updateTrip(404, validInput()));

        assertTrue(ex.getMessage().contains("No trip with id 404"));
    }

    @Test
    void tripByIdReturnsNullForAnUnknownId() {
        when(repo.findById(404)).thenReturn(Optional.empty());

        assertNull(controller.tripById(404));
    }

    @Test
    void deleteTripReturnsFalseWhenThereIsNothingToDelete() {
        when(repo.existsById(404)).thenReturn(false);

        assertFalse(controller.deleteTrip(404));
        verify(repo, never()).deleteById(any());
    }

    @Test
    void deleteTripReturnsTrueAndRemovesTheTrip() {
        when(repo.existsById(5)).thenReturn(true);

        assertTrue(controller.deleteTrip(5));
        verify(repo).deleteById(5);
    }
}

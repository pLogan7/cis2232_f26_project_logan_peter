package ca.hccis.travelBudgetPlanner.rest;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Service-layer tests for the Trip REST service, in the style of the course topic document
 * (<code>@ExtendWith(MockitoExtension.class)</code>, <code>@Mock</code> repository, <code>@InjectMocks</code> service).
 * The repository is a mock, so no database and no web server are needed. Covers the happy paths plus
 * 400 (invalid input), 404 (not found) and 409 (duplicate).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository repo;

    @InjectMocks
    private TripService service;

    @BeforeEach
    void provideARequestForTheLocationHeader() {
        // create() builds a Location header from the current request, so provide a fake one
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/TripService/v1/trips");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearTheRequest() {
        RequestContextHolder.resetRequestAttributes();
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

    // ---- GET all

    @Test
    void getAllReturns200WithTheTrips() {
        when(repo.findAll()).thenReturn(List.of(validTrip()));

        ResponseEntity<List<Trip>> response = service.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllReturns204WhenThereAreNoTrips() {
        when(repo.findAll()).thenReturn(List.of());

        assertEquals(HttpStatus.NO_CONTENT, service.getAll().getStatusCode());
    }

    // ---- GET one

    @Test
    void getByIdReturns200WithTheTrip() {
        when(repo.findById(1)).thenReturn(Optional.of(validTrip()));

        ResponseEntity<Trip> response = service.getById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Halifax, Canada", response.getBody().getDestinationName());
    }

    @Test
    void getByIdReturns404WhenTheTripDoesNotExist() {
        when(repo.findById(999)).thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND, service.getById(999).getStatusCode());
    }

    // ---- POST

    @Test
    void postWithANewTravelIdReturns201AndCalculatesTheTotal() {
        Trip trip = validTrip();
        when(repo.existsByTravelId(20001)).thenReturn(false);
        when(repo.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0);
            t.setId(99);
            return t;
        });
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        ResponseEntity<?> response = service.create(trip, noErrors);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        // per person = 300 + 3*100 + 3*50 + 60 + 0 = 810; total = 810*2 + 40 + 10 = 1670
        assertEquals(1670.00, ((Trip) response.getBody()).getTotalCost(), 0.001);
        assertTrue(response.getHeaders().getLocation().toString().endsWith("/99"));
    }

    @Test
    void postIgnoresATotalCostSentByTheClient() {
        Trip trip = validTrip();
        trip.setTotalCost(1.00); // a lying client
        when(repo.existsByTravelId(20001)).thenReturn(false);
        when(repo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        ResponseEntity<?> response = service.create(trip, noErrors);

        assertEquals(1670.00, ((Trip) response.getBody()).getTotalCost(), 0.001);
    }

    @Test
    void postWithInvalidDataReturns400AndDoesNotSave() {
        Trip trip = validTrip();
        BindingResult errors = new BeanPropertyBindingResult(trip, "trip");
        errors.rejectValue("destinationName", "NotBlank", "Destination name is required");

        ResponseEntity<?> response = service.create(trip, errors);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(Integer.valueOf(400), body.get("status"));
        Map<?, ?> fieldErrors = (Map<?, ?>) body.get("errors");
        assertEquals("Destination name is required", fieldErrors.get("destinationName"));
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void postWithADuplicateTravelIdReturns409AndDoesNotSave() {
        Trip trip = validTrip();
        when(repo.existsByTravelId(20001)).thenReturn(true);
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        ResponseEntity<?> response = service.create(trip, noErrors);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(repo, never()).save(any(Trip.class));
    }

    // ---- PUT

    @Test
    void putReturns200AndKeepsTheIdFromTheUrl() {
        Trip trip = validTrip();
        when(repo.existsById(5)).thenReturn(true);
        when(repo.findByTravelId(20001)).thenReturn(Optional.empty());
        when(repo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        ResponseEntity<?> response = service.update(5, trip, noErrors);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Integer.valueOf(5), ((Trip) response.getBody()).getId());
        assertEquals(1670.00, ((Trip) response.getBody()).getTotalCost(), 0.001);
    }

    @Test
    void putReturns404WhenTheTripDoesNotExist() {
        Trip trip = validTrip();
        when(repo.existsById(404)).thenReturn(false);
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        assertEquals(HttpStatus.NOT_FOUND, service.update(404, trip, noErrors).getStatusCode());
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void putReturns409WhenTheTravelIdBelongsToAnotherTrip() {
        Trip trip = validTrip();
        Trip other = validTrip();
        other.setId(9);
        when(repo.existsById(5)).thenReturn(true);
        when(repo.findByTravelId(20001)).thenReturn(Optional.of(other));
        BindingResult noErrors = new BeanPropertyBindingResult(trip, "trip");

        assertEquals(HttpStatus.CONFLICT, service.update(5, trip, noErrors).getStatusCode());
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void putWithInvalidDataReturns400() {
        Trip trip = validTrip();
        BindingResult errors = new BeanPropertyBindingResult(trip, "trip");
        errors.rejectValue("numberOfTravelers", "Min", "At least 1 traveler is required");

        assertEquals(HttpStatus.BAD_REQUEST, service.update(5, trip, errors).getStatusCode());
    }

    // ---- DELETE

    @Test
    void deleteReturns204AndRemovesTheTrip() {
        when(repo.existsById(5)).thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT, service.delete(5).getStatusCode());
        verify(repo).deleteById(5);
    }

    @Test
    void deleteReturns404WhenTheTripDoesNotExist() {
        when(repo.existsById(5)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, service.delete(5).getStatusCode());
        verify(repo, never()).deleteById(any());
    }
}

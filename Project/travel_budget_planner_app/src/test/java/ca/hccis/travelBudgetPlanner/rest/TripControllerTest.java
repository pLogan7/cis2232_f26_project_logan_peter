package ca.hccis.travelBudgetPlanner.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import ca.hccis.travelBudgetPlanner.security.SecurityConfig;
import ca.hccis.travelBudgetPlanner.security.SecurityHelper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests (the course topic's <code>@WebMvcTest</code> + <code>MockMvc</code> example) for the Trip REST
 * service: URLs, HTTP methods, status codes and the JSON that comes back. Only the web layer is started; the
 * repository is a mock, so no database is needed. The security configuration is imported so the real rules
 * apply: <code>/api/**</code> is public, so none of these requests needs a token.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@WebMvcTest(TripService.class)
@Import({SecurityConfig.class, SecurityHelper.class})
class TripControllerTest {

    private static final String URL = "/api/TripService/v1/trips";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TripRepository repo;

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

    // ---- successful requests

    @Test
    void getAllReturns200AndTheTripsAsJson() throws Exception {
        Trip saved = validTrip();
        saved.setId(1);
        when(repo.findAll()).thenReturn(List.of(saved));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destinationName").value("Halifax, Canada"))
                .andExpect(jsonPath("$[0].numberOfTravelers").value(2));
    }

    @Test
    void getOneReturns200AndTheTrip() throws Exception {
        Trip saved = validTrip();
        saved.setId(1);
        when(repo.findById(1)).thenReturn(Optional.of(saved));

        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.travelId").value(20001));
    }

    @Test
    void postCreatesTheTripReturns201AndALocationHeader() throws Exception {
        when(repo.existsByTravelId(20001)).thenReturn(false);
        when(repo.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0);
            t.setId(77);
            return t;
        });

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTrip())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost" + URL + "/77"))
                .andExpect(jsonPath("$.id").value(77))
                // the SERVER calculates the total: 810 * 2 + 40 + 10
                .andExpect(jsonPath("$.totalCost").value(1670.0));
    }

    @Test
    void putUpdatesTheTripAndReturns200() throws Exception {
        when(repo.existsById(5)).thenReturn(true);
        when(repo.findByTravelId(20001)).thenReturn(Optional.empty());
        when(repo.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(put(URL + "/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTrip())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.totalCost").value(1670.0));
    }

    @Test
    void deleteRemovesTheTripAndReturns204() throws Exception {
        when(repo.existsById(5)).thenReturn(true);

        mockMvc.perform(delete(URL + "/5"))
                .andExpect(status().isNoContent());
        verify(repo).deleteById(5);
    }

    @Test
    void getAllReturns204WhenThereAreNoTrips() throws Exception {
        when(repo.findAll()).thenReturn(List.of());

        mockMvc.perform(get(URL))
                .andExpect(status().isNoContent());
    }

    // ---- error conditions

    @Test
    void getOneReturns404WhenTheTripDoesNotExist() throws Exception {
        when(repo.findById(999)).thenReturn(Optional.empty());

        mockMvc.perform(get(URL + "/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putReturns404WhenTheTripDoesNotExist() throws Exception {
        when(repo.existsById(404)).thenReturn(false);

        mockMvc.perform(put(URL + "/404")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTrip())))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns404WhenTheTripDoesNotExist() throws Exception {
        when(repo.existsById(404)).thenReturn(false);

        mockMvc.perform(delete(URL + "/404"))
                .andExpect(status().isNotFound());
        verify(repo, never()).deleteById(any());
    }

    @Test
    void postWithInvalidDataReturns400AndTheFieldErrors() throws Exception {
        Trip bad = validTrip();
        bad.setDestinationName("");
        bad.setNumberOfTravelers(0);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.destinationName").value("Destination name is required"))
                .andExpect(jsonPath("$.errors.numberOfTravelers").value("At least 1 traveler is required"));
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void postWithBrokenJsonReturns400() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postWithADuplicateTravelIdReturns409() throws Exception {
        when(repo.existsByTravelId(20001)).thenReturn(true);

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTrip())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        verify(repo, never()).save(any(Trip.class));
    }

    @Test
    void aDatabaseFailureReturns500WithoutTechnicalDetails() throws Exception {
        when(repo.findAll()).thenThrow(new DataAccessResourceFailureException("Connection refused: jdbc:mysql://localhost"));

        mockMvc.perform(get(URL))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("The database is not available right now. Please try again later."));
    }
}

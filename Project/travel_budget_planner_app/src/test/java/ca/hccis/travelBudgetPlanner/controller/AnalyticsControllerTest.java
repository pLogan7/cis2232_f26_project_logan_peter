package ca.hccis.travelBudgetPlanner.controller;

import ca.hccis.travelBudgetPlanner.analytics.AnalyticsReport;
import ca.hccis.travelBudgetPlanner.analytics.AnalyticsService;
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
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Controller tests for the Trip Analytics page. The service is a mock, so no database is needed; the real Thymeleaf
 * templates ARE rendered, so a mistake in <code>analytics.html</code> or <code>fragments/charts.html</code> shows up
 * here as a failing test.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@WebMvcTest(AnalyticsController.class)
@Import({SecurityConfig.class, SecurityHelper.class})
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnalyticsService service;

    @MockBean
    private TripRepository repo;

    private Trip trip(String destination, int travelers) {
        Trip trip = new Trip();
        trip.setTravelId(10001);
        trip.setDestinationName(destination);
        trip.setNumberOfTravelers(travelers);
        trip.setNumberOfDays(5);
        trip.setFlightCost(500.0);
        trip.setHotelCostPerNight(100.0);
        trip.setFoodCostPerDay(40.0);
        trip.setTransportationCost(50.0);
        trip.setActivitiesCost(100.0);
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(0.0);
        return trip;
    }

    @Test
    void theAnalyticsPageShowsTheChartsWithoutLoggingIn() throws Exception {
        when(service.buildReport()).thenReturn(AnalyticsReport.from(List.of(trip("Paris, France", 2))));

        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(view().name("analytics"))
                .andExpect(content().string(containsString("Average cost per person by destination")))
                .andExpect(content().string(containsString("Where the money goes")))
                .andExpect(content().string(containsString("Paris, France")));
    }

    @Test
    void aDestinationNameWithHtmlIsEscapedInTheChart() throws Exception {
        when(service.buildReport()).thenReturn(AnalyticsReport.from(List.of(trip("<script>alert(1)</script>", 1))));

        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;")));
    }

    @Test
    void anEmptyDatabaseShowsAFriendlyMessage() throws Exception {
        when(service.buildReport()).thenReturn(AnalyticsReport.from(List.of()));

        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("There are no trips yet")));
    }

    @Test
    void aDatabaseFailureShowsAMessageInsteadOfAnErrorPage() throws Exception {
        when(service.buildReport()).thenThrow(new DataAccessResourceFailureException("Connection refused"));

        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("could not be read from the database")));
    }
}

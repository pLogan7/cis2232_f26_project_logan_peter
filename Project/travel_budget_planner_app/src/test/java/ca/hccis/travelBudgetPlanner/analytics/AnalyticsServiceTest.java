package ca.hccis.travelBudgetPlanner.analytics;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Service test: the report is built from whatever the repository (the database) returns.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private TripRepository repo;

    @InjectMocks
    private AnalyticsService service;

    @Test
    void theReportIsBuiltFromTheTripsInTheDatabase() {
        Trip trip = new Trip();
        trip.setDestinationName("Halifax, Canada");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(2);
        trip.setFlightCost(100.0);
        trip.setHotelCostPerNight(50.0);
        trip.setFoodCostPerDay(25.0);
        trip.setTransportationCost(0.0);
        trip.setActivitiesCost(0.0);
        trip.setTravelInsurance(0.0);
        trip.setOtherExpenses(0.0);
        when(repo.findAll()).thenReturn(List.of(trip));

        AnalyticsReport report = service.buildReport();

        // per person = 100 + 2*50 + 2*25 = 250 ; two travelers = 500
        assertEquals(1, report.getTotalTrips());
        assertEquals("$500.00", report.getTotalBudgetText());
        verify(repo).findAll();
    }
}

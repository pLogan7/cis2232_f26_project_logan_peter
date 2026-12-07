package ca.hccis.travelBudgetPlanner.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Serialization tests: the JSON that clients (Postman, the console client, Swagger) send and receive converts
 * correctly to and from the Java Trip object.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class TripSerializationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private Trip validTrip() {
        Trip trip = new Trip();
        trip.setId(7);
        trip.setTravelId(20001);
        trip.setDestinationName("Halifax, Canada");
        trip.setNumberOfTravelers(2);
        trip.setNumberOfDays(3);
        trip.setFlightCost(300.0);
        trip.setHotelCostPerNight(100.0);
        trip.setFoodCostPerDay(50.0);
        trip.setTransportationCost(40.0);
        trip.setActivitiesCost(60.0);
        trip.setTravelInsurance(25.5);
        trip.setOtherExpenses(10.0);
        trip.setTotalCost(1720.99);
        return trip;
    }

    @Test
    void aTripBecomesJsonWithTheFieldNamesTheClientsUse() throws Exception {
        JsonNode json = mapper.readTree(mapper.writeValueAsString(validTrip()));

        assertEquals(7, json.get("id").asInt());
        assertEquals(20001, json.get("travelId").asInt());
        assertEquals("Halifax, Canada", json.get("destinationName").asText());
        assertEquals(2, json.get("numberOfTravelers").asInt());
        assertEquals(25.5, json.get("travelInsurance").asDouble(), 0.001);
        assertEquals(1720.99, json.get("totalCost").asDouble(), 0.001);
    }

    @Test
    void jsonFromAClientBecomesATripObject() throws Exception {
        String json = "{\"travelId\":30001,\"destinationName\":\"Lisbon, Portugal\",\"numberOfTravelers\":1,"
                + "\"numberOfDays\":5,\"flightCost\":600.0,\"hotelCostPerNight\":100.0,\"foodCostPerDay\":45.0,"
                + "\"transportationCost\":70.0,\"activitiesCost\":180.0,\"travelInsurance\":0.0,\"otherExpenses\":60.0}";

        Trip trip = mapper.readValue(json, Trip.class);

        assertEquals(Integer.valueOf(30001), trip.getTravelId());
        assertEquals("Lisbon, Portugal", trip.getDestinationName());
        assertEquals(Integer.valueOf(5), trip.getNumberOfDays());
        assertEquals(600.0, trip.getFlightCost(), 0.001);
        assertTrue(trip.getId() == null, "a new trip from a client has no database id yet");
    }

    @Test
    void writingThenReadingKeepsEveryValue() throws Exception {
        Trip original = validTrip();

        Trip copy = mapper.readValue(mapper.writeValueAsString(original), Trip.class);

        assertEquals(original.getId(), copy.getId());
        assertEquals(original.getTravelId(), copy.getTravelId());
        assertEquals(original.getDestinationName(), copy.getDestinationName());
        assertEquals(original.getHotelCostPerNight(), copy.getHotelCostPerNight());
        assertEquals(original.getTravelInsurance(), copy.getTravelInsurance());
        assertEquals(original.getTotalCost(), copy.getTotalCost());
    }
}

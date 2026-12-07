package ca.hccis.travelBudgetPlanner.dao;

import ca.hccis.travelBudgetPlanner.model.Trip;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for the Trip table using raw JDBC (Sprint 2). Sprint 3 replaces this with Spring Data JPA.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Repository
public class TripDAO {

    private static final String COLUMNS =
            "travelId, destinationName, numberOfTravelers, numberOfDays, flightCost, hotelCostPerNight, "
            + "foodCostPerDay, transportationCost, activitiesCost, travelInsurance, otherExpenses, totalCost";

    private final DataSource dataSource;

    public TripDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Retrieves all trips.
     *
     * @return all trips ordered by id
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<Trip> findAll() {
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT id, " + COLUMNS + " FROM Trip ORDER BY id ASC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trips.add(map(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving all trips", e);
        }
        return trips;
    }

    /**
     * Retrieves one trip by its database id.
     *
     * @param id the primary key
     * @return the trip, or empty if not found
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public Optional<Trip> findById(Integer id) {
        return findOne("SELECT id, " + COLUMNS + " FROM Trip WHERE id = ?", id);
    }

    /**
     * Retrieves one trip by its travel id (used for the duplicate check).
     *
     * @param travelId the travel id 10000-99999
     * @return the trip, or empty if not found
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public Optional<Trip> findByTravelId(Integer travelId) {
        return findOne("SELECT id, " + COLUMNS + " FROM Trip WHERE travelId = ?", travelId);
    }

    /**
     * Inserts a new trip and puts the generated id into the trip.
     *
     * @param trip the trip to add
     * @return the same trip with its id filled in
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public Trip insert(Trip trip) {
        String sql = "INSERT INTO Trip (" + COLUMNS + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, trip);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    trip.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error inserting trip", e);
        }
        return trip;
    }

    /**
     * Updates an existing trip (matched by id).
     *
     * @param trip the trip with its id set
     * @return true if a row was updated
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public boolean update(Trip trip) {
        String sql = "UPDATE Trip SET travelId=?, destinationName=?, numberOfTravelers=?, numberOfDays=?, "
                + "flightCost=?, hotelCostPerNight=?, foodCostPerDay=?, transportationCost=?, activitiesCost=?, "
                + "travelInsurance=?, otherExpenses=?, totalCost=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, trip);
            ps.setInt(13, trip.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error updating trip " + trip.getId(), e);
        }
    }

    /**
     * Deletes a trip.
     *
     * @param id the primary key
     * @return true if a row was deleted
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public boolean deleteById(Integer id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Trip WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error deleting trip " + id, e);
        }
    }

    private Optional<Trip> findOne(String sql, Integer param) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving trip", e);
        }
    }

    /** Fills parameters 1-12 (the same order as COLUMNS). */
    private void bind(PreparedStatement ps, Trip t) throws SQLException {
        ps.setInt(1, t.getTravelId());
        ps.setString(2, t.getDestinationName());
        ps.setInt(3, t.getNumberOfTravelers());
        ps.setInt(4, t.getNumberOfDays());
        ps.setDouble(5, t.getFlightCost());
        ps.setDouble(6, t.getHotelCostPerNight());
        ps.setDouble(7, t.getFoodCostPerDay());
        ps.setDouble(8, t.getTransportationCost());
        ps.setDouble(9, t.getActivitiesCost());
        ps.setDouble(10, t.getTravelInsurance());
        ps.setDouble(11, t.getOtherExpenses());
        ps.setDouble(12, t.getTotalCost());
    }

    private Trip map(ResultSet rs) throws SQLException {
        Trip t = new Trip();
        t.setId(rs.getInt("id"));
        t.setTravelId(rs.getInt("travelId"));
        t.setDestinationName(rs.getString("destinationName"));
        t.setNumberOfTravelers(rs.getInt("numberOfTravelers"));
        t.setNumberOfDays(rs.getInt("numberOfDays"));
        t.setFlightCost(rs.getDouble("flightCost"));
        t.setHotelCostPerNight(rs.getDouble("hotelCostPerNight"));
        t.setFoodCostPerDay(rs.getDouble("foodCostPerDay"));
        t.setTransportationCost(rs.getDouble("transportationCost"));
        t.setActivitiesCost(rs.getDouble("activitiesCost"));
        t.setTravelInsurance(rs.getDouble("travelInsurance"));
        t.setOtherExpenses(rs.getDouble("otherExpenses"));
        t.setTotalCost(rs.getDouble("totalCost"));
        return t;
    }
}

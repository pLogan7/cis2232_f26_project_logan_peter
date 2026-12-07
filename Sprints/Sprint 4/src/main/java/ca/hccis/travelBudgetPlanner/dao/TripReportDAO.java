package ca.hccis.travelBudgetPlanner.dao;

import ca.hccis.travelBudgetPlanner.model.TripReportRow;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the Trip reports. Uses raw JDBC (NOT Spring Data JPA) as required for Sprint 2.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Repository
public class TripReportDAO {

    private static final String SELECT_ROWS =
            "SELECT id, destinationName, numberOfTravelers, numberOfDays, totalCost FROM Trip";

    private final DataSource dataSource;

    public TripReportDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Retrieves every trip (no filter).
     *
     * @return all trips ordered by id
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<TripReportRow> getAllTrips() {
        return queryRows(SELECT_ROWS + " ORDER BY id ASC");
    }

    /**
     * Retrieves the trips for one destination. A null or blank destination means no filter.
     *
     * @param destination exact destination name to match (or null/blank for all)
     * @return matching trips ordered by id
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<TripReportRow> getTripSummaryByDestination(String destination) {
        if (destination == null || destination.isBlank()) {
            return getAllTrips();
        }
        return queryRows(SELECT_ROWS + " WHERE destinationName = ? ORDER BY id ASC", destination);
    }

    /**
     * Retrieves the trips with an exact number of travelers. A null or non-positive value means no filter.
     *
     * @param numberOfTravelers exact number of travelers (or null for all)
     * @return matching trips ordered by id
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<TripReportRow> getTripSummaryByTravelers(Integer numberOfTravelers) {
        if (numberOfTravelers == null || numberOfTravelers <= 0) {
            return getAllTrips();
        }
        return queryRows(SELECT_ROWS + " WHERE numberOfTravelers = ? ORDER BY id ASC", numberOfTravelers);
    }

    /**
     * Retrieves the distinct destination names (fills the destination drop-down).
     *
     * @return destination names in alphabetical order
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<String> findDistinctDestinations() {
        List<String> destinations = new ArrayList<>();
        String sql = "SELECT DISTINCT destinationName FROM Trip ORDER BY destinationName ASC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                destinations.add(rs.getString("destinationName"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving distinct destinations", e);
        }
        return destinations;
    }

    /**
     * Retrieves the distinct traveler counts (fills the travelers drop-down).
     *
     * @return traveler counts in ascending order
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public List<Integer> findDistinctNumberOfTravelers() {
        List<Integer> counts = new ArrayList<>();
        String sql = "SELECT DISTINCT numberOfTravelers FROM Trip ORDER BY numberOfTravelers ASC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.add(rs.getInt("numberOfTravelers"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving distinct number of travelers", e);
        }
        return counts;
    }

    /** Runs one report query. The ? placeholders are filled with the params (prevents SQL injection). */
    private List<TripReportRow> queryRows(String sql, Object... params) {
        List<TripReportRow> rows = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error retrieving trip report data", e);
        }
        return rows;
    }

    private TripReportRow mapRow(ResultSet rs) throws SQLException {
        TripReportRow row = new TripReportRow();
        row.setId(rs.getInt("id"));
        row.setDestinationName(rs.getString("destinationName"));
        row.setNumberOfTravelers(rs.getInt("numberOfTravelers"));
        row.setNumberOfDays(rs.getInt("numberOfDays"));
        double total = rs.getDouble("totalCost");
        row.setTotalCost(total);
        // Guard against divide-by-zero (a bad row with 0 travelers must not break the whole report)
        int travelers = row.getNumberOfTravelers();
        row.setCostPerPerson(travelers > 0 ? ca.hccis.travelBudgetPlanner.bo.TripBO.round(total / travelers) : 0);
        return row;
    }
}

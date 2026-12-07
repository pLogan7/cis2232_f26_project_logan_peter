package ca.hccis.travelBudgetPlanner.repository;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for the Trip entity. Spring writes the implementation from the method names.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Repository
public interface TripRepository extends JpaRepository<Trip, Integer> {

    /** Trips whose destination contains the text (case-insensitive). */
    List<Trip> findByDestinationNameContainingIgnoreCase(String destinationName);

    /** Trips with an exact number of travelers. */
    List<Trip> findByNumberOfTravelers(Integer numberOfTravelers);

    /** True if a trip already uses this travel id. */
    boolean existsByTravelId(Integer travelId);

    /** The trip with this travel id, if any. */
    Optional<Trip> findByTravelId(Integer travelId);
}

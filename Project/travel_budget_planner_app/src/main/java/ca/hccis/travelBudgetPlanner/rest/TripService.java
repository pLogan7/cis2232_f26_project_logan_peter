package ca.hccis.travelBudgetPlanner.rest;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.info.Info;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST web service for the Trip data (Sprint 4).
 * <p>
 * Path follows the class standard: <code>/api/&lt;Name&gt;Service/v1/&lt;things&gt;</code>
 * <table>
 *   <caption>HTTP responses</caption>
 *   <tr><td>GET all</td><td>200 + list, or 204 when there are no trips</td></tr>
 *   <tr><td>GET one</td><td>200 + trip, or 404 when it does not exist</td></tr>
 *   <tr><td>POST</td><td>201 + trip (Location header), 400 invalid data, 409 duplicate travelId</td></tr>
 *   <tr><td>PUT</td><td>200 + trip, 400 invalid data, 404 not found, 409 duplicate travelId</td></tr>
 *   <tr><td>DELETE</td><td>204 deleted, or 404 when it does not exist</td></tr>
 * </table>
 * The server always recalculates totalCost with {@link TripBO}; a totalCost sent by the client is ignored.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@RestController
@OpenAPIDefinition(info = @Info(title = "Trip Service", version = "1",
        description = "Services to work with the Travel Budget Planner trips"))
@RequestMapping("/api/TripService/v1/trips")
public class TripService {

    private final TripRepository repo;

    public TripService(TripRepository repo) {
        this.repo = repo;
    }

    /**
     * Gets all of the trips.
     *
     * @return 200 with the trips, or 204 when there are none
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Service to get all the trips")
    @GetMapping
    public ResponseEntity<List<Trip>> getAll() {
        List<Trip> trips = repo.findAll();
        if (trips.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(trips);
    }

    /**
     * Gets one trip.
     *
     * @param id database id of the trip
     * @return 200 with the trip, or 404 if it does not exist
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Service to get one trip by its id")
    @GetMapping("/{id}")
    public ResponseEntity<Trip> getById(@PathVariable Integer id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes one trip.
     *
     * @param id database id of the trip
     * @return 204 when deleted, or 404 if it does not exist
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Service to delete a trip")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Adds a new trip. The data is validated with the same rules as the web form.
     *
     * @param trip the trip from the JSON body
     * @param result validation errors
     * @return 201 with the saved trip, 400 with the field errors, or 409 if the travelId is already used
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Service to add a trip (post)")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Trip trip, BindingResult result) {
        if (result.hasErrors()) {
            return badRequest(result);
        }
        if (repo.existsByTravelId(trip.getTravelId())) {
            return conflict(trip.getTravelId());
        }
        trip.setId(null); // a POST always creates a NEW row, whatever id the client sent
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        Trip saved = repo.save(trip);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    /**
     * Updates an existing trip.
     *
     * @param id database id of the trip to update
     * @param trip the new values from the JSON body
     * @param result validation errors
     * @return 200 with the saved trip, 400 with the field errors, 404 if not found, or 409 if the travelId belongs to another trip
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Service to update a trip (put)")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody Trip trip, BindingResult result) {
        if (result.hasErrors()) {
            return badRequest(result);
        }
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Optional<Trip> sameTravelId = repo.findByTravelId(trip.getTravelId());
        if (sameTravelId.isPresent() && !sameTravelId.get().getId().equals(id)) {
            return conflict(trip.getTravelId());
        }
        trip.setId(id);
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        return ResponseEntity.ok(repo.save(trip));
    }

    /** 400 body: {"status":400, "errors":{"fieldName":"message"}} */
    private ResponseEntity<Map<String, Object>> badRequest(BindingResult result) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : result.getFieldErrors()) {
            errors.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    private ResponseEntity<Map<String, Object>> conflict(Integer travelId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("message", "A trip with travelId " + travelId + " already exists");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}

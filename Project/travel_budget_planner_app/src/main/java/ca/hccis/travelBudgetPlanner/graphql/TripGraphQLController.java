package ca.hccis.travelBudgetPlanner.graphql;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * GraphQL controller (Sprint 4): view and add trips from <code>/graphql-console</code> (or GraphiQL at <code>/graphiql</code>).
 * Uses the same validation rules and the same TripBO calculation as the web pages and the REST service.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Controller
public class TripGraphQLController {

    private final TripRepository repo;
    private final Validator validator;

    public TripGraphQLController(TripRepository repo, Validator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    @QueryMapping
    public List<Trip> trips() {
        return repo.findAll();
    }

    @QueryMapping
    public Trip tripById(@Argument Integer id) {
        return repo.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Trip> tripsByDestination(@Argument String name) {
        return repo.findByDestinationNameContainingIgnoreCase(name);
    }

    @MutationMapping
    public Trip createTrip(@Argument TripInput input) {
        Trip trip = input.toEntity();
        checkValid(trip);
        if (repo.existsByTravelId(trip.getTravelId())) {
            throw new IllegalArgumentException("A trip with travelId " + trip.getTravelId() + " already exists");
        }
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        return repo.save(trip);
    }

    @MutationMapping
    public Trip updateTrip(@Argument Integer id, @Argument TripInput input) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("No trip with id " + id);
        }
        Trip trip = input.toEntity();
        checkValid(trip);
        repo.findByTravelId(trip.getTravelId()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new IllegalArgumentException("Another trip already uses travelId " + trip.getTravelId());
            }
        });
        trip.setId(id);
        trip.setTotalCost(TripBO.calculateTripCost(trip));
        return repo.save(trip);
    }

    @MutationMapping
    public Boolean deleteTrip(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }

    /** Runs the same Bean Validation rules as the web form and shows ALL problems in one message. */
    private void checkValid(Trip trip) {
        Set<ConstraintViolation<Trip>> violations = validator.validate(trip);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new IllegalArgumentException(message);
        }
    }

    /** Shows our own message (instead of a generic INTERNAL_ERROR) when a mutation is rejected. */
    @GraphQlExceptionHandler
    public GraphQLError handleBadInput(IllegalArgumentException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .build();
    }
}

package ca.hccis.travelBudgetPlanner.rest;

import ca.hccis.travelBudgetPlanner.bo.TripBO;
import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Secured REST services (Sprint 4). Both need a valid Google JWT: without one the response is 401,
 * with a valid token from a disallowed e-mail it is 403, otherwise 200.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@RestController
@RequestMapping("/apisecure/v1")
@SecurityRequirement(name = "bearerAuth")
public class SecureTripController {

    private final TripRepository repo;

    public SecureTripController(TripRepository repo) {
        this.repo = repo;
    }

    /**
     * Shows who the token belongs to (proves the token was accepted).
     *
     * @param jwt the validated token
     * @return the token's profile claims
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Secure service - returns the profile found in the JWT")
    @GetMapping("/user-profile")
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public Map<String, Object> getUserProfile(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("status", "Authenticated via Google!");
        profile.put("googleId", jwt.getSubject());
        profile.put("email", jwt.getClaimAsString("email"));
        profile.put("name", jwt.getClaimAsString("name"));
        return profile;
    }

    /**
     * Budget summary of all trips - only for authenticated users.
     *
     * @return trip count, combined cost and average cost
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Operation(summary = "Secure service - trip budget summary")
    @GetMapping("/trips/summary")
    @PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")
    public Map<String, Object> getTripSummary() {
        List<Trip> trips = repo.findAll();
        double combined = 0;
        for (Trip t : trips) {
            combined += t.getTotalCost() == null ? 0 : t.getTotalCost();
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalTrips", trips.size());
        summary.put("totalCombinedCost", TripBO.round(combined));
        summary.put("averageCostPerTrip", trips.isEmpty() ? 0 : TripBO.round(combined / trips.size()));
        return summary;
    }
}

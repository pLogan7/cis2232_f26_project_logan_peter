package ca.hccis.travelBudgetPlanner.rest;

import ca.hccis.travelBudgetPlanner.entity.Trip;
import ca.hccis.travelBudgetPlanner.repository.TripRepository;
import ca.hccis.travelBudgetPlanner.security.SecurityConfig;
import ca.hccis.travelBudgetPlanner.security.SecurityHelper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Authentication / authorization tests for the secured services (<code>/apisecure/v1/**</code>).
 * <ul>
 *   <li>no token or a bad token: 401 Unauthorized</li>
 *   <li>valid token but an e-mail that is not allowed (not @gmail.com, or not verified): 403 Forbidden</li>
 *   <li>valid token with an allowed e-mail: 200</li>
 * </ul>
 * <code>jwt()</code> from spring-security-test plays the part of a token that Google has already signed, so no
 * internet and no real Google account are needed here. (The real token is tried with Postman / Swagger.)
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@WebMvcTest(SecureTripController.class)
@Import({SecurityConfig.class, SecurityHelper.class})
class SecureTripControllerTest {

    private static final String PROFILE = "/apisecure/v1/user-profile";
    private static final String SUMMARY = "/apisecure/v1/trips/summary";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripRepository repo;

    @Test
    void requestWithoutATokenReturns401() throws Exception {
        mockMvc.perform(get(PROFILE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithAGarbageTokenReturns401() throws Exception {
        mockMvc.perform(get(PROFILE).header("Authorization", "Bearer this-is-not-a-real-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenWithAnAllowedEmailReturns200AndTheProfile() throws Exception {
        mockMvc.perform(get(PROFILE).with(jwt().jwt(token -> token
                        .subject("1234567890")
                        .claim("email", "peter@gmail.com")
                        .claim("email_verified", true)
                        .claim("name", "Peter Logan"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("peter@gmail.com"))
                .andExpect(jsonPath("$.googleId").value("1234567890"))
                .andExpect(jsonPath("$.name").value("Peter Logan"));
    }

    @Test
    void validTokenWithADisallowedEmailReturns403() throws Exception {
        mockMvc.perform(get(PROFILE).with(jwt().jwt(token -> token
                        .claim("email", "someone@example.com")
                        .claim("email_verified", true))))
                .andExpect(status().isForbidden());
    }

    @Test
    void validTokenWithAnUnverifiedEmailReturns403() throws Exception {
        mockMvc.perform(get(PROFILE).with(jwt().jwt(token -> token
                        .claim("email", "peter@gmail.com")
                        .claim("email_verified", false))))
                .andExpect(status().isForbidden());
    }

    @Test
    void summaryWithoutATokenReturns401() throws Exception {
        mockMvc.perform(get(SUMMARY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void summaryWithAnAllowedTokenCountsAndAveragesTheTrips() throws Exception {
        Trip first = new Trip();
        first.setTotalCost(100.25);
        Trip second = new Trip();
        second.setTotalCost(200.25);
        when(repo.findAll()).thenReturn(List.of(first, second));

        mockMvc.perform(get(SUMMARY).with(jwt().jwt(token -> token
                        .claim("email", "peter@gmail.com")
                        .claim("email_verified", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTrips").value(2))
                .andExpect(jsonPath("$.totalCombinedCost").value(300.5))
                .andExpect(jsonPath("$.averageCostPerTrip").value(150.25));
    }
}

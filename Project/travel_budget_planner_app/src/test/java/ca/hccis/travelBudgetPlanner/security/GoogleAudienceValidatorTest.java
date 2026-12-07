package ca.hccis.travelBudgetPlanner.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the "token must be made for OUR Google client id" rule (the audience claim).
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class GoogleAudienceValidatorTest {

    private final GoogleAudienceValidator validator = new GoogleAudienceValidator("my-client-id.apps.googleusercontent.com");

    private Jwt tokenFor(List<String> audience) {
        return Jwt.withTokenValue("token").header("alg", "none").subject("1").audience(audience).build();
    }

    @Test
    void aTokenForOurClientIdIsAccepted() {
        assertFalse(validator.validate(tokenFor(List.of("my-client-id.apps.googleusercontent.com"))).hasErrors());
    }

    @Test
    void aTokenForAnotherApplicationIsRejected() {
        assertTrue(validator.validate(tokenFor(List.of("some-other-app.apps.googleusercontent.com"))).hasErrors());
    }

    @Test
    void aTokenWithoutAnAudienceIsRejected() {
        Jwt noAudience = Jwt.withTokenValue("token").header("alg", "none").subject("1").build();
        assertTrue(validator.validate(noAudience).hasErrors());
    }
}

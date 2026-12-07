package ca.hccis.travelBudgetPlanner.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/**
 * Makes sure a Google token was created for THIS application (its Google OAuth client id), not for some other
 * application. Google puts the client id in the token's <code>aud</code> (audience) claim.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
public class GoogleAudienceValidator implements OAuth2TokenValidator<Jwt> {

    private final String clientId;

    public GoogleAudienceValidator(String clientId) {
        this.clientId = clientId;
    }

    /**
     * Checks the audience claim of the token.
     *
     * @param jwt the token whose signature was already checked
     * @return success when the audience contains our client id, otherwise a failure
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        List<String> audience = jwt.getAudience();
        if (audience != null && audience.contains(clientId)) {
            return OAuth2TokenValidatorResult.success();
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_audience",
                "The token was not issued for this application's Google client id", null));
    }
}

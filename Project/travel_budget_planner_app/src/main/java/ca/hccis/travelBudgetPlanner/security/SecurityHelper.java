package ca.hccis.travelBudgetPlanner.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Decides whether a valid token holder is also ALLOWED to use the secure service.
 * Used from <code>@PreAuthorize("@securityHelper.hasAllowedEmail(authentication.principal)")</code>.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Component("securityHelper")
public class SecurityHelper {

    private final String allowedEmailSuffix;

    public SecurityHelper(@Value("${app.security.allowed-email-suffix:@gmail.com}") String allowedEmailSuffix) {
        this.allowedEmailSuffix = allowedEmailSuffix;
    }

    /**
     * Checks the verified e-mail address in the token.
     *
     * @param jwt the validated token
     * @return true when the token has a verified e-mail ending with the allowed suffix (default @gmail.com)
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    public boolean hasAllowedEmail(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        Boolean verified = jwt.getClaimAsBoolean("email_verified");
        return email != null && !Boolean.FALSE.equals(verified)
                && email.toLowerCase().endsWith(allowedEmailSuffix.toLowerCase());
    }
}

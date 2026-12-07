package ca.hccis.travelBudgetPlanner.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Authorization rule tests: which e-mail addresses may use the secured services.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
class SecurityHelperTest {

    private final SecurityHelper helper = new SecurityHelper("@gmail.com");

    private Jwt token(String email, Boolean verified) {
        Jwt.Builder builder = Jwt.withTokenValue("token").header("alg", "none").subject("1");
        if (email != null) {
            builder.claim("email", email);
        }
        if (verified != null) {
            builder.claim("email_verified", verified);
        }
        return builder.build();
    }

    @Test
    void aVerifiedGmailAddressIsAllowed() {
        assertTrue(helper.hasAllowedEmail(token("peter@gmail.com", true)));
    }

    @Test
    void theCheckIgnoresUpperAndLowerCase() {
        assertTrue(helper.hasAllowedEmail(token("Peter.Logan@GMAIL.COM", true)));
    }

    @Test
    void anotherDomainIsRejected() {
        assertFalse(helper.hasAllowedEmail(token("peter@example.com", true)));
    }

    @Test
    void anUnverifiedAddressIsRejected() {
        assertFalse(helper.hasAllowedEmail(token("peter@gmail.com", false)));
    }

    @Test
    void aTokenWithoutAnEmailIsRejected() {
        assertFalse(helper.hasAllowedEmail(token(null, null)));
    }
}

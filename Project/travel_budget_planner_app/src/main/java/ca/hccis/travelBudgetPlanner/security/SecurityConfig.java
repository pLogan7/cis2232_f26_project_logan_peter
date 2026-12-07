package ca.hccis.travelBudgetPlanner.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;

/**
 * Security setup (Sprint 4 - "use oauth to secure a rest service").
 * <ul>
 *   <li><code>/apisecure/**</code> needs a valid Google-signed JWT in the <code>Authorization: Bearer ...</code> header.</li>
 *   <li>Everything else (the MVC pages, the Trip REST service, Swagger, GraphiQL) stays public so the rest of the
 *       project works exactly as in Sprint 3.</li>
 * </ul>
 * The token is checked against Google's public keys (JWKS), so no client secret is stored in this project.
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${app.security.jwk-set-uri:https://www.googleapis.com/oauth2/v3/certs}")
    private String jwkSetUri;

    /** Your Google OAuth client id. When set, only tokens created for THIS client id are accepted (audience check). */
    @Value("${app.security.google-client-id:}")
    private String googleClientId;

    /**
     * Defines which URLs are protected.
     *
     * @param http Spring Security builder
     * @return the security filter chain
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // The HTML forms and the REST clients (Postman, Swagger, console client) do not send CSRF tokens
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/apisecure/**").authenticated()
                        .anyRequest().permitAll())
                // Tells Spring to read the Bearer token and validate it with the JwtDecoder bean below
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    /**
     * Builds the decoder that checks a Google ID token: signature (Google's keys), expiry, issuer and (when app.security.google-client-id is set) the audience.
     *
     * @return the JWT decoder
     *
     * @author Peter Logan
     * @since 2026-11-05
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

        OAuth2TokenValidator<Jwt> timestampValidator = new JwtTimestampValidator();
        OAuth2TokenValidator<Jwt> issuerValidator = jwt -> {
            String issuer = jwt.getIssuer() != null ? jwt.getIssuer().toString() : "";
            if ("https://accounts.google.com".equals(issuer) || "accounts.google.com".equals(issuer)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_issuer", "The token issuer is not Google", null));
        };

        List<OAuth2TokenValidator<Jwt>> validators = new ArrayList<>();
        validators.add(timestampValidator);
        validators.add(issuerValidator);
        if (googleClientId != null && !googleClientId.isBlank()) {
            validators.add(new GoogleAudienceValidator(googleClientId.trim()));
        }
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(validators));
        return decoder;
    }
}

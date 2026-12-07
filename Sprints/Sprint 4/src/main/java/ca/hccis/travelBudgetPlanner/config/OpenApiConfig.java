package ca.hccis.travelBudgetPlanner.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration. Declares the "bearerAuth" scheme so the Swagger page shows an
 * <b>Authorize</b> button where a Google JWT can be pasted to test the secure services.
 * Swagger UI: <code>http://localhost:8080/swagger-ui.html</code>
 *
 * @author Peter Logan
 * @since 2026-11-05
 */
@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

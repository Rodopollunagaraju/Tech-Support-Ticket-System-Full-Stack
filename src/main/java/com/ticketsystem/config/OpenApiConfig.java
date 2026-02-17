package com.ticketsystem.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the Swagger UI at http://localhost:8080/swagger-ui.html
 *
 * The @SecurityScheme annotation adds a JWT input field to Swagger UI.
 * After calling POST /api/auth/login and copying the token, you can click
 * "Authorize" in Swagger UI and paste it — all subsequent requests will
 * include the Authorization: Bearer <token> header automatically.
 *
 * The @SecurityRequirement on the class-level applies JWT auth to all endpoints.
 * Individual @Operation annotations can override this for public endpoints.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Tech Support Ticket System API",
        version = "1.0.0",
        description = "Enterprise-grade ticket management system. " +
                      "Login via POST /api/auth/login to get a JWT token, " +
                      "then click 'Authorize' above to use protected endpoints.",
        contact = @Contact(name = "IT Department", email = "it-support@company.com")
    ),
    servers = @Server(url = "http://localhost:8080", description = "Local Development"),
    security = @SecurityRequirement(name = "bearerAuth")  // Apply to all endpoints by default
)
@SecurityScheme(
    name = "bearerAuth",
    description = "JWT authentication. Get a token from POST /api/auth/login",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // No beans needed — annotations do all the work
}

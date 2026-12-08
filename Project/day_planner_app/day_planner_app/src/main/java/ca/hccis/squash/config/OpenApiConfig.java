package ca.hccis.squash.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI setup. UI at /swagger-ui.html, JSON at /v3/api-docs.
 * The bearerAuth scheme adds an Authorize button so the secured service can be tried with a JWT.
 *
 * @since 2026-12-08
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dayPlannerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Day Planner API")
                        .version("v1")
                        .description("REST API for day planner events (Sprint 4)"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

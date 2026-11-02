package com.foodlink.reporting_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Describes this service's API for the generated OpenAPI document.
 *
 * Without this bean the documentation is titled "OpenAPI definition"
 * at version "v0", which tells a reader nothing. Everything else --
 * the endpoints, the request and response shapes, which fields are
 * required, the allowed enum values -- springdoc reads from the
 * controllers, the DTO records and the Bean Validation annotations.
 * None of that is written by hand, so none of it can go stale.
 *
 * Browse it at:
 *   /swagger-ui.html   the page
 *   /v3/api-docs       the raw OpenAPI JSON
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reportingServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Reporting Service API")
                        .version("1.0.0")
                        .description("""
                        Read-only aggregated reports across the whole system.

                        This service owns no database. It calls the seven domain services
                        through Eureka and combines their responses.

                        If a service is unavailable the report still returns HTTP 200, with the
                        missing section set to null and the service named in
                        metadata.unavailableServices. A null section means 'could not fetch',
                        which is not the same as zero.
                        """)
                        .contact(new Contact()
                                .name("Bhaskar Shivaji Deore")
                                .url("https://github.com/codingwithbhaskar")))

                // "Try it out" sends requests here, not to this service
                // directly. The Gateway is the documented entry point, and
                // it stays correct even once the individual service ports
                // are closed to the host.
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("API Gateway")));
    }
}

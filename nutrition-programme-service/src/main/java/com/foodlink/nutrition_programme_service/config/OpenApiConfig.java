package com.foodlink.nutrition_programme_service.config;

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
    public OpenAPI nutritionProgrammeServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Nutrition Programme Service API")
                        .version("1.0.0")
                        .description("""
                        Nutrition programmes and the enrollment of beneficiaries in them.

                        Two related resources live here because an enrollment has no meaning
                        without its programme. A beneficiary cannot be enrolled in the same
                        programme twice -- that rule is enforced in the database, not only in
                        code.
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

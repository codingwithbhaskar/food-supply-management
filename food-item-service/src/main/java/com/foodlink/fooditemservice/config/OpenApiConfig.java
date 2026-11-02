package com.foodlink.fooditemservice.config;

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
    public OpenAPI foodItemServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Food Item Service API")
                        .version("1.0.0")
                        .description("""
                        The master catalogue of food items: names, categories, units of measure
                        and nutritional values per unit.

                        Every other service refers to a food item by its id. Names are unique,
                        and items are retired with a soft delete rather than removed, so that
                        historical distribution and procurement records keep their meaning.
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

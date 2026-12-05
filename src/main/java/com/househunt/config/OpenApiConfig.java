package com.househunt.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger Configuration
 * 
 * Configures API documentation for the HouseHunt REST API.
 * Access documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI houseHuntOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HouseHunt API")
                        .description("""
                                Swipe-based rental matching platform connecting landlords and tenants.

                                ## Authentication
                                Most endpoints require JWT authentication. Use the `/api/auth/login`
                                endpoint to obtain a token, then include it in the Authorization header:
                                ```
                                Authorization: Bearer <your-token>
                                ```

                                ## User Roles
                                - **TENANT**: Can browse properties, swipe on properties, and message landlords
                                - **LANDLORD**: Can list properties, swipe on tenants, and message tenants
                                - **ADMIN**: Full system access for moderation and analytics
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("HouseHunt Team")
                                .email("support@househunt.example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token obtained from /api/auth/login")));
    }
}

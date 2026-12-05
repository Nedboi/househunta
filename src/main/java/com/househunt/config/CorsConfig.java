package com.househunt.config;

import org.springframework.lang.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

        @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://localhost:8080}")
        private String allowedOrigins;

        @Override
        public void addCorsMappings(@NonNull CorsRegistry registry) {
                List<String> origins = Arrays.asList(allowedOrigins.split(","));

                registry.addMapping("/api/**")
                                .allowedOrigins(origins.toArray(new String[0]))
                                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                                .allowedHeaders("*")
                                .allowCredentials(true);

                // Allow OAuth2 redirect URIs
                registry.addMapping("/login/oauth2/**")
                                .allowedOrigins(origins.toArray(new String[0]))
                                .allowedMethods("GET");

                registry.addMapping("/oauth2/**")
                                .allowedOrigins(origins.toArray(new String[0]))
                                .allowedMethods("GET", "POST");
        }
}

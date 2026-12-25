package com.househunt.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@SuppressWarnings("deprecation")
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthFilter;
        private final UserDetailsService userDetailsService;
        private final RateLimitFilter rateLimitFilter;
        private final CustomOAuth2UserService customOAuth2UserService;
        private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
        private final PasswordEncoder passwordEncoder;

        @Value("${cors.allowed-origins:http://localhost,http://127.0.0.1,http://localhost:3000,http://127.0.0.1:3000,http://localhost:5173,http://127.0.0.1:5173,http://localhost:8080,http://127.0.0.1:8080}")
        private String allowedOrigins;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf
                                                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                                                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                                                .ignoringRequestMatchers(
                                                                "/api/v1/**",
                                                                "/api/auth/**",
                                                                "/api/v1/auth/**",
                                                                "/ws/**",
                                                                "/api/public/**",
                                                                "/login/oauth2/**",
                                                                "/oauth2/**"))
                                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .authorizeHttpRequests(auth -> auth
                                                // Public endpoints
                                                .requestMatchers("/api/auth/**").permitAll()
                                                .requestMatchers("/api/v1/auth/**").permitAll()
                                                .requestMatchers("/api/public/**").permitAll()
                                                .requestMatchers("/api/v1/locations").permitAll()
                                                .requestMatchers("/api/v1/locations/root").permitAll()
                                                .requestMatchers("/api/v1/locations/search").permitAll()
                                                .requestMatchers("/ws/**").permitAll()
                                                .requestMatchers("/error").permitAll()
                                                .requestMatchers("/login/oauth2/**").permitAll()
                                                .requestMatchers("/oauth2/**").permitAll()
                                                // HH Intelligence - webhook intake is public, sitemap/robots public
                                                .requestMatchers("/api/v1/hh-intelligence/whatsapp/**").permitAll()
                                                .requestMatchers("/api/v1/hh-intelligence/sitemap.xml").permitAll()
                                                .requestMatchers("/api/v1/hh-intelligence/robots.txt").permitAll()
                                                // WhatsApp Cloud webhook (verified by hub token / signature)
                                                .requestMatchers("/api/webhooks/**").permitAll()
                                                .requestMatchers("/api/v1/webhooks/**").permitAll()
                                                // Worker → app callback (token-authenticated in controller)
                                                .requestMatchers("/api/v1/worker/**").permitAll()
                                                // Swagger/API docs
                                                .requestMatchers("/swagger-ui/**").permitAll()
                                                .requestMatchers("/v3/api-docs/**").permitAll()
                                                // Admin endpoints
                                                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                                                // FIX: Apply role restrictions to actual endpoint paths (v1 and without
                                                // version)
                                                .requestMatchers("/api/v1/swipe/**").hasAnyRole("LANDLORD", "TENANT")
                                                .requestMatchers("/api/swipe/**").hasAnyRole("LANDLORD", "TENANT")
                                                // FIX: Apply rate limiting to actual endpoint paths
                                                .requestMatchers("/api/v1/landlord/**").hasRole("LANDLORD")
                                                .requestMatchers("/api/landlord/**").hasRole("LANDLORD")
                                                .requestMatchers("/api/v1/tenant/**").hasRole("TENANT")
                                                .requestMatchers("/api/tenant/**").hasRole("TENANT")
                                                // Agent endpoints - accessible by AGENT role
                                                .requestMatchers("/api/agents/**").hasAnyRole("AGENT", "ADMIN")
                                                // Appointment endpoints - accessible by TENANT, AGENT, and ADMIN
                                                .requestMatchers("/api/appointments/**")
                                                .hasAnyRole("TENANT", "AGENT", "ADMIN")
                                                // Group viewing / pool viewing endpoints
                                                .requestMatchers("/api/v1/viewing-sessions/**")
                                                .hasAnyRole("TENANT", "AGENT", "ADMIN")
                                                .requestMatchers("/api/v1/agent/viewing-sessions/**")
                                                .hasAnyRole("AGENT", "ADMIN")
                                                .requestMatchers("/api/v1/admin/viewing-sessions/**")
                                                .hasRole("ADMIN")
                                                // Landlord endpoints
                                                // Tenant endpoints
                                                // Swipe-to-match: owner criteria & matched tenants, renter matches
                                                .requestMatchers("/api/v1/owner/**")
                                                .hasAnyRole("LANDLORD", "AGENT", "ADMIN")
                                                .requestMatchers("/api/v1/renter/**").hasRole("TENANT")
                                                // WhatsApp notification engine
                                                .requestMatchers("/api/v1/admin/whatsapp/**").hasRole("ADMIN")
                                                .requestMatchers("/api/v1/admin/acquisition/**").hasRole("ADMIN")
                                                .requestMatchers("/api/admin/ai/**").hasRole("ADMIN")
                                                .requestMatchers("/api/v1/whatsapp/**").authenticated()
                                                .requestMatchers("/api/v1/notifications/**").authenticated()
                                                // All other endpoints require authentication
                                                .anyRequest().authenticated())
                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint((request, response, authException) -> {
                                                        response.setContentType("application/json;charset=UTF-8");
                                                        response.setStatus(401);
                                                        response.getWriter().write(
                                                                        "{\"error\":\"Unauthorized\",\"message\":\"Session expired. Please log in again.\"}");
                                                }))
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authenticationProvider(authenticationProvider())
                                .oauth2Login(oAuth2 -> oAuth2
                                                .userInfoEndpoint(userInfo -> userInfo
                                                                .userService(customOAuth2UserService))
                                                .successHandler(oAuth2AuthenticationSuccessHandler)
                                                .failureUrl("/login?error=oauth2_failure"))
                                // FIX: Apply rate limiting filter to all endpoints
                                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration configuration = new CorsConfiguration();

                // Restrict to explicitly configured origins (comma-separated
                // cors.allowed-origins). Never combine wildcard patterns with
                // allowCredentials(true), which would expose the API to any site.
                configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                                .map(String::trim)
                                .filter(origin -> !origin.isEmpty())
                                .toList());

                configuration.setAllowedMethods(Arrays.asList(
                                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

                configuration.setAllowedHeaders(Arrays.asList(
                                "*",
                                "Authorization",
                                "Content-Type",
                                "X-Requested-With",
                                "Accept",
                                "Origin",
                                "X-XSRF-TOKEN",
                                "Access-Control-Request-Method",
                                "Access-Control-Request-Headers"));

                configuration.setExposedHeaders(Arrays.asList(
                                "Access-Control-Allow-Origin",
                                "Access-Control-Allow-Credentials",
                                "Authorization"));

                configuration.setAllowCredentials(true);
                configuration.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                return source;
        }

        @Bean
        public AuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
                authProvider.setUserDetailsService(userDetailsService);
                authProvider.setPasswordEncoder(passwordEncoder);
                return authProvider;
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
                return config.getAuthenticationManager();
        }
}

package com.househunt.controller;

import com.househunt.dto.auth.AuthResponse;
import com.househunt.dto.auth.RegisterRequest;
import com.househunt.service.AuthService;
import com.househunt.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        AuthResponse response = authService.login(email, password);

        // Add refresh token and expiration for token refresh support
        response.setRefreshToken(response.getToken()); // In production, use separate refresh token
        response.setExpiresIn(86400L); // 24 hours in seconds
        response.setTokenType("Bearer");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        var user = authService.getCurrentUser();
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "role", user.getRole().name()));
    }

    /**
     * Logout endpoint - revokes the JWT token
     * FIX: Implements token revocation mechanism (CRITICAL FIX #8)
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // Blacklist the token in Redis
            jwtTokenProvider.blacklistToken(token);

            return ResponseEntity.ok(Map.of(
                    "message", "Logged out successfully",
                    "status", "success"));
        }

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "message", "No valid token provided",
                        "status", "error"));
    }

    /**
     * Refresh token endpoint - generates new access token from refresh token
     * FIX: Implements token refresh mechanism (CRITICAL FIX #7)
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(AuthResponse.builder()
                            .message("Refresh token is required")
                            .build());
        }

        try {
            // Extract user ID from refresh token
            String userId = jwtTokenProvider.extractUserId(refreshToken);
            Long userIdLong = Long.parseLong(userId);

            // Validate refresh token
            if (!jwtTokenProvider.validateRefreshToken(refreshToken, userIdLong)) {
                return ResponseEntity.status(401)
                        .body(AuthResponse.builder()
                                .message("Invalid or expired refresh token")
                                .build());
            }

            // Get user details and generate new tokens
            var userDetails = authService.loadUserById(userIdLong);
            String newAccessToken = jwtTokenProvider.generateToken(
                    userDetails,
                    userIdLong,
                    authService.getUserRole(userIdLong));

            // Generate new refresh token (rotation)
            String newRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails, userIdLong);

            return ResponseEntity.ok(AuthResponse.builder()
                    .token(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .message("Token refreshed successfully")
                    .build());

        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            return ResponseEntity.status(401)
                    .body(AuthResponse.builder()
                            .message("Token refresh failed")
                            .build());
        }
    }
}

package com.househunt.service;

import com.househunt.dto.auth.AuthResponse;
import com.househunt.dto.auth.RegisterRequest;
import com.househunt.model.entity.LandlordProfile;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.entity.User;
import com.househunt.model.enums.UserRole;
import com.househunt.repository.UserRepository;
import com.househunt.security.JwtTokenProvider;
import com.househunt.security.XssSanitizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider jwtTokenProvider;
        private final AuthenticationManager authenticationManager;
        private final XssSanitizer xssSanitizer;
        private final LoginAttemptService loginAttemptService;
        private final WhatsAppNotificationService whatsAppNotificationService;

        @Transactional
        public AuthResponse register(RegisterRequest request) {
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("Email already exists");
                }

                User user = User.builder()
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .role(request.getRole())
                                .isActive(true)
                                .build();

                user = userRepository.save(user);

                // Best-effort WhatsApp welcome (suppressed until a number/consent exists)
                try {
                        whatsAppNotificationService.welcome(user.getId());
                } catch (Exception e) {
                        log.debug("Welcome notification skipped: {}", e.getMessage());
                }

                // Create profile based on role - XSS FIX: Sanitize user input
                String sanitizedFirstName = xssSanitizer.sanitize(
                                request.getFirstName() != null ? request.getFirstName() : "");
                String sanitizedLastName = xssSanitizer.sanitize(
                                request.getLastName() != null ? request.getLastName() : "");

                if (request.getRole() == UserRole.TENANT) {
                        TenantProfile.builder()
                                        .user(user)
                                        .firstName(sanitizedFirstName)
                                        .lastName(sanitizedLastName)
                                        .build();
                        // Will be saved by TenantProfileRepository
                } else if (request.getRole() == UserRole.LANDLORD) {
                        LandlordProfile.builder()
                                        .user(user)
                                        .firstName(sanitizedFirstName)
                                        .lastName(sanitizedLastName)
                                        .build();
                        // Will be saved by LandlordProfileRepository
                }

                String token = generateTokenForUser(user);

                return AuthResponse.builder()
                                .token(token)
                                .email(user.getEmail())
                                .role(user.getRole().name())
                                .userId(user.getId())
                                .build();
        }

        /**
         * SEC-03: Login with account lockout validation
         */
        public AuthResponse login(String email, String password) {
                // First check if user exists and is not locked
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

                // Check if account is locked
                if (loginAttemptService.isAccountLocked(user)) {
                        throw new BadCredentialsException(
                                        "Account is locked. Please try again later or reset your password.");
                }

                // Attempt authentication
                Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(email, password));

                SecurityContextHolder.getContext().setAuthentication(authentication);

                // Reset failed login attempts on successful login
                loginAttemptService.onSuccessfulLogin(user);

                String token = generateTokenForUser(user);

                return AuthResponse.builder()
                                .token(token)
                                .email(user.getEmail())
                                .role(user.getRole().name())
                                .userId(user.getId())
                                .expiresIn(900L) // 15 minutes (SEC-01)
                                .tokenType("Bearer")
                                .build();
        }

        private String generateTokenForUser(User user) {
                UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                                user.getEmail(),
                                user.getPasswordHash(),
                                user.getIsActive(),
                                true, true, true,
                                Collections.singletonList(
                                                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                                                "ROLE_" + user.getRole().name())));
                return jwtTokenProvider.generateToken(userDetails, user.getId(), user.getRole().name());
        }

        public User getCurrentUser() {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String email = authentication.getName();
                return userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));
        }

        public Long getCurrentUserId() {
                return getCurrentUser().getId();
        }

        /**
         * Load user by ID for token refresh
         */
        public UserDetails loadUserById(Long userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return new org.springframework.security.core.userdetails.User(
                                user.getEmail(),
                                user.getPasswordHash(),
                                user.getIsActive(),
                                true, true, true,
                                Collections.singletonList(
                                                new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                                                "ROLE_" + user.getRole().name())));
        }

        /**
         * Get user role by user ID
         */
        public String getUserRole(Long userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                return user.getRole().name();
        }

        /**
         * SEC-02: Refresh token - generates new access token from refresh token
         */
        public AuthResponse refreshToken(String refreshToken) {
                // Validate refresh token
                if (!jwtTokenProvider.validateToken(refreshToken)) {
                        throw new BadCredentialsException("Invalid or expired refresh token");
                }

                String email = jwtTokenProvider.extractUsername(refreshToken);
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                // Validate refresh token against stored token
                if (!jwtTokenProvider.validateRefreshToken(refreshToken, user.getId())) {
                        throw new BadCredentialsException("Refresh token has been revoked or is invalid");
                }

                if (!user.getIsActive()) {
                        throw new RuntimeException("User account is deactivated");
                }

                // Check if account is locked
                if (loginAttemptService.isAccountLocked(user)) {
                        throw new BadCredentialsException("Account is locked. Please try again later.");
                }

                // Generate new access and refresh tokens
                UserDetails userDetails = loadUserById(user.getId());
                String newAccessToken = jwtTokenProvider.generateToken(userDetails, user.getId(),
                                user.getRole().name());
                String newRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails, user.getId());

                return AuthResponse.builder()
                                .token(newAccessToken)
                                .refreshToken(newRefreshToken)
                                .email(user.getEmail())
                                .role(user.getRole().name())
                                .userId(user.getId())
                                .tokenType("Bearer")
                                .expiresIn(900L) // 15 minutes in seconds (SEC-01)
                                .message("Token refreshed successfully")
                                .build();
        }
}

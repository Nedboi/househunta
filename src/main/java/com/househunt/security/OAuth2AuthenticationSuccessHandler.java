package com.househunt.security;

import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * After a successful Google OAuth2 login, redirect the browser to the
 * frontend landing page with the JWT token (and optional "new" flag) in
 * the query-string so the SPA can pick it up without a server-side session.
 *
 * Existing users → /index.html?token=xxx&role=TENANT
 * Brand-new users → /index.html?token=xxx&new=true
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

        private final UserRepository userRepository;
        private final JwtTokenProvider jwtTokenProvider;

        /** Base URL of the webapp – override in application.properties if needed. */
        @Value("${app.frontend-url:}")
        private String frontendUrl;

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request,
                        HttpServletResponse response,
                        Authentication authentication) throws IOException {

                OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
                String email = oAuth2User.getAttribute("email");

                try {
                        User user = userRepository.findByEmail(email)
                                        .orElseThrow(() -> new RuntimeException(
                                                        "User not found after OAuth2: " + email));

                        String token = generateTokenForUser(user);
                        boolean isNewUser = isNewGoogleUser(user);
                        String roleName = user.getRole().name();

                        String redirect = buildRedirectUrl(request, token, roleName, isNewUser);
                        log.info("OAuth2 success for {} (new={}), redirecting to frontend", email, isNewUser);
                        getRedirectStrategy().sendRedirect(request, response, redirect);

                } catch (Exception e) {
                        log.error("OAuth2 success handler failed for {}: {}", email, e.getMessage());
                        getRedirectStrategy().sendRedirect(request, response,
                                        resolveFrontend(request) + "/index.html?error=oauth2_failed");
                }
        }

        // ── helpers ──────────────────────────────────────────────────────────────

        private String generateTokenForUser(User user) {
                List<SimpleGrantedAuthority> authorities = List.of(
                                new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                                user.getEmail(),
                                user.getPasswordHash() != null ? user.getPasswordHash() : "",
                                user.getIsActive(),
                                true, true, true,
                                authorities);
                return jwtTokenProvider.generateToken(userDetails, user.getId(), user.getRole().name());
        }

        /**
         * Heuristic: a user is "new" if their profile has no name set yet
         * (the GoogleOAuth2Service just persisted the User entity, but the name
         * fields are on the TenantProfile/LandlordProfile which gets populated
         * later). For simplicity we treat a user as new if their createdAt is
         * within the last 30 seconds.
         */
        private boolean isNewGoogleUser(User user) {
                if (user.getCreatedAt() == null)
                        return false;
                return Duration.between(user.getCreatedAt(), LocalDateTime.now()).getSeconds() < 30;
        }

        private String buildRedirectUrl(HttpServletRequest request,
                        String token, String role, boolean isNew) {
                String base = resolveFrontend(request);
                if (isNew) {
                        return base + "/index.html?token=" + token + "&new=true";
                }
                return base + "/index.html?token=" + token + "&role=" + role;
        }

        private String resolveFrontend(HttpServletRequest request) {
                if (frontendUrl != null && !frontendUrl.isBlank()) {
                        return frontendUrl;
                }
                // Derive from incoming request (works for localhost and prod alike)
                String scheme = request.getScheme();
                String host = request.getServerName();
                int port = request.getServerPort();
                if ((scheme.equals("http") && port == 80) ||
                                (scheme.equals("https") && port == 443)) {
                        return scheme + "://" + host;
                }
                return scheme + "://" + host + ":" + port;
        }
}

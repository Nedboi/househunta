package com.househunt.service;

import com.househunt.dto.auth.AuthResponse;
import com.househunt.model.entity.LandlordProfile;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.entity.User;
import com.househunt.model.enums.UserRole;
import com.househunt.repository.LandlordProfileRepository;
import com.househunt.repository.TenantProfileRepository;
import com.househunt.repository.UserRepository;
import com.househunt.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleOAuth2Service {

    private final UserRepository userRepository;
    private final LandlordProfileRepository landlordProfileRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse processGoogleOAuth2User(Map<String, Object> attributes, String accessToken, String refreshToken) {
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String googleId = (String) attributes.get("sub");
        String pictureUrl = (String) attributes.get("picture");

        if (email == null || googleId == null) {
            throw new RuntimeException("Invalid Google OAuth2 response");
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(email);

        User user;
        if (existingUserOpt.isPresent()) {
            user = existingUserOpt.get();
            
            if (!"GOOGLE".equals(user.getAuthProvider())) {
                log.warn("User {} exists with provider {} but trying to login with Google", 
                        email, user.getAuthProvider());
                throw new RuntimeException("This email is already registered with a different provider. Please use your original login method.");
            }

            user.setProviderId(googleId);
            user.setOauthAccessToken(accessToken);
            if (refreshToken != null) {
                user.setOauthRefreshToken(refreshToken);
            }
            user = userRepository.save(user);
            log.info("Google OAuth2 user logged in: {}", email);
        } else {
            user = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(java.util.UUID.randomUUID().toString()))
                    .authProvider("GOOGLE")
                    .providerId(googleId)
                    .oauthAccessToken(accessToken)
                    .oauthRefreshToken(refreshToken)
                    .role(UserRole.TENANT)
                    .isActive(true)
                    .build();
            user = userRepository.save(user);

            String firstName = "";
            String lastName = "";
            if (name != null && !name.isEmpty()) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : "";
            }

            TenantProfile tenantProfile = TenantProfile.builder()
                    .user(user)
                    .firstName(firstName)
                    .lastName(lastName)
                    .profileImageUrl(pictureUrl)
                    .build();
            tenantProfileRepository.save(tenantProfile);

            log.info("New Google OAuth2 user registered: {}", email);
        }

        String token = generateTokenForUser(user);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .userId(user.getId())
                .tokenType("Bearer")
                .message("Google authentication successful")
                .build();
    }

    @Transactional
    public AuthResponse registerGoogleLandlord(Map<String, Object> attributes, String accessToken, String refreshToken) {
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String googleId = (String) attributes.get("sub");
        String pictureUrl = (String) attributes.get("picture");

        if (email == null || googleId == null) {
            throw new RuntimeException("Invalid Google OAuth2 response");
        }

        Optional<User> existingUserOpt = userRepository.findByEmail(email);

        User user;
        if (existingUserOpt.isPresent()) {
            user = existingUserOpt.get();
            
            if (!"GOOGLE".equals(user.getAuthProvider())) {
                throw new RuntimeException("This email is already registered with a different provider.");
            }

            user.setProviderId(googleId);
            user.setOauthAccessToken(accessToken);
            if (refreshToken != null) {
                user.setOauthRefreshToken(refreshToken);
            }
            user = userRepository.save(user);
        } else {
            user = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(java.util.UUID.randomUUID().toString()))
                    .authProvider("GOOGLE")
                    .providerId(googleId)
                    .oauthAccessToken(accessToken)
                    .oauthRefreshToken(refreshToken)
                    .role(UserRole.LANDLORD)
                    .isActive(true)
                    .build();
            user = userRepository.save(user);

            String firstName = "";
            String lastName = "";
            if (name != null && !name.isEmpty()) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : "";
            }

            LandlordProfile landlordProfile = LandlordProfile.builder()
                    .user(user)
                    .firstName(firstName)
                    .lastName(lastName)
                    .profileImageUrl(pictureUrl)
                    .isVerified(false)
                    .build();
            landlordProfileRepository.save(landlordProfile);
        }

        String token = generateTokenForUser(user);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .userId(user.getId())
                .tokenType("Bearer")
                .message("Google landlord registration successful")
                .build();
    }

    private String generateTokenForUser(User user) {
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                user.getIsActive(),
                true, true, true,
                Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        return jwtTokenProvider.generateToken(userDetails, user.getId(), user.getRole().name());
    }
}

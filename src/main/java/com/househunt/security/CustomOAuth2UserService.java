package com.househunt.security;

import com.househunt.service.GoogleOAuth2Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final GoogleOAuth2Service googleOAuth2Service;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        try {
            String accessToken = userRequest.getAccessToken().getTokenValue();
            String refreshToken = null;

            Map<String, Object> attributes = new HashMap<>(oauth2User.getAttributes());

            googleOAuth2Service.processGoogleOAuth2User(attributes, accessToken, refreshToken);

            log.info("Google OAuth2 authentication successful for: {}", oauth2User.getName());

        } catch (Exception e) {
            log.error("Error processing Google OAuth2 user: {}", e.getMessage());
            throw new OAuth2AuthenticationException(e.getMessage());
        }

        return oauth2User;
    }
}

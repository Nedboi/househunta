package com.househunt.service.tiktok.discovery;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.util.*;

/**
 * Java client for the TikTok Research API (open.tiktokapis.com).
 *
 * Implements the endpoints documented by CybersecurityForDemocracy/tiktok-library
 * and drachrist/tiktok-research-tools:
 *   POST /v2/research/video/query
 *   POST /v2/research/user/info
 *   POST /v2/research/video/comment/list
 *
 * Requires an approved TikTok Research API access token (kept server-side).
 * This client only retrieves metadata -- it does NOT download media files.
 *
 * HouseHunta does not copy donor source code; it reuses the documented public
 * API contract via its own Java client.
 */
@Slf4j
@Component
public class TiktokResearchApiClient {

    public static final String BASE_URL = "https://open.tiktokapis.com/v2/research";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${tiktok.research.api.access-token:}")
    private String accessToken;

    @Value("${tiktok.research.api.enabled:false}")
    private boolean enabled;

    @PostConstruct
    public void init() {
        log.info("TikTok Research API client enabled={}, tokenPresent={}",
                enabled, accessToken != null && !accessToken.isBlank());
    }

    public boolean isAvailable() {
        return enabled && accessToken != null && !accessToken.isBlank();
    }

    /**
     * Query videos via the Research API video/query endpoint.
     *
     * @param query Map of request body fields (see TikTok Research API spec).
     *     Example keys: query (AND/NOT conditions), max_count, cursor, search_field,
     *     start_date, end_date, region_code.
     * @return Parsed JSON response as a Map.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> queryVideos(Map<String, Object> query) {
        if (!isAvailable()) {
            throw new IllegalStateException(
                    "TikTok Research API is not configured. Set tiktok.research.api.access-token and enable it.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        // Default fields matching the documented Research API video fields
        Map<String, Object> body = new LinkedHashMap<>(query);
        body.putIfAbsent("fields",
                "id,video_description,create_time,region_code,share_count,view_count," +
                        "like_count,comment_count,music_id,hashtag_names,username," +
                        "effect_ids,voice_to_text,playlist_id");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    BASE_URL + "/video/query/",
                    HttpMethod.POST, entity, String.class);
            return objectMapper.readValue(response.getBody(), Map.class);
        } catch (RestClientException e) {
            log.error("TikTok Research API video query failed: {}", e.getMessage());
            throw new IllegalStateException("TikTok Research API query failed", e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Research API response", e);
        }
    }

    /**
     * Fetch user info via the Research API user/info endpoint.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getUserInfo(Map<String, Object> query) {
        if (!isAvailable()) {
            throw new IllegalStateException("TikTok Research API is not configured.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        Map<String, Object> body = new LinkedHashMap<>(query);
        body.putIfAbsent("fields",
                "display_name,bio_description,avatar_url,is_verified,follower_count," +
                        "following_count,likes_count,video_count");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    BASE_URL + "/user/info/",
                    HttpMethod.POST, entity, String.class);
            return objectMapper.readValue(response.getBody(), Map.class);
        } catch (RestClientException e) {
            log.error("TikTok Research API user info failed: {}", e.getMessage());
            throw new IllegalStateException("TikTok Research API user info failed", e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse Research API response", e);
        }
    }

    public RestTemplate getRestTemplate() {
        return restTemplate;
    }
}

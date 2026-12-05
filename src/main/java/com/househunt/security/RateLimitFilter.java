package com.househunt.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Distributed rate limiting filter for authentication endpoints
 * Uses Redis for cross-instance rate limiting
 * Prevents brute force attacks on login/register endpoints
 */
@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private final StringRedisTemplate redisTemplate;

    @Value("${rate-limit.auth.requests-per-minute:10}")
    private int authRequestsPerMinute;

    @Value("${rate-limit.auth.requests-per-hour:100}")
    private int authRequestsPerHour;

    @Value("${rate-limit.swipe.requests-per-minute:30}")
    private int swipeRequestsPerMinute;

    @Value("${rate-limit.swipe.requests-per-hour:200}")
    private int swipeRequestsPerHour;

    private static final String RATE_LIMIT_AUTH_PREFIX = "rate-limit:auth:";
    private static final String RATE_LIMIT_SWIPE_PREFIX = "rate-limit:swipe:";
    private static final long MINUTE_WINDOW_SECONDS = 60;
    private static final long HOUR_WINDOW_SECONDS = 3600;

    public RateLimitFilter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        String clientId = getClientId(request);

        // Apply rate limiting based on endpoint type
        if (path.startsWith("/api/auth/")) {
            // Auth endpoint rate limiting
            if (tryConsumeAuth(clientId)) {
                filterChain.doFilter(request, response);
            } else {
                log.warn("Auth rate limit exceeded for client: {} on path: {}", clientId, path);
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Rate limit exceeded. Please try again later.\"}");
                return;
            }
        } else if (path.startsWith("/api/v1/swipe/action")) {
            // Swipe endpoint rate limiting (CRITICAL - prevents bot attacks)
            if (tryConsumeSwipe(clientId)) {
                filterChain.doFilter(request, response);
            } else {
                log.warn("Swipe rate limit exceeded for client: {} on path: {}", clientId, path);
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many swipe actions. Please slow down.\"}");
                return;
            }
        } else {
            // No rate limiting for other endpoints
            filterChain.doFilter(request, response);
        }
    }

    /**
     * Try to consume from the auth rate limiter using Redis
     */
    private boolean tryConsumeAuth(String clientId) {
        String minuteKey = RATE_LIMIT_AUTH_PREFIX + clientId + ":minute";
        String hourKey = RATE_LIMIT_AUTH_PREFIX + clientId + ":hour";

        try {
            // Check minute limit
            Long minuteCount = redisTemplate.opsForValue().increment(minuteKey);
            if (minuteCount != null && minuteCount == 1) {
                redisTemplate.expire(minuteKey, MINUTE_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            if (minuteCount != null && minuteCount > authRequestsPerMinute) {
                return false;
            }

            // Check hour limit
            Long hourCount = redisTemplate.opsForValue().increment(hourKey);
            if (hourCount != null && hourCount == 1) {
                redisTemplate.expire(hourKey, HOUR_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            if (hourCount != null && hourCount > authRequestsPerHour) {
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("Redis auth rate limit check failed: {}. Allowing request (fail-open)", e.getMessage());
            return true;
        }
    }

    /**
     * Try to consume from the swipe rate limiter using Redis
     * CRITICAL: Prevents bot attacks on swipe endpoint
     */
    private boolean tryConsumeSwipe(String clientId) {
        String minuteKey = RATE_LIMIT_SWIPE_PREFIX + clientId + ":minute";
        String hourKey = RATE_LIMIT_SWIPE_PREFIX + clientId + ":hour";

        try {
            // Check minute limit
            Long minuteCount = redisTemplate.opsForValue().increment(minuteKey);
            if (minuteCount != null && minuteCount == 1) {
                redisTemplate.expire(minuteKey, MINUTE_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            if (minuteCount != null && minuteCount > swipeRequestsPerMinute) {
                return false;
            }

            // Check hour limit
            Long hourCount = redisTemplate.opsForValue().increment(hourKey);
            if (hourCount != null && hourCount == 1) {
                redisTemplate.expire(hourKey, HOUR_WINDOW_SECONDS, TimeUnit.SECONDS);
            }
            if (hourCount != null && hourCount > swipeRequestsPerHour) {
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("Redis swipe rate limit check failed: {}. Allowing request (fail-open)", e.getMessage());
            return true;
        }
    }

    private String getClientId(HttpServletRequest request) {
        // Use IP address as client identifier
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getRequestURI();
        // Don't filter non-auth endpoints
        return !path.startsWith("/api/auth/");
    }
}
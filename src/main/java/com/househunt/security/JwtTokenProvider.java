package com.househunt.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    // Minimum key length for HMAC-SHA256 (256 bits = 32 bytes)
    private static final int MIN_SECRET_LENGTH = 32;

    @Value("${jwt.expiration:86400000}")
    private Long expiration;

    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpiration;

    private final StringRedisTemplate redisTemplate;

    private static final String BLACKLIST_PREFIX = "jwt:blacklist:";
    private static final String REFRESH_PREFIX = "jwt:refresh:";

    public JwtTokenProvider(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Validate JWT secret on initialization
     * SECURITY FIX: Ensure JWT secret meets minimum security requirements
     */
    @jakarta.annotation.PostConstruct
    public void validateJwtSecret() {
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException(
                    "SECURITY ERROR: JWT secret is not configured. " +
                            "Set JWT_SECRET environment variable with a strong secret (minimum 32 characters). " +
                            "Generate with: openssl rand -base64 64");
        }

        if (secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    String.format(
                            "SECURITY ERROR: JWT secret is too short (%d characters). " +
                                    "Minimum length is %d characters for HMAC-SHA256 security. " +
                                    "Generate a strong secret with: openssl rand -base64 64",
                            secret.length(), MIN_SECRET_LENGTH));
        }

        // Check for common weak secrets
        String lowerSecret = secret.toLowerCase();
        String[] weakSecrets = { "secret", "password", "12345678", "jwt_secret", "changeme", "default" };
        for (String weak : weakSecrets) {
            if (lowerSecret.contains(weak)) {
                throw new IllegalStateException(
                        "SECURITY ERROR: JWT secret contains a weak/common pattern. " +
                                "Use a cryptographically random secret. Generate with: openssl rand -base64 64");
            }
        }

        System.out.println("✓ JWT secret validation passed (length: " + secret.length() + " characters)");
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Generate access token with user details
     */
    public String generateToken(UserDetails userDetails, Long userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("role", role);
        claims.put("type", "access");
        return createToken(claims, userDetails.getUsername(), expiration);
    }

    /**
     * Generate refresh token
     */
    public String generateRefreshToken(UserDetails userDetails, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("type", "refresh");
        String token = createToken(claims, userDetails.getUsername(), refreshExpiration);

        // Store refresh token in Redis
        redisTemplate.opsForValue().set(
                REFRESH_PREFIX + userId,
                token,
                refreshExpiration,
                TimeUnit.MILLISECONDS);

        return token;
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername(), expiration);
    }

    private String createToken(Map<String, Object> claims, String subject, Long tokenExpiration) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + tokenExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Validate token - checks expiration and blacklist
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token) && !isTokenBlacklisted(token));
    }

    /**
     * Validate token without UserDetails
     */
    public Boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return !isTokenExpired(token) && !isTokenBlacklisted(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Check if token is blacklisted
     */
    public boolean isTokenBlacklisted(String token) {
        try {
            String jti = extractClaim(token, Claims::getId);
            if (jti == null) {
                // If no JTI, use token hash as key
                jti = String.valueOf(token.hashCode());
            }
            return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jti));
        } catch (Exception e) {
            // If Redis is unavailable, assume token is not blacklisted
            return false;
        }
    }

    /**
     * Blacklist a token (for logout)
     */
    public void blacklistToken(String token) {
        try {
            Date expiration = extractExpiration(token);
            long ttl = expiration.getTime() - System.currentTimeMillis();

            if (ttl > 0) {
                String jti = extractClaim(token, Claims::getId);
                if (jti == null) {
                    jti = String.valueOf(token.hashCode());
                }
                redisTemplate.opsForValue().set(
                        BLACKLIST_PREFIX + jti,
                        "blacklisted",
                        ttl,
                        TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
            // Log error but don't fail logout
            System.err.println("Failed to blacklist token: " + e.getMessage());
        }
    }

    /**
     * Validate refresh token
     */
    public Boolean validateRefreshToken(String token, Long userId) {
        try {
            String storedToken = redisTemplate.opsForValue().get(REFRESH_PREFIX + userId);
            return token.equals(storedToken) && validateToken(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Revoke refresh token
     */
    public void revokeRefreshToken(Long userId) {
        redisTemplate.delete(REFRESH_PREFIX + userId);
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userId", String.class);
    }

    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }
}
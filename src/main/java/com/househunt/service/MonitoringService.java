package com.househunt.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Monitoring and Metrics Service
 * 
 * Provides application monitoring and health checks:
 * - System health indicators
 * - Application metrics tracking
 * - Performance monitoring
 * 
 * FIX: Added monitoring and alerting (as recommended in audit)
 */
@Service
@Slf4j
public class MonitoringService implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    // Simple in-memory metrics
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final Map<String, AtomicLong> endpointCounts = new HashMap<>();

    /**
     * Record a request for metrics tracking
     */
    public void recordRequest(String endpoint) {
        totalRequests.incrementAndGet();
        endpointCounts.computeIfAbsent(endpoint, k -> new AtomicLong(0)).incrementAndGet();
    }

    /**
     * Get current application metrics
     */
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        metrics.put("totalRequests", totalRequests.get());
        metrics.put("uptime", System.currentTimeMillis());
        metrics.put("timestamp", LocalDateTime.now());

        // Endpoint-specific metrics
        Map<String, Long> endpointMetrics = new HashMap<>();
        endpointCounts.forEach((key, value) -> endpointMetrics.put(key, value.get()));
        metrics.put("endpoints", endpointMetrics);

        // Database connection status
        try {
            metrics.put("databaseConnected", isDatabaseHealthy());
        } catch (Exception e) {
            metrics.put("databaseConnected", false);
            metrics.put("databaseError", e.getMessage());
        }

        // Redis connection status
        try {
            metrics.put("redisConnected", isRedisHealthy());
        } catch (Exception e) {
            metrics.put("redisConnected", false);
            metrics.put("redisError", e.getMessage());
        }

        return metrics;
    }

    /**
     * Check database health
     */
    public boolean isDatabaseHealthy() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(5);
        } catch (Exception e) {
            log.error("Database health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Check Redis health
     */
    public boolean isRedisHealthy() {
        if (redisTemplate == null) {
            return false;
        }
        try {
            var connectionFactory = redisTemplate.getConnectionFactory();
            if (connectionFactory == null) {
                return false;
            }
            String pong = connectionFactory.getConnection().ping();
            return "PONG".equals(pong);
        } catch (Exception e) {
            log.error("Redis health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Spring Boot Actuator health indicator implementation
     */
    @Override
    public Health health() {
        boolean dbHealthy = isDatabaseHealthy();

        if (!dbHealthy) {
            return Health.down()
                    .withDetail("database", "unavailable")
                    .withDetail("timestamp", LocalDateTime.now())
                    .build();
        }

        Map<String, Object> details = new HashMap<>();
        details.put("database", "healthy");
        details.put("totalRequests", totalRequests.get());
        details.put("timestamp", LocalDateTime.now());

        return Health.up()
                .withDetails(details)
                .build();
    }
}
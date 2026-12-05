package com.househunt.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Monitoring and Alerting Service for Match Creation
 * 
 * Tracks match creation failures, success rates, and triggers alerts
 * when thresholds are exceeded
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MatchCreationMonitoringService {

    private final StringRedisTemplate redisTemplate;
    private final WhatsAppService whatsAppService;

    private static final String METRICS_PREFIX = "match:metrics:";
    private static final String ALERT_PREFIX = "match:alerts:";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HOUR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd:HH");

    @Value("${monitoring.match.failure-threshold:10}")
    private int failureThreshold;

    @Value("${monitoring.match.failure-rate-threshold:0.1}")
    private double failureRateThreshold;

    @Value("${monitoring.alert.cooldown-minutes:30}")
    private int alertCooldownMinutes;

    @Value("${monitoring.alert.phone-number:}")
    private String alertPhoneNumber;

    /**
     * Record a successful match creation
     */
    public void recordSuccess(Long propertyId, Long landlordId, Long tenantId) {
        try {
            String today = LocalDate.now().format(DATE_FORMAT);
            String hour = LocalDateTime.now().format(HOUR_FORMAT);

            // Increment daily success counter
            String dailySuccessKey = METRICS_PREFIX + "success:daily:" + today;
            redisTemplate.opsForValue().increment(dailySuccessKey);
            redisTemplate.expire(dailySuccessKey, 7, TimeUnit.DAYS);

            // Increment hourly success counter
            String hourlySuccessKey = METRICS_PREFIX + "success:hourly:" + hour;
            redisTemplate.opsForValue().increment(hourlySuccessKey);
            redisTemplate.expire(hourlySuccessKey, 48, TimeUnit.HOURS);

            // Increment property-level success counter
            String propertySuccessKey = METRICS_PREFIX + "success:property:" + propertyId + ":" + today;
            redisTemplate.opsForValue().increment(propertySuccessKey);
            redisTemplate.expire(propertySuccessKey, 7, TimeUnit.DAYS);

            log.debug("Recorded successful match creation: property={}, landlord={}, tenant={}",
                    propertyId, landlordId, tenantId);

        } catch (Exception e) {
            log.error("Failed to record match success metrics: {}", e.getMessage());
        }
    }

    /**
     * Record a failed match creation with reason
     */
    public void recordFailure(Long propertyId, Long landlordId, Long tenantId, String reason) {
        try {
            String today = LocalDate.now().format(DATE_FORMAT);
            String hour = LocalDateTime.now().format(HOUR_FORMAT);

            // Increment daily failure counter
            String dailyFailureKey = METRICS_PREFIX + "failure:daily:" + today;
            redisTemplate.opsForValue().increment(dailyFailureKey);
            redisTemplate.expire(dailyFailureKey, 7, TimeUnit.DAYS);

            // Increment hourly failure counter
            String hourlyFailureKey = METRICS_PREFIX + "failure:hourly:" + hour;
            redisTemplate.opsForValue().increment(hourlyFailureKey);
            redisTemplate.expire(hourlyFailureKey, 48, TimeUnit.HOURS);

            // Increment failure reason counter
            String reasonKey = METRICS_PREFIX + "failure:reason:" + reason + ":" + today;
            redisTemplate.opsForValue().increment(reasonKey);
            redisTemplate.expire(reasonKey, 7, TimeUnit.DAYS);

            // Increment property-level failure counter
            String propertyFailureKey = METRICS_PREFIX + "failure:property:" + propertyId + ":" + today;
            redisTemplate.opsForValue().increment(propertyFailureKey);
            redisTemplate.expire(propertyFailureKey, 7, TimeUnit.DAYS);

            log.warn("Recorded failed match creation: property={}, landlord={}, tenant={}, reason={}",
                    propertyId, landlordId, tenantId, reason);

            // Check if alert threshold is exceeded
            checkFailureThresholds();

        } catch (Exception e) {
            log.error("Failed to record match failure metrics: {}", e.getMessage());
        }
    }

    /**
     * Check if failure thresholds are exceeded and trigger alerts
     */
    private void checkFailureThresholds() {
        try {
            String today = LocalDate.now().format(DATE_FORMAT);
            String hour = LocalDateTime.now().format(HOUR_FORMAT);

            // Get daily counts
            String dailySuccessKey = METRICS_PREFIX + "success:daily:" + today;
            String dailyFailureKey = METRICS_PREFIX + "failure:daily:" + today;

            String successStr = redisTemplate.opsForValue().get(dailySuccessKey);
            String failureStr = redisTemplate.opsForValue().get(dailyFailureKey);

            long successes = successStr != null ? Long.parseLong(successStr) : 0;
            long failures = failureStr != null ? Long.parseLong(failureStr) : 0;
            long total = successes + failures;

            // Check absolute failure threshold
            if (failures >= failureThreshold) {
                triggerAlert("HIGH_FAILURE_COUNT",
                        String.format("Daily match failures reached %d (threshold: %d)",
                                failures, failureThreshold));
            }

            // Check failure rate threshold
            if (total > 0) {
                double failureRate = (double) failures / total;
                if (failureRate >= failureRateThreshold) {
                    triggerAlert("HIGH_FAILURE_RATE",
                            String.format("Daily match failure rate is %.1f%% (threshold: %.1f%%)",
                                    failureRate * 100, failureRateThreshold * 100));
                }
            }

            // Check hourly spike
            String hourlyFailureKey = METRICS_PREFIX + "failure:hourly:" + hour;
            String hourlyFailureStr = redisTemplate.opsForValue().get(hourlyFailureKey);
            long hourlyFailures = hourlyFailureStr != null ? Long.parseLong(hourlyFailureStr) : 0;

            if (hourlyFailures >= failureThreshold / 2) {
                triggerAlert("HOURLY_FAILURE_SPIKE",
                        String.format("Hourly match failures reached %d", hourlyFailures));
            }

        } catch (Exception e) {
            log.error("Error checking failure thresholds: {}", e.getMessage());
        }
    }

    /**
     * Trigger an alert (with cooldown to prevent spam)
     */
    private void triggerAlert(String alertType, String message) {
        try {
            String alertKey = ALERT_PREFIX + alertType;
            String lastAlertStr = redisTemplate.opsForValue().get(alertKey);

            if (lastAlertStr != null) {
                // Alert is in cooldown period
                return;
            }

            // Set alert cooldown
            redisTemplate.opsForValue().set(alertKey, "1", alertCooldownMinutes, TimeUnit.MINUTES);

            // Log alert
            log.error("ALERT [{}]: {}", alertType, message);

            // Send WhatsApp alert if phone number is configured
            if (alertPhoneNumber != null && !alertPhoneNumber.isEmpty()) {
                String alertMessage = String.format("🚨 HouseHunt Alert [%s]\n\n%s\n\nTime: %s",
                        alertType, message, LocalDateTime.now().toString());
                whatsAppService.sendMessageToPhone(alertPhoneNumber, alertMessage);
            }

        } catch (Exception e) {
            log.error("Failed to trigger alert: {}", e.getMessage());
        }
    }

    /**
     * Get current match creation metrics
     */
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        try {
            String today = LocalDate.now().format(DATE_FORMAT);
            String hour = LocalDateTime.now().format(HOUR_FORMAT);

            // Daily metrics
            String dailySuccessKey = METRICS_PREFIX + "success:daily:" + today;
            String dailyFailureKey = METRICS_PREFIX + "failure:daily:" + today;

            String successStr = redisTemplate.opsForValue().get(dailySuccessKey);
            String failureStr = redisTemplate.opsForValue().get(dailyFailureKey);

            long dailySuccesses = successStr != null ? Long.parseLong(successStr) : 0;
            long dailyFailures = failureStr != null ? Long.parseLong(failureStr) : 0;
            long dailyTotal = dailySuccesses + dailyFailures;

            metrics.put("dailySuccesses", dailySuccesses);
            metrics.put("dailyFailures", dailyFailures);
            metrics.put("dailyTotal", dailyTotal);
            metrics.put("dailyFailureRate", dailyTotal > 0 ? (double) dailyFailures / dailyTotal : 0.0);

            // Hourly metrics
            String hourlySuccessKey = METRICS_PREFIX + "success:hourly:" + hour;
            String hourlyFailureKey = METRICS_PREFIX + "failure:hourly:" + hour;

            String hourlySuccessStr = redisTemplate.opsForValue().get(hourlySuccessKey);
            String hourlyFailureStr = redisTemplate.opsForValue().get(hourlyFailureKey);

            long hourlySuccesses = hourlySuccessStr != null ? Long.parseLong(hourlySuccessStr) : 0;
            long hourlyFailures = hourlyFailureStr != null ? Long.parseLong(hourlyFailureStr) : 0;

            metrics.put("hourlySuccesses", hourlySuccesses);
            metrics.put("hourlyFailures", hourlyFailures);

            // Configuration
            metrics.put("failureThreshold", failureThreshold);
            metrics.put("failureRateThreshold", failureRateThreshold);

        } catch (Exception e) {
            log.error("Failed to get metrics: {}", e.getMessage());
            metrics.put("error", e.getMessage());
        }

        return metrics;
    }

    /**
     * Scheduled task to log daily summary
     */
    @Scheduled(cron = "0 0 23 * * *") // Run at 11 PM daily
    public void logDailySummary() {
        try {
            Map<String, Object> metrics = getMetrics();
            log.info("=== Daily Match Creation Summary ===");
            log.info("Total Attempts: {}", metrics.get("dailyTotal"));
            log.info("Successes: {}", metrics.get("dailySuccesses"));
            log.info("Failures: {}", metrics.get("dailyFailures"));
            log.info("Failure Rate: {:.2f}%", (Double) metrics.get("dailyFailureRate") * 100);
            log.info("===================================");
        } catch (Exception e) {
            log.error("Failed to log daily summary: {}", e.getMessage());
        }
    }

    /**
     * Clean up old metrics (older than 7 days)
     */
    @Scheduled(cron = "0 0 3 * * *") // Run at 3 AM daily
    public void cleanupOldMetrics() {
        try {
            // This is handled by Redis TTL, but we can add additional cleanup if needed
            log.debug("Old metrics cleanup completed (handled by Redis TTL)");
        } catch (Exception e) {
            log.error("Failed to cleanup old metrics: {}", e.getMessage());
        }
    }
}
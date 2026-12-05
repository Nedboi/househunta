package com.househunt.scheduler;

import com.househunt.repository.TenantProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Scheduled task for calculating tenant response times
 * Updates average response time for scoring purposes
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ResponseTimeScheduler {

    private final TenantProfileRepository tenantProfileRepository;

    /**
     * Calculate and update average response times daily at 2 AM
     * This runs after data retention cleanup to ensure accurate calculations
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void calculateAverageResponseTimes() {
        log.info("Starting scheduled calculation of average response times");

        try {
            // Calculate average response time for each tenant
            // This query calculates the average from the tenant_response_times table
            // and updates the tenant_profiles.avg_response_time_hours field

            int updatedCount = tenantProfileRepository.updateAverageResponseTimes();

            log.info("Updated average response times for {} tenants", updatedCount);

        } catch (Exception e) {
            log.error("Error calculating average response times: {}", e.getMessage(), e);
        }
    }

    /**
     * Clean up old response time records monthly
     * Keep only last 6 months of data for calculation
     */
    @Scheduled(cron = "0 0 3 1 * ?")
    @Transactional
    public void cleanupOldResponseTimes() {
        log.info("Starting cleanup of old response time records");

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusMonths(6);

            int deletedCount = tenantProfileRepository.deleteOldResponseTimes(cutoffDate);

            log.info("Deleted {} old response time records", deletedCount);

        } catch (Exception e) {
            log.error("Error cleaning up old response times: {}", e.getMessage(), e);
        }
    }
}
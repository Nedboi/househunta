package com.househunt.service;

import com.househunt.repository.NotificationLogRepository;
import com.househunt.repository.PropertyApplicationRepository;
import com.househunt.repository.SwipeActionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Data Retention Service
 * 
 * Implements automated cleanup of old data to prevent unbounded database
 * growth.
 * Runs scheduled jobs to archive/delete old records based on retention
 * policies.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataRetentionService {

    private final SwipeActionRepository swipeActionRepository;
    private final PropertyApplicationRepository propertyApplicationRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final AuditService auditService;

    @Value("${data-retention.swipe-actions-days:90}")
    private int swipeActionsRetentionDays;

    @Value("${data-retention.notification-logs-days:180}")
    private int notificationLogsRetentionDays;

    @Value("${data-retention.rejected-applications-days:365}")
    private int rejectedApplicationsRetentionDays;

    @Value("${data-retention.enabled:true}")
    private boolean retentionEnabled;

    /**
     * Clean up old swipe actions
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupOldSwipeActions() {
        if (!retentionEnabled) {
            log.debug("Data retention is disabled, skipping swipe actions cleanup");
            return;
        }

        log.info("Starting cleanup of swipe actions older than {} days", swipeActionsRetentionDays);

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(swipeActionsRetentionDays);

            // Archive old swipe actions (soft delete)
            int archivedCount = swipeActionRepository.archiveOlderThan(cutoffDate);

            // Hard delete archived records older than 2x retention period
            LocalDateTime hardDeleteCutoff = LocalDateTime.now().minusDays(swipeActionsRetentionDays * 2);
            int deletedCount = swipeActionRepository.deleteArchivedOlderThan(hardDeleteCutoff);

            log.info("Swipe actions cleanup completed: {} archived, {} hard deleted", archivedCount, deletedCount);

            auditService.logAction("SYSTEM", "DATA_RETENTION", "SwipeActions",
                    String.format("Archived: %d, Deleted: %d", archivedCount, deletedCount));
        } catch (Exception e) {
            log.error("Failed to cleanup old swipe actions: {}", e.getMessage(), e);
        }
    }

    /**
     * Clean up old notification logs
     * Runs daily at 2:30 AM
     */
    @Scheduled(cron = "0 30 2 * * ?")
    @Transactional
    public void cleanupOldNotificationLogs() {
        if (!retentionEnabled) {
            log.debug("Data retention is disabled, skipping notification logs cleanup");
            return;
        }

        log.info("Starting cleanup of notification logs older than {} days", notificationLogsRetentionDays);

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(notificationLogsRetentionDays);

            int deletedCount = notificationLogRepository.deleteOlderThan(cutoffDate);

            log.info("Notification logs cleanup completed: {} records deleted", deletedCount);

            auditService.logAction("SYSTEM", "DATA_RETENTION", "NotificationLogs",
                    String.format("Deleted: %d", deletedCount));
        } catch (Exception e) {
            log.error("Failed to cleanup old notification logs: {}", e.getMessage(), e);
        }
    }

    /**
     * Clean up old rejected/withdrawn applications
     * Runs daily at 3 AM
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void cleanupOldRejectedApplications() {
        if (!retentionEnabled) {
            log.debug("Data retention is disabled, skipping rejected applications cleanup");
            return;
        }

        log.info("Starting cleanup of rejected/withdrawn applications older than {} days",
                rejectedApplicationsRetentionDays);

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(rejectedApplicationsRetentionDays);

            // Soft delete old rejected/withdrawn applications
            int softDeletedCount = propertyApplicationRepository.softDeleteRejectedOlderThan(cutoffDate);

            // Hard delete soft-deleted applications older than retention period
            LocalDateTime hardDeleteCutoff = LocalDateTime.now().minusDays(rejectedApplicationsRetentionDays * 2);
            int hardDeletedCount = propertyApplicationRepository.hardDeleteOlderThan(hardDeleteCutoff);

            log.info("Rejected applications cleanup completed: {} soft deleted, {} hard deleted",
                    softDeletedCount, hardDeletedCount);

            auditService.logAction("SYSTEM", "DATA_RETENTION", "PropertyApplications",
                    String.format("SoftDeleted: %d, HardDeleted: %d", softDeletedCount, hardDeletedCount));
        } catch (Exception e) {
            log.error("Failed to cleanup old rejected applications: {}", e.getMessage(), e);
        }
    }

    /**
     * Get retention policy statistics
     */
    public RetentionStats getRetentionStats() {
        RetentionStats stats = new RetentionStats();

        try {
            LocalDateTime swipeCutoff = LocalDateTime.now().minusDays(swipeActionsRetentionDays);
            stats.setOldSwipeActionsCount(swipeActionRepository.countOlderThan(swipeCutoff));

            LocalDateTime notificationCutoff = LocalDateTime.now().minusDays(notificationLogsRetentionDays);
            stats.setOldNotificationLogsCount(notificationLogRepository.countOlderThan(notificationCutoff));

            LocalDateTime applicationCutoff = LocalDateTime.now().minusDays(rejectedApplicationsRetentionDays);
            stats.setOldRejectedApplicationsCount(
                    propertyApplicationRepository.countRejectedOlderThan(applicationCutoff));

            stats.setSwipeActionsRetentionDays(swipeActionsRetentionDays);
            stats.setNotificationLogsRetentionDays(notificationLogsRetentionDays);
            stats.setRejectedApplicationsRetentionDays(rejectedApplicationsRetentionDays);
        } catch (Exception e) {
            log.error("Failed to get retention stats: {}", e.getMessage(), e);
        }

        return stats;
    }

    /**
     * Manual cleanup trigger (for admin use)
     */
    @Transactional
    public void triggerManualCleanup(String cleanupType) {
        log.info("Manual cleanup triggered: {}", cleanupType);

        switch (cleanupType.toLowerCase()) {
            case "swipe_actions":
                cleanupOldSwipeActions();
                break;
            case "notification_logs":
                cleanupOldNotificationLogs();
                break;
            case "rejected_applications":
                cleanupOldRejectedApplications();
                break;
            case "all":
                cleanupOldSwipeActions();
                cleanupOldNotificationLogs();
                cleanupOldRejectedApplications();
                break;
            default:
                throw new IllegalArgumentException("Unknown cleanup type: " + cleanupType);
        }

        auditService.logAction("ADMIN", "MANUAL_CLEANUP", cleanupType, "Triggered manually");
    }

    /**
     * Retention statistics DTO
     */
    @lombok.Data
    public static class RetentionStats {
        private long oldSwipeActionsCount;
        private long oldNotificationLogsCount;
        private long oldRejectedApplicationsCount;
        private int swipeActionsRetentionDays;
        private int notificationLogsRetentionDays;
        private int rejectedApplicationsRetentionDays;
    }
}
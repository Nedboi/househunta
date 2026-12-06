package com.househunt.repository;

import com.househunt.model.entity.NotificationLog;
import com.househunt.model.enums.NotificationStatus;
import com.househunt.model.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

        List<NotificationLog> findByUserIdOrderByCreatedAtDesc(Long userId);

        List<NotificationLog> findByStatus(NotificationStatus status);

        List<NotificationLog> findByType(NotificationType type);

        @Query("SELECT nl FROM NotificationLog nl WHERE nl.status = :status AND nl.createdAt < :cutoffDate")
        List<NotificationLog> findByStatusAndCreatedAtBefore(
                        @Param("status") NotificationStatus status,
                        @Param("cutoffDate") LocalDateTime cutoffDate);

        @Query("SELECT COUNT(nl) FROM NotificationLog nl WHERE nl.createdAt < :cutoffDate")
        long countOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        @Query("DELETE FROM NotificationLog nl WHERE nl.createdAt < :cutoffDate")
        int deleteOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        long countByUserId(Long userId);

        long countByStatusAndCreatedAtAfter(NotificationStatus status, LocalDateTime createdAt);

        @Query("SELECT nl FROM NotificationLog nl WHERE nl.userId = :userId AND nl.type = :type ORDER BY nl.createdAt DESC")
        List<NotificationLog> findByUserIdAndTypeOrderByCreatedAtDesc(
                        @Param("userId") Long userId,
                        @Param("type") NotificationType type);

        // GDPR methods
        List<NotificationLog> findByUserId(Long userId);

        @Modifying
        @Transactional
        void deleteByUserId(Long userId);

        // WhatsApp webhook methods
        java.util.Optional<NotificationLog> findByWhatsappMessageId(String whatsappMessageId);

        java.util.Optional<NotificationLog> findTopByUserIdOrderByCreatedAtDesc(Long userId);
}

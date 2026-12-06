package com.househunt.repository;

import com.househunt.model.entity.WhatsAppNotificationQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsAppNotificationQueueRepository extends JpaRepository<WhatsAppNotificationQueue, Long> {

    List<WhatsAppNotificationQueue> findTop50ByStatusAndAvailableAtLessThanEqualOrderByCreatedAtAsc(
            String status, LocalDateTime now);

    Optional<WhatsAppNotificationQueue> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    void deleteByEventId(String eventId);
}
package com.househunt.repository;

import com.househunt.model.entity.WhatsAppNotification;
import com.househunt.model.enums.WhatsAppDeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WhatsAppNotificationRepository
        extends JpaRepository<WhatsAppNotification, Long>, JpaSpecificationExecutor<WhatsAppNotification> {

    Optional<WhatsAppNotification> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    Optional<WhatsAppNotification> findByWhatsappMessageId(String whatsappMessageId);

    List<WhatsAppNotification> findByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);

    List<WhatsAppNotification> findTop100ByOrderByCreatedAtDesc();

    long countByDeliveryStatus(WhatsAppDeliveryStatus status);
}
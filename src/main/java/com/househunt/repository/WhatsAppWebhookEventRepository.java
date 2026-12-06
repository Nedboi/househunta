package com.househunt.repository;

import com.househunt.model.entity.WhatsAppWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsAppWebhookEventRepository extends JpaRepository<WhatsAppWebhookEvent, Long> {

    Optional<WhatsAppWebhookEvent> findByEventId(String eventId);

    boolean existsByEventId(String eventId);
}
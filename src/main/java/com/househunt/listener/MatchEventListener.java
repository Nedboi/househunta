package com.househunt.listener;

import com.househunt.event.MatchCreatedEvent;
import com.househunt.model.entity.*;
import com.househunt.repository.*;
import com.househunt.service.EventPublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Event listener for match creation events
 * Handles post-match actions in a decoupled manner
 * FIX: Ensures atomic updates for application status and conversation creation
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MatchEventListener {

    private final PropertyApplicationRepository propertyApplicationRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final SwipeMatchRepository swipeMatchRepository;
    private final EventPublisherService eventPublisherService;
    private final PropertyAgentRepository propertyAgentRepository;

    /**
     * Handle match creation event
     * Updates application status and creates conversation atomically
     */
    @EventListener
    @Async("taskExecutor")
    @Transactional
    public void onMatchCreated(MatchCreatedEvent event) {
        log.info("Processing match created event: matchId={}, landlordId={}, tenantId={}",
                event.getMatchId(), event.getLandlordId(), event.getTenantId());

        try {
            // 1. Update application status to MATCHED
            if (event.getApplicationId() != null) {
                Optional<PropertyApplication> applicationOpt = propertyApplicationRepository
                        .findById(event.getApplicationId());

                if (applicationOpt.isPresent()) {
                    PropertyApplication application = applicationOpt.get();
                    application.setStatus(PropertyApplication.ApplicationStatus.MATCHED);
                    application.setMatchedAt(LocalDateTime.now());
                    application.setMatchId(event.getMatchId());
                    propertyApplicationRepository.save(application);
                    log.info("Updated application {} status to MATCHED", event.getApplicationId());
                }
            }

            // 2. Create conversation atomically (with agent routing)
            Optional<SwipeMatch> matchOpt = swipeMatchRepository.findById(event.getMatchId());
            if (matchOpt.isPresent()) {
                SwipeMatch match = matchOpt.get();

                // Check if conversation already exists
                if (!conversationRepository.existsByMatchId(event.getMatchId())) {
                    User landlord = userRepository.findById(event.getLandlordId()).orElse(null);
                    User tenant = userRepository.findById(event.getTenantId()).orElse(null);

                    if (tenant != null) {
                        // Check if property has an assigned agent
                        Agent agent = null;
                        if (match.getProperty() != null) {
                            Optional<PropertyAgent> propertyAgent = propertyAgentRepository
                                    .findActiveByPropertyId(match.getProperty().getId());
                            if (propertyAgent.isPresent()) {
                                agent = propertyAgent.get().getAgent();
                                log.info("Property {} has agent {}, routing conversation through agent",
                                        match.getProperty().getId(), agent.getId());
                            }
                        }

                        Conversation conversation;
                        if (agent != null) {
                            // Route conversation through agent: tenant ↔ agent
                            conversation = Conversation.builder()
                                    .match(match)
                                    .agent(agent)
                                    .user1(agent.getUser()) // Agent as user1
                                    .user2(tenant) // Tenant as user2
                                    .build();
                            log.info("Created agent-routed conversation for match {} (tenant={} ↔ agent={})",
                                    event.getMatchId(), tenant.getId(), agent.getId());
                        } else if (landlord != null) {
                            // Fallback to direct landlord-tenant conversation (legacy)
                            conversation = Conversation.builder()
                                    .match(match)
                                    .user1(landlord)
                                    .user2(tenant)
                                    .build();
                            log.info("Created direct conversation for match {} (landlord={} ↔ tenant={})",
                                    event.getMatchId(), landlord.getId(), tenant.getId());
                        } else {
                            log.error("Cannot create conversation: landlord is null for match {}", event.getMatchId());
                            return;
                        }

                        conversationRepository.save(conversation);
                    }
                }
            }

            // 3. Publish WhatsApp notification event (notify agent if assigned, otherwise
            // landlord)
            try {
                User landlord = userRepository.findById(event.getLandlordId()).orElse(null);
                User tenant = userRepository.findById(event.getTenantId()).orElse(null);

                if (tenant != null) {
                    // Check if property has an assigned agent
                    Long notificationRecipientId = event.getLandlordId();
                    String notificationRecipientName = landlord != null ? landlord.getEmail() : "Landlord";

                    if (matchOpt.isPresent() && matchOpt.get().getProperty() != null) {
                        Optional<PropertyAgent> propertyAgent = propertyAgentRepository
                                .findActiveByPropertyId(matchOpt.get().getProperty().getId());
                        if (propertyAgent.isPresent()) {
                            Agent agent = propertyAgent.get().getAgent();
                            notificationRecipientId = agent.getUser().getId();
                            notificationRecipientName = agent.getFullName();
                            log.info("Notifying agent {} instead of landlord for match {}",
                                    agent.getId(), event.getMatchId());
                        }
                    }

                    eventPublisherService.publishMatchCreated(
                            notificationRecipientId,
                            event.getTenantId(),
                            event.getMatchId(),
                            notificationRecipientName,
                            tenant.getEmail());
                }
            } catch (Exception e) {
                log.error("Failed to publish match notification: {}", e.getMessage());
            }

            log.info("Successfully processed match created event: matchId={}", event.getMatchId());

        } catch (Exception e) {
            log.error("Error processing match created event: {}", e.getMessage(), e);
        }
    }
}
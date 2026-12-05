package com.househunt.service;

import com.househunt.model.entity.*;
import com.househunt.model.enums.MatchStatus;
import com.househunt.model.enums.SwipeDirection;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing swipe matches
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MatchService {

    private final SwipeMatchRepository swipeMatchRepository;
    private final SwipeActionRepository swipeActionRepository;
    private final UserRepository userRepository;
    private final EventPublisherService eventPublisherService;
    private final ConversationRepository conversationRepository;
    private final PropertyAgentRepository propertyAgentRepository;

    /**
     * Process a like from a landlord on a tenant
     * If tenant has already liked the landlord, create a match
     * 
     * @param landlordId The landlord's user ID
     * @param tenantId   The tenant's user ID
     * @param propertyId The property ID
     * @return The match if created, or empty if not
     */
    @Transactional
    public Optional<SwipeMatch> processLandlordLike(Long landlordId, Long tenantId, Long propertyId) {
        log.info("Processing landlord like: landlord={}, tenant={}, property={}", landlordId, tenantId, propertyId);

        // Check if tenant has already liked this landlord (mutual like = match)
        // Tenant liked landlord on this property: propertyId + landlordId + tenantId
        Optional<SwipeAction> existingLike = swipeActionRepository
                .findByPropertyIdAndLandlordIdAndTenantIdAndSwipeDirection(
                        propertyId, landlordId, tenantId, SwipeDirection.RIGHT);

        if (existingLike.isPresent()) {
            // It's a match! Create the match
            return createMatch(landlordId, tenantId, propertyId);
        }

        // No match yet, just record the like
        log.debug("No mutual like yet for landlord={} and tenant={}", landlordId, tenantId);
        return Optional.empty();
    }

    /**
     * Process a like from a tenant on a property/landlord
     * 
     * @param tenantId   The tenant's user ID
     * @param landlordId The landlord's user ID
     * @param propertyId The property ID
     * @return The match if landlord already liked tenant, or empty if not
     */
    @Transactional
    public Optional<SwipeMatch> processTenantLike(Long tenantId, Long landlordId, Long propertyId) {
        log.info("Processing tenant like: tenant={}, landlord={}, property={}", tenantId, landlordId, propertyId);

        // Check if landlord has already liked this tenant
        Optional<SwipeAction> existingLike = swipeActionRepository
                .findByPropertyIdAndLandlordIdAndTenantIdAndSwipeDirection(
                        propertyId, landlordId, tenantId, SwipeDirection.RIGHT);

        if (existingLike.isPresent()) {
            // It's a match! Create the match
            return createMatch(landlordId, tenantId, propertyId);
        }

        log.debug("No mutual like yet for tenant={} and landlord={}", tenantId, landlordId);
        return Optional.empty();
    }

    /**
     * Create a match between landlord and tenant
     * Uses pessimistic locking to prevent race conditions under concurrent load
     */
    private Optional<SwipeMatch> createMatch(Long landlordId, Long tenantId, Long propertyId) {
        // Use pessimistic lock to prevent race conditions
        Optional<SwipeMatch> existingMatch = swipeMatchRepository
                .findByPropertyIdAndLandlordIdAndTenantIdWithLock(propertyId, landlordId, tenantId);

        if (existingMatch.isPresent()) {
            log.debug("Match already exists for landlord={} and tenant={}", landlordId, tenantId);
            return existingMatch;
        }

        // Get the users
        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new IllegalArgumentException("Landlord not found: " + landlordId));
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        // Create the match
        SwipeMatch match = SwipeMatch.builder()
                .landlord(landlord)
                .tenant(tenant)
                .matchStatus(MatchStatus.ACTIVE)
                .build();

        // We need to set property - this would come from the swipe action
        // For now, we'll handle this in the swipe action service

        SwipeMatch savedMatch = swipeMatchRepository.save(match);
        log.info("Created match ID: {} between landlord={} and tenant={}", savedMatch.getId(), landlordId, tenantId);

        // FIX: Automatically create conversation when match is created
        createConversation(savedMatch, landlord, tenant);

        // Publish event for WhatsApp notification
        try {
            eventPublisherService.publishMatchCreated(
                    landlordId,
                    tenantId,
                    savedMatch.getId(),
                    landlord.getEmail(), // Using email as name placeholder - would need name field
                    tenant.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish match created event: {}", e.getMessage());
        }

        return Optional.of(savedMatch);
    }

    /**
     * FIX: Create conversation automatically when match is created
     * Routes conversation through agent if property has one assigned
     */
    private void createConversation(SwipeMatch match, User landlord, User tenant) {
        // Check if conversation already exists
        if (conversationRepository.existsByMatchId(match.getId())) {
            log.debug("Conversation already exists for match={}", match.getId());
            return;
        }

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
            log.info("Created agent-routed conversation for match ID: {} (tenant={} ↔ agent={})",
                    match.getId(), tenant.getId(), agent.getId());
        } else {
            // Fallback to direct landlord-tenant conversation (legacy)
            conversation = Conversation.builder()
                    .match(match)
                    .user1(landlord)
                    .user2(tenant)
                    .build();
            log.info("Created direct conversation for match ID: {} (landlord={} ↔ tenant={})",
                    match.getId(), landlord.getId(), tenant.getId());
        }

        conversationRepository.save(conversation);
    }

    /**
     * Create match with property (called from swipe action processing)
     * Uses pessimistic locking to prevent race conditions
     */
    @Transactional
    public SwipeMatch createMatchWithProperty(Long landlordId, Long tenantId, Property property) {
        // Use pessimistic lock to prevent race conditions
        Optional<SwipeMatch> existingMatch = swipeMatchRepository
                .findByPropertyIdAndLandlordIdAndTenantIdWithLock(property.getId(), landlordId, tenantId);

        if (existingMatch.isPresent()) {
            return existingMatch.get();
        }

        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new IllegalArgumentException("Landlord not found: " + landlordId));
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        SwipeMatch match = SwipeMatch.builder()
                .property(property)
                .landlord(landlord)
                .tenant(tenant)
                .matchStatus(MatchStatus.ACTIVE)
                .build();

        SwipeMatch savedMatch = swipeMatchRepository.save(match);
        log.info("Created match ID: {} between landlord={} and tenant={}", savedMatch.getId(), landlordId, tenantId);

        // FIX: Automatically create conversation when match is created
        createConversation(savedMatch, landlord, tenant);

        // Publish event for WhatsApp notification
        try {
            eventPublisherService.publishMatchCreated(
                    landlordId,
                    tenantId,
                    savedMatch.getId(),
                    landlord.getEmail(),
                    tenant.getEmail());
        } catch (Exception e) {
            log.error("Failed to publish match created event: {}", e.getMessage());
        }

        return savedMatch;
    }

    /**
     * Get matches for a user
     */
    public List<SwipeMatch> getMatchesForUser(Long userId) {
        return swipeMatchRepository.findByLandlordIdOrTenantId(userId, userId);
    }

    /**
     * Get active matches for a user
     */
    public List<SwipeMatch> getActiveMatchesForUser(Long userId) {
        List<SwipeMatch> allMatches = getMatchesForUser(userId);
        return allMatches.stream()
                .filter(m -> m.getMatchStatus() == MatchStatus.ACTIVE)
                .toList();
    }

    /**
     * Unmatch users
     */
    @Transactional
    public void unmatch(Long matchId) {
        SwipeMatch match = swipeMatchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        match.setMatchStatus(MatchStatus.UNMATCHED);
        swipeMatchRepository.save(match);

        log.info("Unmatched match ID: {}", matchId);
    }
}
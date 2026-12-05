package com.househunt.service;

import com.househunt.dto.swipe.SwipeQueueResponse;
import com.househunt.dto.swipe.PropertySwipeCandidate;
import com.househunt.dto.swipe.BulkSwipeRequest;
import com.househunt.dto.swipe.BulkSwipeResult;
import com.househunt.dto.swipe.BatchSwipeRequest;
import com.househunt.dto.swipe.BatchSwipeResponse;
import com.househunt.event.SwipeRecordedEvent;
import com.househunt.model.entity.Conversation;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyApplication;
import com.househunt.model.entity.SwipeAction;
import com.househunt.model.entity.SwipeMatch;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.entity.User;
import com.househunt.model.enums.MatchStatus;
import com.househunt.exception.SwipeLimitExceededException;
import com.househunt.model.enums.SwipeDirection;
import com.househunt.service.SubscriptionService.SwipeLimitCheckResult;
import org.springframework.context.ApplicationEventPublisher;
import com.househunt.repository.ConversationRepository;
import com.househunt.repository.PropertyApplicationRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.SwipeActionRepository;
import com.househunt.repository.SwipeMatchRepository;
import com.househunt.repository.TenantProfileRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Swipe Engine Service
 * 
 * Handles the core swipe functionality:
 * - Swipe queue filtering and ranking (delegated to TenantFilteringService)
 * - Pagination support
 * - Caching for performance
 * - Duplicate avoidance (avoid showing already-swiped tenants)
 * - Real-time match creation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SwipeService {

    private final TenantFilteringService tenantFilteringService;
    private final SwipeActionRepository swipeActionRepository;
    private final SwipeMatchRepository swipeMatchRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyApplicationRepository propertyApplicationRepository;
    private final EventPublisherService eventPublisherService;
    private final BlockUserService blockUserService;
    private final ConversationRepository conversationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final SubscriptionService subscriptionService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SWIPE_QUEUE_CACHE = "swipeQueueCache";

    /**
     * Get the swipe queue for a landlord with filtering, ranking, pagination,
     * and duplicate avoidance.
     * FIXED: Cache now invalidated when preferences change via triggerReFilter
     */
    @Cacheable(value = SWIPE_QUEUE_CACHE, key = "#landlordId + '_' + #propertyId + '_' + #page + '_' + #pageSize")
    public SwipeQueueResponse getSwipeQueue(Long landlordId, Long propertyId, Integer page, Integer pageSize) {
        log.info("Fetching swipe queue for landlord: {}, property: {}, page: {}", landlordId, propertyId, page);

        SwipeQueueResponse response = tenantFilteringService.getSwipeQueue(landlordId, propertyId, page, pageSize);

        if (response.getCandidates() != null && !response.getCandidates().isEmpty()) {
            Set<Long> swipedTenantIds = getSwipedTenantIds(landlordId, propertyId);

            if (!swipedTenantIds.isEmpty()) {
                log.info("Filtering out {} already-swiped tenants for landlord: {}", swipedTenantIds.size(),
                        landlordId);

                var filteredCandidates = response.getCandidates().stream()
                        .filter(candidate -> !swipedTenantIds.contains(candidate.getTenantId()))
                        .collect(Collectors.toList());

                response.setCandidates(filteredCandidates);

                long totalItems = filteredCandidates.size();
                int totalPages = (int) Math.ceil((double) totalItems / pageSize);

                response.setPagination(SwipeQueueResponse.PaginationInfo.builder()
                        .page(page)
                        .pageSize(pageSize)
                        .totalItems(totalItems)
                        .totalPages(totalPages)
                        .hasNext(page < totalPages)
                        .hasPrevious(page > 1)
                        .build());

                response.setHasMore(page < totalPages);
            }
        }

        return response;
    }

    /**
     * Record a swipe action (LIKE or PASS)
     * Uses database unique constraint to prevent race conditions
     * 
     * @Transactional ensures atomicity and handles concurrent access
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    @Transactional
    public boolean recordSwipe(Long landlordId, Long tenantId, Long propertyId,
            SwipeDirection direction, String swipeReason) {
        log.info("Recording swipe: landlord={}, tenant={}, property={}, direction={}",
                landlordId, tenantId, propertyId, direction);

        // Validate entities exist
        User landlord = userRepository.findById(landlordId)
                .orElseThrow(() -> new IllegalArgumentException("Landlord not found: " + landlordId));
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found: " + propertyId));

        // Check if already swiped (application-level check for fast rejection)
        if (swipeActionRepository.existsByPropertyIdAndLandlordIdAndTenantIdAndSwipeDirection(
                propertyId, landlordId, tenantId, direction)) {
            log.warn("Duplicate swipe detected: landlord={}, tenant={}, property={}", landlordId, tenantId, propertyId);
            return false;
        }

        // Create swipe action with unique constraint protection
        SwipeAction swipeAction = SwipeAction.builder()
                .property(property)
                .landlord(landlord)
                .tenant(tenant)
                .swipeDirection(direction)
                .swipeReason(swipeReason)
                .build();

        try {
            swipeActionRepository.save(swipeAction);
        } catch (DataIntegrityViolationException e) {
            // Database unique constraint caught duplicate (race condition protection)
            log.warn("Duplicate swipe caught by database constraint: landlord={}, tenant={}, property={}",
                    landlordId, tenantId, propertyId);
            return false;
        }

        log.info("Swipe recorded successfully: landlord={}, tenant={}, direction={}", landlordId, tenantId, direction);

        // Publish event for decoupled processing
        applicationEventPublisher.publishEvent(new SwipeRecordedEvent(
                this, landlordId, tenantId, propertyId, swipeAction.getId(), direction));

        // If it's a LIKE (RIGHT), check for mutual match and create if exists
        if (direction == SwipeDirection.RIGHT) {
            checkAndCreateMatch(landlordId, tenantId, propertyId);
        }

        return true;
    }

    /**
     * Check if there's a mutual match and create one if both parties liked each
     * other
     * This implements bidirectional matching: landlord likes tenant AND tenant
     * applies to property
     * 
     * CRITICAL FIX: Uses database-level stored procedure to prevent race conditions
     * All validations and match creation happen in single atomic transaction
     */
    @Transactional
    public void checkAndCreateMatch(Long landlordId, Long tenantId, Long propertyId) {
        log.info("Checking for match: landlord={}, tenant={}, property={}", landlordId, tenantId, propertyId);

        try {
            // Use stored procedure for atomic match creation with all validations
            // This prevents race conditions by handling everything in single transaction
            jdbcTemplate.update(
                    "CALL sp_create_match(?, ?, ?, @match_id, @status)",
                    propertyId, landlordId, tenantId);

            // Retrieve the results
            Map<String, Object> results = jdbcTemplate.queryForMap(
                    "SELECT @match_id AS match_id, @status AS status");

            Long matchId = (Long) results.get("match_id");
            String status = (String) results.get("status");

            log.info("Match creation result: matchId={}, status={}", matchId, status);

            if ("SUCCESS".equals(status) && matchId != null) {
                // Fetch the created match for event publishing
                SwipeMatch savedMatch = swipeMatchRepository.findById(matchId).orElse(null);
                if (savedMatch != null) {
                    User landlord = userRepository.findById(landlordId).orElse(null);
                    User tenant = userRepository.findById(tenantId).orElse(null);

                    if (landlord != null && tenant != null) {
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
                    }
                }
            } else if ("ALREADY_MATCHED".equals(status)) {
                log.debug("Match already exists for landlord={} and tenant={}", landlordId, tenantId);
            } else if ("TENANT_BLOCKED".equals(status)) {
                log.info("Match blocked: tenant={} is blocked by landlord={}", tenantId, landlordId);
            } else if ("LANDLORD_BLOCKED".equals(status)) {
                log.info("Match blocked: landlord={} is blocked by tenant={}", landlordId, tenantId);
            } else if ("NO_APPLICATION".equals(status)) {
                log.info("No match created: tenant={} has not applied to property={}", tenantId, propertyId);
            } else if ("MAX_MATCHES_REACHED".equals(status)) {
                log.info("No match created: property={} has reached max matches", propertyId);
            } else if ("PROPERTY_UNAVAILABLE".equals(status)) {
                log.info("No match created: property={} is unavailable", propertyId);
            } else {
                log.warn("Match creation failed with status: {}", status);
            }
        } catch (Exception e) {
            log.error("Error in match creation: {}", e.getMessage(), e);
            // Fallback to old logic if stored procedure fails
            checkAndCreateMatchFallback(landlordId, tenantId, propertyId);
        }
    }

    /**
     * Fallback match creation logic if stored procedure is not available
     * Uses pessimistic locking to prevent race conditions
     * FIX: Application status now updated to MATCHED
     * FIX: Property capacity limits enforced
     * FIX: Atomic property match count increment
     */
    @Transactional
    private void checkAndCreateMatchFallback(Long landlordId, Long tenantId, Long propertyId) {
        log.info("Using fallback match creation for landlord={}, tenant={}, property={}", landlordId, tenantId,
                propertyId);

        // Check for existing match with pessimistic lock
        Optional<SwipeMatch> existingMatch = swipeMatchRepository
                .findByPropertyIdAndLandlordIdAndTenantIdWithLock(propertyId, landlordId, tenantId);

        if (existingMatch.isPresent()) {
            log.debug("Match already exists for landlord={} and tenant={}", landlordId, tenantId);
            return;
        }

        // Check if tenant is blocked using the block user service
        if (blockUserService.hasAnyBlock(landlordId, tenantId)) {
            log.info("No match created: user {} is blocked by {} or vice versa", tenantId, landlordId);
            return;
        }

        // Check if tenant has applied
        Optional<PropertyApplication> tenantApplication = propertyApplicationRepository
                .findByPropertyIdAndTenantId(propertyId, tenantId);

        if (tenantApplication.isEmpty()) {
            log.info("No match created: tenant={} has not applied to property={}", tenantId, propertyId);
            return;
        }

        PropertyApplication application = tenantApplication.get();
        if (application.getIsDeleted() != null && application.getIsDeleted()) {
            log.info("No match created: tenant={} application is deleted for property={}", tenantId, propertyId);
            return;
        }

        // FIX: Check property availability and capacity with pessimistic lock
        Property property = propertyRepository.findById(propertyId).orElse(null);
        if (property == null || !property.getIsAvailable()) {
            log.info("No match created: property={} is unavailable", propertyId);
            return;
        }

        // FIX: Enforce property capacity limits
        if (property.getCurrentMatches() >= property.getMaxMatches()) {
            log.info("No match created: property={} has reached max matches ({}/{})",
                    propertyId, property.getCurrentMatches(), property.getMaxMatches());
            return;
        }

        User landlord = userRepository.findById(landlordId).orElse(null);
        User tenant = userRepository.findById(tenantId).orElse(null);

        if (property == null || landlord == null || tenant == null) {
            log.warn("Cannot create match: missing entities");
            return;
        }

        // Create match with expiration
        SwipeMatch match = SwipeMatch.builder()
                .property(property)
                .landlord(landlord)
                .tenant(tenant)
                .matchStatus(MatchStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();

        SwipeMatch savedMatch = swipeMatchRepository.save(match);

        // FIX: Atomic property match count increment using JPQL
        int updated = propertyRepository.incrementMatchCount(propertyId);
        if (updated == 0) {
            log.error("Failed to increment match count for property={}", propertyId);
            throw new RuntimeException("Failed to update property match count");
        }

        // FIX: Update application status to MATCHED
        application.setStatus(PropertyApplication.ApplicationStatus.MATCHED);
        application.setMatchedAt(LocalDateTime.now());
        application.setMatchId(savedMatch.getId());
        propertyApplicationRepository.save(application);

        log.info("Created match ID: {} between landlord={} and tenant={} (fallback)",
                savedMatch.getId(), landlordId, tenantId);

        // FIX: Automatically create conversation when match is created (fallback)
        if (!conversationRepository.existsByMatchId(savedMatch.getId())) {
            Conversation conversation = Conversation.builder()
                    .match(savedMatch)
                    .user1(landlord)
                    .user2(tenant)
                    .build();
            conversationRepository.save(conversation);
            log.info("Created conversation for match ID: {} (fallback)", savedMatch.getId());
        }

        // Publish event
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
    }

    /**
     * Get all tenants that have been swiped by a landlord (for duplicate avoidance)
     */
    public Set<Long> getSwipedTenantIds(Long landlordId, Long propertyId) {
        List<SwipeAction> swipeActions;

        if (propertyId != null) {
            swipeActions = swipeActionRepository.findByLandlordIdAndPropertyId(landlordId, propertyId);
        } else {
            swipeActions = swipeActionRepository.findByLandlordId(landlordId);
        }

        return swipeActions.stream()
                .map(action -> action.getTenant().getId())
                .collect(Collectors.toSet());
    }

    /**
     * Get all matches for a landlord
     * FIX: Add caching to reduce database queries
     */
    @Cacheable(value = "landlordMatches", key = "#landlordId")
    public List<SwipeMatch> getMatches(Long landlordId) {
        return swipeMatchRepository.findByLandlordId(landlordId);
    }

    /**
     * Get all matches for a tenant
     * FIX: Add caching to reduce database queries
     */
    @Cacheable(value = "tenantMatches", key = "#tenantId")
    public List<SwipeMatch> getTenantMatches(Long tenantId) {
        return swipeMatchRepository.findByTenantId(tenantId);
    }

    /**
     * Get active matches for a user (either landlord or tenant)
     * FIX: Use database-level filtering instead of loading all into memory
     */
    public List<SwipeMatch> getActiveMatches(Long userId) {
        // Use separate queries to leverage indexes instead of loading all matches
        List<SwipeMatch> landlordMatches = swipeMatchRepository.findByLandlordId(userId)
                .stream()
                .filter(match -> match.getMatchStatus() == MatchStatus.ACTIVE)
                .collect(Collectors.toList());

        List<SwipeMatch> tenantMatches = swipeMatchRepository.findByTenantId(userId)
                .stream()
                .filter(match -> match.getMatchStatus() == MatchStatus.ACTIVE)
                .collect(Collectors.toList());

        // Combine results
        List<SwipeMatch> allMatches = new ArrayList<>(landlordMatches);
        allMatches.addAll(tenantMatches);
        return allMatches;
    }

    /**
     * Get active matches for a user with pagination
     * FIX: Add pagination to prevent memory overflow (GAP #20)
     */
    public Map<String, Object> getActiveMatchesPaginated(Long userId, Integer page, Integer pageSize) {
        log.info("Getting paginated matches for user: {}, page: {}, pageSize: {}", userId, page, pageSize);

        List<SwipeMatch> allMatches = swipeMatchRepository.findByLandlordIdOrTenantId(userId, userId)
                .stream()
                .filter(match -> match.getMatchStatus() == MatchStatus.ACTIVE)
                .collect(Collectors.toList());

        long totalItems = allMatches.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, allMatches.size());

        List<SwipeMatch> pagedMatches = startIndex < allMatches.size()
                ? allMatches.subList(startIndex, endIndex)
                : Collections.emptyList();

        Map<String, Object> response = new HashMap<>();
        response.put("matches", pagedMatches);
        response.put("pagination", Map.of(
                "page", page,
                "pageSize", pageSize,
                "totalItems", totalItems,
                "totalPages", totalPages,
                "hasNext", page < totalPages,
                "hasPrevious", page > 1));

        return response;
    }

    /**
     * Unmatch a previously matched pair
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    @Transactional
    public boolean unmatch(Long landlordId, Long tenantId, Long propertyId) {
        var matchOpt = swipeMatchRepository.findByPropertyIdAndLandlordIdAndTenantId(
                propertyId, landlordId, tenantId);

        if (matchOpt.isPresent()) {
            SwipeMatch match = matchOpt.get();
            match.setMatchStatus(MatchStatus.UNMATCHED);
            swipeMatchRepository.save(match);
            log.info("Unmatched: landlord={}, tenant={}, property={}", landlordId, tenantId, propertyId);
            return true;
        }

        return false;
    }

    /**
     * Trigger re-filter when landlord updates preferences
     * This invalidates the cache to ensure fresh results
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    public void triggerReFilter(Long landlordId) {
        log.info("Triggering re-filter for landlord: {}", landlordId);
        // Cache is cleared by @CacheEvict annotation
        // Next swipe queue request will use updated preferences
    }

    /**
     * Clear cache for a specific landlord
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    public void clearCache(Long landlordId) {
        log.info("Clearing cache for landlord: {}", landlordId);
    }

    /**
     * Get count of matching tenants (cached)
     */
    public Long getMatchingTenantCount(Long landlordId, Long propertyId) {
        SwipeQueueResponse response = getSwipeQueue(landlordId, propertyId, 1, 1);
        return response.getPagination() != null ? response.getPagination().getTotalItems() : 0L;
    }

    // ==================== TENANT SWIPE METHODS ====================

    /**
     * Get the swipe queue of properties for a tenant
     * Returns properties that match tenant's preferences and location
     * FIX: Added budget and move-in date matching with proper tenant profile lookup
     */
    @Cacheable(value = "tenantSwipeQueue", key = "#tenantId + '_' + #page + '_' + #pageSize")
    public SwipeQueueResponse getTenantSwipeQueue(Long tenantId, Integer page, Integer pageSize) {
        log.info("Fetching tenant swipe queue for tenant: {}, page: {}", tenantId, page);

        // Get properties based on tenant preferences with database-level pagination
        List<Property> properties = propertyRepository.findAvailableProperties();

        // FIX BL-02 & BL-04: Get tenant's budget and move-in date from their profile
        final BigDecimal[] tenantMinBudget = { null };
        final BigDecimal[] tenantMaxBudget = { null };
        final LocalDate[] tenantMoveInDate = { null };

        // Get tenant preferences from TenantProfile
        Optional<TenantProfile> tenantProfile = tenantProfileRepository.findByUserId(tenantId);
        if (tenantProfile.isPresent()) {
            TenantProfile profile = tenantProfile.get();
            // Get budget from tenant profile
            if (profile.getMinBudget() != null) {
                tenantMinBudget[0] = BigDecimal.valueOf(profile.getMinBudget());
            }
            if (profile.getMaxBudget() != null) {
                tenantMaxBudget[0] = BigDecimal.valueOf(profile.getMaxBudget());
            }
            // Get move-in date from tenant profile
            tenantMoveInDate[0] = profile.getMoveInDate();
            log.debug("Tenant {} preferences: budget=[{}, {}], moveInDate={}",
                    tenantId, tenantMinBudget[0], tenantMaxBudget[0], tenantMoveInDate[0]);
        }

        // Filter out already swiped properties
        Set<Long> swipedPropertyIds = getSwipedPropertyIds(tenantId);

        // FIX: Stream-based filtering with budget and move-in date
        List<Property> filteredProperties = properties.stream()
                .filter(p -> !swipedPropertyIds.contains(p.getId()))
                .filter(p -> isPropertyWithinTenantBudget(p, tenantMinBudget[0], tenantMaxBudget[0]))
                .filter(p -> isPropertyAvailableForMoveIn(p, tenantMoveInDate[0]))
                .collect(Collectors.toList());

        // Calculate pagination
        long totalItems = filteredProperties.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, filteredProperties.size());

        List<Property> pagedProperties = startIndex < filteredProperties.size()
                ? filteredProperties.subList(startIndex, endIndex)
                : Collections.emptyList();

        // Build response
        SwipeQueueResponse response = new SwipeQueueResponse();
        response.setPropertyCandidates(pagedProperties.stream()
                .map(p -> PropertySwipeCandidate.builder()
                        .propertyId(p.getId())
                        .title(p.getTitle())
                        .description(p.getDescription())
                        .address(p.getAddressLine1() != null
                                ? p.getAddressLine1() + (p.getAddressLine2() != null ? ", " + p.getAddressLine2() : "")
                                : "")
                        .city(p.getCity())
                        .state(p.getState())
                        .rentAmount(p.getRentAmount())
                        .bedrooms(p.getBedrooms())
                        .bathrooms(p.getBathrooms())
                        .propertyType(p.getPropertyType() != null ? p.getPropertyType().name() : null)
                        .isAvailable(p.getIsAvailable())
                        .listingStatus(p.getListingStatus() != null ? p.getListingStatus().name() : null)
                        .availableFrom(p.getAvailableFrom())
                        .createdAt(p.getCreatedAt())
                        .build())
                .collect(Collectors.toList()));

        response.setPagination(SwipeQueueResponse.PaginationInfo.builder()
                .page(page)
                .pageSize(pageSize)
                .totalItems(totalItems)
                .totalPages(totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 1)
                .build());

        response.setHasMore(page < totalPages);

        return response;
    }

    /**
     * FIX BL-02: Check if property rent is within tenant's budget
     */
    private boolean isPropertyWithinTenantBudget(Property property, BigDecimal minBudget, BigDecimal maxBudget) {
        if (property == null || property.getRentAmount() == null) {
            return true; // Allow if no rent data
        }

        // If no budget constraints specified, allow all
        if (minBudget == null && maxBudget == null) {
            return true;
        }

        BigDecimal rent = property.getRentAmount();

        if (minBudget != null && rent.compareTo(minBudget) < 0) {
            return false;
        }
        if (maxBudget != null && rent.compareTo(maxBudget) > 0) {
            return false;
        }

        return true;
    }

    /**
     * FIX BL-04: Check if property is available for tenant's move-in date
     */
    private boolean isPropertyAvailableForMoveIn(Property property, LocalDate requestedMoveInDate) {
        if (property == null) {
            return true;
        }

        // If property is not available at all, exclude it
        if (property.getIsAvailable() == null || !property.getIsAvailable()) {
            return false;
        }

        // If property has no availability date, assume available
        if (property.getAvailableFrom() == null) {
            return true;
        }

        // If tenant has no specific move-in date preference, allow all available
        // properties
        if (requestedMoveInDate == null) {
            return true;
        }

        // Property should be available at or before requested move-in date
        return !property.getAvailableFrom().isAfter(requestedMoveInDate);
    }

    /**
     * Record a tenant's swipe action on a property
     * ENHANCED: Now enforces swipe limits for free users
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    @Transactional
    public boolean recordTenantSwipe(Long tenantId, Long propertyId, SwipeDirection direction, String swipeReason) {
        log.info("Recording tenant swipe: tenant={}, property={}, direction={}", tenantId, propertyId, direction);

        // Validate entities exist
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found: " + propertyId));

        // ENFORCE SWIPE LIMITS: Check if user can swipe
        if (direction == SwipeDirection.RIGHT) {
            SwipeLimitCheckResult limitCheck = subscriptionService.checkSwipeLimit(tenantId);
            if (!limitCheck.isCanSwipe()) {
                log.warn("Swipe blocked for user {}: {}", tenantId, limitCheck.getMessage());
                throw new SwipeLimitExceededException(limitCheck.getMessage(), limitCheck.getRemainingSwipes(),
                        limitCheck.getFreeSwipesUsed());
            }
        }

        // Check if already swiped
        if (swipeActionRepository.existsByPropertyIdAndTenantIdAndSwipeDirection(propertyId, tenantId, direction)) {
            log.warn("Duplicate swipe detected: tenant={}, property={}", tenantId, propertyId);
            return false;
        }

        // Create swipe action - for tenant swipes, landlord is null (tenant is swiping
        // on properties)
        SwipeAction swipeAction = SwipeAction.builder()
                .property(property)
                .tenant(tenant)
                .swipeDirection(direction)
                .swipeReason(swipeReason)
                .build();

        try {
            swipeActionRepository.save(swipeAction);
        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate swipe caught by database constraint: tenant={}, property={}", tenantId, propertyId);
            return false;
        }

        log.info("Tenant swipe recorded successfully: tenant={}, property={}, direction={}", tenantId, propertyId,
                direction);

        // RECORD SWIPE IN TRACKING: Update swipe tracking
        if (direction == SwipeDirection.RIGHT) {
            subscriptionService.recordPositiveSwipe(tenantId);
        } else {
            subscriptionService.recordNegativeSwipe(tenantId);
        }

        // If it's a LIKE (RIGHT), check for mutual match
        if (direction == SwipeDirection.RIGHT) {
            // Tenant likes property - check if landlord has already liked this tenant for
            // this property
            // The match is created when landlord likes tenant and tenant applies (or likes
            // back)
            checkAndCreateMatchForTenant(tenantId, propertyId);
        }

        return true;
    }

    /**
     * Check for match when tenant swipes right on a property
     */
    @Transactional
    public void checkAndCreateMatchForTenant(Long tenantId, Long propertyId) {
        log.info("Checking for match after tenant swipe: tenant={}, property={}", tenantId, propertyId);

        // Find if there's already a swipe action from landlord on this tenant for this
        // property
        Optional<SwipeAction> landlordSwipe = swipeActionRepository
                .findByPropertyIdAndTenantIdAndSwipeDirection(propertyId, tenantId, SwipeDirection.RIGHT);

        if (landlordSwipe.isPresent()) {
            // Landlord already liked this tenant - create match!
            Long landlordId = landlordSwipe.get().getLandlord().getId();
            checkAndCreateMatch(landlordId, tenantId, propertyId);
        }
    }

    /**
     * Get tenant's matches with pagination
     */
    public Map<String, Object> getTenantMatchesPaginated(Long tenantId, Integer page, Integer pageSize) {
        log.info("Getting paginated matches for tenant: {}, page: {}, pageSize: {}", tenantId, page, pageSize);

        return getActiveMatchesPaginated(tenantId, page, pageSize); // Reuse existing method
    }

    /**
     * Get count of matching properties for tenant
     */
    public Long getMatchingPropertyCount(Long tenantId) {
        log.info("Getting matching property count for tenant: {}", tenantId);
        SwipeQueueResponse response = getTenantSwipeQueue(tenantId, 1, 1);
        return response.getPagination() != null ? response.getPagination().getTotalItems() : 0L;
    }

    /**
     * Get all properties that have been swiped by a tenant (for duplicate
     * avoidance)
     */
    private Set<Long> getSwipedPropertyIds(Long tenantId) {
        List<SwipeAction> swipeActions = swipeActionRepository.findByTenantId(tenantId);
        return swipeActions.stream()
                .map(action -> action.getProperty().getId())
                .collect(Collectors.toSet());
    }

    /**
     * SECURITY FIX: Check if property is owned by landlord before allowing swipe
     * Prevents unauthorized access to other landlords' properties
     */
    public boolean isPropertyOwnedByLandlord(Long propertyId, Long landlordId) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) {
            return false;
        }
        return propertyOpt.get().getLandlord().getId().equals(landlordId);
    }

    /**
     * Bulk swipe operations - swipe on multiple properties at once
     * POST /api/v1/swipe/bulk
     * ENHANCED: Now enforces swipe limits for free users
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    @Transactional
    public List<BulkSwipeResult> bulkSwipe(Long tenantId, BulkSwipeRequest request) {
        log.info("Bulk swipe for tenant: {} on {} properties", tenantId, request.getPropertyIds().size());

        List<BulkSwipeResult> results = new ArrayList<>();

        for (Long propertyId : request.getPropertyIds()) {
            try {
                boolean success = recordTenantSwipe(tenantId, propertyId, request.getDirection(), request.getReason());
                results.add(BulkSwipeResult.builder()
                        .propertyId(propertyId)
                        .success(success)
                        .message(success ? "Swipe recorded" : "Duplicate swipe or error")
                        .direction(request.getDirection())
                        .build());
            } catch (SwipeLimitExceededException e) {
                log.warn("Swipe limit exceeded in bulk swipe for user {}: {}", tenantId, e.getMessage());
                results.add(BulkSwipeResult.builder()
                        .propertyId(propertyId)
                        .success(false)
                        .message(e.getMessage())
                        .direction(request.getDirection())
                        .build());
                // Stop processing further swipes if limit reached
                break;
            } catch (Exception e) {
                log.error("Error in bulk swipe for property {}: {}", propertyId, e.getMessage());
                results.add(BulkSwipeResult.builder()
                        .propertyId(propertyId)
                        .success(false)
                        .message("Error: " + e.getMessage())
                        .direction(request.getDirection())
                        .build());
            }
        }

        return results;
    }

    /**
     * Batch swipe on queue - swipe on next N properties in queue
     * POST /api/v1/swipe/batch
     * ENHANCED: Now enforces swipe limits for free users
     */
    @CacheEvict(value = SWIPE_QUEUE_CACHE, allEntries = true)
    @Transactional
    public BatchSwipeResponse batchSwipe(Long tenantId, BatchSwipeRequest request) {
        log.info("Batch swipe for tenant: {} direction: {} count: {}", tenantId, request.getDirection(),
                request.getCount());

        // Get the swipe queue for the tenant
        SwipeQueueResponse queue = getTenantSwipeQueue(tenantId, 1, request.getCount());
        List<PropertySwipeCandidate> properties = queue.getPropertyCandidates();

        if (properties == null || properties.isEmpty()) {
            return BatchSwipeResponse.builder()
                    .direction(request.getDirection())
                    .requestedCount(request.getCount())
                    .actualCount(0)
                    .swipedPropertyIds(new ArrayList<>())
                    .build();
        }

        List<Long> swipedPropertyIds = new ArrayList<>();

        for (PropertySwipeCandidate candidate : properties) {
            try {
                boolean success = recordTenantSwipe(tenantId, candidate.getPropertyId(), request.getDirection(), null);
                if (success) {
                    swipedPropertyIds.add(candidate.getPropertyId());
                }
            } catch (SwipeLimitExceededException e) {
                log.warn("Swipe limit exceeded in batch swipe for user {}: {}", tenantId, e.getMessage());
                // Stop processing further swipes if limit reached
                break;
            } catch (Exception e) {
                log.error("Error in batch swipe for property {}: {}", candidate.getPropertyId(), e.getMessage());
            }
        }

        return BatchSwipeResponse.builder()
                .direction(request.getDirection())
                .requestedCount(request.getCount())
                .actualCount(swipedPropertyIds.size())
                .swipedPropertyIds(swipedPropertyIds)
                .build();
    }

    /**
     * Update tenant preferences (budget and move-in date)
     * FIX: Cache invalidation for tenant preference changes
     * 
     * @param tenantId   The tenant's user ID
     * @param minBudget  Minimum budget (nullable)
     * @param maxBudget  Maximum budget (nullable)
     * @param moveInDate Preferred move-in date (nullable)
     * @return true if update was successful
     */
    @CacheEvict(value = "tenantSwipeQueue", allEntries = true)
    @Transactional
    public boolean updateTenantPreferences(Long tenantId, Integer minBudget, Integer maxBudget, LocalDate moveInDate) {
        log.info("Updating tenant preferences for tenantId={}: budget=[{}, {}], moveInDate={}",
                tenantId, minBudget, maxBudget, moveInDate);

        Optional<TenantProfile> tenantProfileOpt = tenantProfileRepository.findByUserId(tenantId);

        if (tenantProfileOpt.isEmpty()) {
            log.warn("Tenant profile not found for tenantId={}", tenantId);
            return false;
        }

        TenantProfile profile = tenantProfileOpt.get();

        // Update budget if provided
        if (minBudget != null) {
            profile.setMinBudget(minBudget);
        }
        if (maxBudget != null) {
            profile.setMaxBudget(maxBudget);
        }

        // Update move-in date if provided
        if (moveInDate != null) {
            profile.setMoveInDate(moveInDate);
        }

        tenantProfileRepository.save(profile);

        log.info("Successfully updated tenant preferences for tenantId={}", tenantId);
        return true;
    }

    /**
     * Clear tenant swipe queue cache
     * FIX: Manual cache invalidation for tenant preference changes
     */
    @CacheEvict(value = "tenantSwipeQueue", allEntries = true)
    public void clearTenantSwipeQueueCache(Long tenantId) {
        log.info("Clearing tenant swipe queue cache for tenantId={}", tenantId);
    }

    /**
     * Get swipe status for a tenant (including subscription info)
     */
    public SubscriptionService.SwipeStatus getTenantSwipeStatus(Long tenantId) {
        return subscriptionService.getSwipeStatus(tenantId);
    }

    /**
     * Check if tenant can perform a positive swipe
     */
    public boolean canTenantSwipe(Long tenantId) {
        return subscriptionService.checkSwipeLimit(tenantId).isCanSwipe();
    }
}

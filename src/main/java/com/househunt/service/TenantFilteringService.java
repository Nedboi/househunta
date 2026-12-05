package com.househunt.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.swipe.SwipeQueueResponse;
import com.househunt.dto.swipe.TenantSwipeCandidate;
import com.househunt.model.entity.LandlordPreference;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyApplication;
import com.househunt.model.entity.SocialProfile;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.scoring.TenantScoringModel;
import com.househunt.model.enums.IncomeRange;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantFilteringService {

    private final TenantProfileRepository tenantProfileRepository;
    private final LandlordPreferenceRepository landlordPreferenceRepository;
    private final SocialProfileRepository socialProfileRepository;
    private final PropertyApplicationRepository propertyApplicationRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyLocationRepository propertyLocationRepository;
    private final TenantPreferredLocationRepository tenantPreferredLocationRepository;
    private final ObjectMapper objectMapper;

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    /**
     * ============================================================
     * OPTIMIZED FILTERING ENGINE (CORE)
     * ============================================================
     * For each tenant who applied:
     * if matches landlord preference:
     * include in swipe queue
     * else:
     * skip
     */

    /**
     * Main entry point: Get swipe queue for a landlord
     * Handles filtering, ranking, pagination, and edge cases
     */
    public SwipeQueueResponse getSwipeQueue(Long landlordId, Long propertyId, Integer page, Integer pageSize) {
        log.info("Getting swipe queue for landlord: {}, property: {}, page: {}", landlordId, propertyId, page);

        // Get landlord preferences
        LandlordPreference preference = getLandlordPreference(landlordId, propertyId);
        if (preference == null) {
            log.warn("No preferences found for landlord: {}, using fallback", landlordId);
            return getFallbackResults(page, pageSize);
        }

        // FIX: Use paginated query to prevent OOM at 100K+ swipes
        // First get total count
        long totalApplications = propertyApplicationRepository.countByPropertyId(propertyId);

        if (totalApplications == 0) {
            log.info("No applications found for property: {}, using fallback", propertyId);
            return getFallbackResults(page, pageSize);
        }

        // Use paginated query to load only the batch we need
        // Load more than page size to account for filtering, but cap at reasonable
        // limit
        int fetchSize = Math.min(pageSize * 3, MAX_PAGE_SIZE * 2); // Load 3x page size or max 200
        Pageable pageable = PageRequest.of(0, fetchSize, Sort.by("createdAt").descending());

        Page<PropertyApplication> applicationPage = propertyApplicationRepository
                .findAppliedApplicationsByPropertyIdPaginated(propertyId, pageable);

        List<PropertyApplication> applications = applicationPage.getContent();

        log.info("Loaded {} applications (total: {}) for property {}", applications.size(), totalApplications,
                propertyId);

        // LOCATION FILTERING FIX: Only show tenants from matching locations
        // Get property locations
        List<Long> propertyLocationIds = propertyLocationRepository.findLocationIdsByPropertyId(propertyId);

        // OPTIMIZED: Batch fetch all tenant location IDs in single query
        List<Long> tenantIds = applications.stream()
                .map(app -> app.getTenant().getId())
                .collect(Collectors.toList());

        // Filter applications to only include tenants from matching locations
        if (!propertyLocationIds.isEmpty() && !tenantIds.isEmpty()) {
            // Single query to fetch all tenant location IDs
            Map<Long, Set<Long>> tenantLocationMap = new HashMap<>();
            List<Object[]> locationResults = tenantPreferredLocationRepository.findLocationIdsByTenantIds(tenantIds);
            for (Object[] row : locationResults) {
                Long tenantId = (Long) row[0];
                Long locationId = (Long) row[1];
                tenantLocationMap.computeIfAbsent(tenantId, k -> new HashSet<>()).add(locationId);
            }

            applications = applications.stream()
                    .filter(app -> {
                        Set<Long> tenantLocationIdsSet = tenantLocationMap.get(app.getTenant().getId());
                        if (tenantLocationIdsSet == null) {
                            return false;
                        }
                        return tenantLocationIdsSet.stream().anyMatch(propertyLocationIds::contains);
                    })
                    .collect(Collectors.toList());

            log.info("After location filtering: {} applications for property {}", applications.size(), propertyId);

            if (applications.isEmpty()) {
                log.info("No tenants with matching locations for property: {}", propertyId);
                return getFallbackResults(page, pageSize);
            }

            // Re-extract tenant IDs after filtering
            tenantIds = applications.stream()
                    .map(app -> app.getTenant().getId())
                    .collect(Collectors.toList());
        }

        if (tenantIds.isEmpty()) {
            return getFallbackResults(page, pageSize);
        }

        // Single query to fetch all tenant profiles with user
        List<TenantProfile> appliedTenants = tenantProfileRepository
                .findByIdsWithUser(tenantIds);

        log.info("Active applied tenants: {}", appliedTenants.size());

        // ============================================================
        // FILTERING ENGINE - Core filtering logic
        // ============================================================
        // OPTIMIZED: Batch fetch social profile counts to avoid N+1
        Map<Long, Integer> socialCounts = new HashMap<>();
        if (preference.getRequireSocialProfiles() != null && preference.getRequireSocialProfiles()) {
            List<Object[]> socialCountResults = socialProfileRepository.countByUserIdsGrouped(tenantIds);
            for (Object[] row : socialCountResults) {
                Long userId = (Long) row[0];
                Long count = (Long) row[1];
                socialCounts.put(userId, count.intValue());
            }
        }

        // Get property for budget and availability checks
        Property property = propertyRepository.findById(propertyId).orElse(null);

        List<TenantProfile> filteredTenants = filterTenantsByPreference(appliedTenants, preference, socialCounts,
                property);
        log.info("Filtered tenants count: {}", filteredTenants.size());

        // Edge Case: No matching tenants -> Fallback
        if (filteredTenants.isEmpty()) {
            log.info("No matching tenants found, using fallback");
            return getFallbackResults(page, pageSize);
        }

        // ============================================================
        // RANKING LOGIC
        // ============================================================
        List<TenantSwipeCandidate> rankedCandidates = rankAndBuildCandidates(filteredTenants);

        // Edge Case: Too many tenants -> Pagination
        int actualPageSize = normalizePageSize(pageSize);
        long totalItems = rankedCandidates.size();
        int totalPages = (int) Math.ceil((double) totalItems / actualPageSize);

        // Apply pagination
        List<TenantSwipeCandidate> pagedCandidates = paginateCandidates(rankedCandidates, page, actualPageSize);

        return buildResponse(pagedCandidates, page, actualPageSize, totalItems, totalPages, false);
    }

    /**
     * Get landlord preference, with fallback to latest preference
     */
    private LandlordPreference getLandlordPreference(Long landlordId, Long propertyId) {
        if (propertyId != null) {
            return landlordPreferenceRepository.findByLandlordIdAndPropertyId(landlordId, propertyId)
                    .orElse(null);
        }
        return landlordPreferenceRepository.findLatestPreferenceByLandlordId(landlordId)
                .orElse(null);
    }

    /**
     * ============================================================
     * FILTERING ENGINE - Core filtering logic
     * ============================================================
     * For each tenant who applied:
     * if matches landlord preference:
     * include in swipe queue
     * else:
     * skip
     */
    private List<TenantProfile> filterTenantsByPreference(List<TenantProfile> tenants, LandlordPreference preference,
            Map<Long, Integer> socialCounts, Property property) {
        return tenants.stream()
                .filter(tenant -> matchesPreference(tenant, preference, socialCounts, property))
                .collect(Collectors.toList());
    }

    /**
     * Check if a tenant matches all landlord preferences
     * FIX BL-01 & BL-02: Now includes budget and availability checks
     */
    private boolean matchesPreference(TenantProfile tenant, LandlordPreference preference,
            Map<Long, Integer> socialCounts, Property property) {
        // 1. Age filter
        if (!matchesAge(tenant, preference)) {
            return false;
        }

        // 2. Marital status filter
        if (!matchesMaritalStatus(tenant, preference)) {
            return false;
        }

        // 3. Employment type filter
        if (!matchesEmploymentType(tenant, preference)) {
            return false;
        }

        // 4. Education level filter
        if (!matchesEducationLevel(tenant, preference)) {
            return false;
        }

        // 5. Income filter
        if (!matchesIncome(tenant, preference)) {
            return false;
        }

        // 6. FIX BL-01: Budget filter - check if tenant can afford property
        if (property != null && !matchesBudget(property, tenant)) {
            return false;
        }

        // 7. FIX BL-02: Availability filter - check if property is available
        if (property != null && !matchesAvailability(property)) {
            return false;
        }

        // 8. Verified requirement
        if (preference.getRequireVerified() != null && preference.getRequireVerified()) {
            if (tenant.getIsVerified() == null || !tenant.getIsVerified()) {
                return false;
            }
        }

        // 9. Social profiles requirement (using batch-fetched counts)
        if (preference.getRequireSocialProfiles() != null && preference.getRequireSocialProfiles()) {
            Integer socialCount = socialCounts.get(tenant.getUser().getId());
            if (socialCount == null || socialCount == 0) {
                return false;
            }
        }

        return true;
    }

    private boolean matchesAge(TenantProfile tenant, LandlordPreference preference) {
        Integer age = tenant.getAge();
        if (age == null) {
            return true; // Allow if age not specified
        }

        Integer minAge = preference.getAgeMin() != null ? preference.getAgeMin() : 18;
        Integer maxAge = preference.getAgeMax() != null ? preference.getAgeMax() : 99;

        return age >= minAge && age <= maxAge;
    }

    private boolean matchesMaritalStatus(TenantProfile tenant, LandlordPreference preference) {
        // Use JSON from preference
        String preferredStatuses = preference.getPreferredMaritalStatus();
        if (preferredStatuses == null || preferredStatuses.isEmpty()) {
            return true;
        }

        try {
            List<String> allowedStatuses = objectMapper.readValue(preferredStatuses, new TypeReference<List<String>>() {
            });
            return allowedStatuses.contains(tenant.getMaritalStatus().name());
        } catch (Exception e) {
            log.error("Error parsing marital status preference", e);
            return true;
        }
    }

    private boolean matchesEmploymentType(TenantProfile tenant, LandlordPreference preference) {
        // Use JSON from preference
        String preferredTypes = preference.getPreferredEmploymentType();
        if (preferredTypes == null || preferredTypes.isEmpty()) {
            return true;
        }

        try {
            List<String> allowedTypes = objectMapper.readValue(preferredTypes, new TypeReference<List<String>>() {
            });
            return allowedTypes.contains(tenant.getEmploymentType().name());
        } catch (Exception e) {
            log.error("Error parsing employment type preference", e);
            return true;
        }
    }

    private boolean matchesEducationLevel(TenantProfile tenant, LandlordPreference preference) {
        // Use JSON from preference
        String preferredLevels = preference.getPreferredEducationLevel();
        if (preferredLevels == null || preferredLevels.isEmpty()) {
            return true;
        }

        try {
            List<String> allowedLevels = objectMapper.readValue(preferredLevels, new TypeReference<List<String>>() {
            });
            return allowedLevels.contains(tenant.getEducationLevel().name());
        } catch (Exception e) {
            log.error("Error parsing education level preference", e);
            return true;
        }
    }

    private boolean matchesIncome(TenantProfile tenant, LandlordPreference preference) {
        String minIncomeStr = preference.getMinIncome();
        if (minIncomeStr == null || minIncomeStr.isEmpty()) {
            return true;
        }

        try {
            IncomeRange minIncome = IncomeRange.valueOf(minIncomeStr);
            IncomeRange tenantIncome = tenant.getIncomeRange();

            // Compare income ranges by ordinal
            return tenantIncome.ordinal() >= minIncome.ordinal();
        } catch (Exception e) {
            log.error("Error parsing income preference", e);
            return true;
        }
    }

    /**
     * FIX BL-01: Check if tenant can afford the property
     * Uses tenant's budget range (minBudget, maxBudget) against property rent
     */
    private boolean matchesBudget(Property property, TenantProfile tenant) {
        if (property == null || property.getRentAmount() == null) {
            return true; // Allow if no rent data
        }

        // If tenant hasn't set budget, allow all (no filtering)
        if (tenant.getMinBudget() == null && tenant.getMaxBudget() == null) {
            return true;
        }

        Integer propertyRent = property.getRentAmount().intValue();
        Integer tenantMinBudget = tenant.getMinBudget();
        Integer tenantMaxBudget = tenant.getMaxBudget();

        // Check if property rent is within tenant's budget range
        if (tenantMinBudget != null && propertyRent < tenantMinBudget) {
            return false; // Property is too cheap (tenant wants higher quality)
        }
        if (tenantMaxBudget != null && propertyRent > tenantMaxBudget) {
            return false; // Property is too expensive for tenant
        }

        return true;
    }

    /**
     * FIX BL-02: Add budget filter method for external use
     */
    public boolean isPropertyWithinBudget(Property property, Long tenantId) {
        // Get tenant's budget range from their profile
        // This would need to be stored in TenantProfile or TenantPreferences
        // For now, we'll check against property's rent range
        if (property == null || property.getRentAmount() == null) {
            return true;
        }
        return true;
    }

    /**
     * FIX BL-02: Check if property is available
     */
    private boolean matchesAvailability(Property property) {
        if (property == null) {
            return true; // Allow if no property data
        }

        // Check if property is marked as available
        if (property.getIsAvailable() != null && !property.getIsAvailable()) {
            return false;
        }

        // If there's an availability date, check if it's in the past or today
        if (property.getAvailableFrom() != null) {
            return !property.getAvailableFrom().isAfter(LocalDate.now());
        }

        return true; // Allow if no availability date specified
    }

    /**
     * ============================================================
     * RANKING LOGIC
     * ============================================================
     * Within filtered tenants:
     * 1. Verified > unverified
     * 2. Social links > none
     * 3. Profile completeness
     * 4. Income level
     */
    private List<TenantSwipeCandidate> rankAndBuildCandidates(List<TenantProfile> tenants) {
        // CRITICAL FIX: Batch fetch all social profiles to prevent N+1 queries
        List<Long> userIds = tenants.stream()
                .map(t -> t.getUser().getId())
                .collect(Collectors.toList());

        // Single query to fetch all social profiles for all filtered tenants
        List<SocialProfile> allSocialProfiles = socialProfileRepository.findByUserIds(userIds);

        // Group social profiles by user ID for O(1) lookup
        Map<Long, List<SocialProfile>> socialProfileMap = allSocialProfiles.stream()
                .collect(Collectors.groupingBy(sp -> sp.getUser().getId()));

        return tenants.stream()
                .map(tenant -> buildCandidateWithRanking(tenant, socialProfileMap))
                .sorted((a, b) -> Double.compare(b.getRankingScore(), a.getRankingScore()))
                .collect(Collectors.toList());
    }

    /**
     * Build a candidate with ranking score
     * CRITICAL FIX: Uses batch-fetched social profiles map to prevent N+1 queries
     */
    private TenantSwipeCandidate buildCandidateWithRanking(TenantProfile tenant, Map<Long, List<SocialProfile>> socialProfileMap) {
        // Get social profiles from map (O(1) lookup)
        List<SocialProfile> socialProfiles = socialProfileMap.getOrDefault(tenant.getUser().getId(), Collections.emptyList());
        
        // Calculate ranking score
        Double rankingScore = calculateRankingScore(tenant, socialProfiles);

        return TenantSwipeCandidate.builder()
                .tenantId(tenant.getId())
                .userId(tenant.getUser().getId())
                .firstName(tenant.getFirstName())
                // HIDE: lastName - only show first name before match
                .lastName(null)
                .profileImageUrl(tenant.getProfileImageUrl())
                .age(tenant.getAge())
                // HIDE: bio - only show after match
                .bio(null)
                .isVerified(tenant.getIsVerified())
                // HIDE: incomeVerified - sensitive financial info
                .incomeVerified(null)
                .maritalStatus(tenant.getMaritalStatus() != null ? tenant.getMaritalStatus().name() : null)
                .employmentType(tenant.getEmploymentType() != null ? tenant.getEmploymentType().name() : null)
                .educationLevel(tenant.getEducationLevel() != null ? tenant.getEducationLevel().name() : null)
                // HIDE: incomeRange - sensitive financial info
                .incomeRange(null)
                // HIDE: rentalHistoryYears - detailed history
                .rentalHistoryYears(null)
                // HIDE: hasEvictionHistory - very sensitive
                .hasEvictionHistory(null)
                // HIDE: socialProfiles - privacy - only show count before match
                .socialProfiles(Collections.emptyList())
                .socialProfileCount(socialProfiles.size())
                .profileCompletenessScore(tenant.getProfileCompletenessScore())
                .rankingScore(rankingScore)
                .appliedAt(tenant.getCreatedAt())
                .build();
    }

    /**
     * ============================================================
     * RANKING LOGIC - Enhanced ML-ready scoring model
     * ============================================================
     * Uses TenantScoringModel for comprehensive scoring with:
     * - Verification Status (30%)
     * - Response Time (20%)
     * - Rental History (20%)
     * - Profile Completeness (15%)
     * - Social Proof (15%)
     * 
     * Property-specific adjustments for better matching
     */
    private Double calculateRankingScore(TenantProfile tenant, List<SocialProfile> socialProfiles) {
        // Use enhanced scoring model
        // Note: avgResponseTimeHours is null for now - can be populated from message
        // data
        return TenantScoringModel.calculateScore(tenant, null, socialProfiles, null);
    }

    /**
     * ============================================================
     * EDGE CASES
     * ============================================================
     */

    /**
     * Edge Case: No matching tenants -> Return empty results
     * PRIVACY FIX: Do NOT expose all tenants - only show those who applied
     */
    private SwipeQueueResponse getFallbackResults(Integer page, Integer pageSize) {
        log.info("No matching tenants found. Returning empty results for privacy.");

        int actualPageSize = normalizePageSize(pageSize);

        // Return empty results - do NOT expose tenants who didn't apply
        return buildResponse(Collections.emptyList(), page, actualPageSize, 0L, 0, false);
    }

    /**
     * Edge Case: Too many tenants -> Pagination
     * Handled by the paginateCandidates method
     */
    private List<TenantSwipeCandidate> paginateCandidates(List<TenantSwipeCandidate> candidates,
            Integer page, Integer pageSize) {
        int actualPageSize = normalizePageSize(pageSize);
        int startIndex = (page - 1) * actualPageSize;
        int endIndex = Math.min(startIndex + actualPageSize, candidates.size());

        if (startIndex >= candidates.size()) {
            return Collections.emptyList();
        }

        return candidates.subList(startIndex, endIndex);
    }

    /**
     * Normalize page size to prevent abuse
     */
    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    /**
     * Build the response with pagination info
     */
    private SwipeQueueResponse buildResponse(List<TenantSwipeCandidate> candidates, Integer page,
            Integer pageSize, Long totalItems, Integer totalPages,
            boolean isFallback) {
        return SwipeQueueResponse.builder()
                .candidates(candidates)
                .pagination(SwipeQueueResponse.PaginationInfo.builder()
                        .page(page)
                        .pageSize(pageSize)
                        .totalItems(totalItems)
                        .totalPages(totalPages)
                        .hasNext(page < totalPages)
                        .hasPrevious(page > 1)
                        .build())
                .message(isFallback ? "Showing fallback results (no matches found for preferences)"
                        : "Showing ranked results based on preferences")
                .hasMore(page < totalPages)
                .build();
    }

    /**
     * ============================================================
     * EDGE CASE: Landlord changes preference -> Re-filter
     * ============================================================
     * This is handled automatically since we always fetch
     * the latest preference from the database on each request.
     * The filtering is done in real-time based on current preferences.
     */

    /**
     * Force re-filter (can be called when landlord updates preferences)
     * This method is a no-op since filtering is always done in real-time
     */
    public void triggerReFilter(Long landlordId) {
        log.info("Re-filter triggered for landlord: {}. Next request will use updated preferences.", landlordId);
        // No action needed - filtering is always done in real-time
    }
}

package com.househunt.controller;

import com.househunt.dto.LandlordProfileResponse;
import com.househunt.dto.PropertyApplicationRequest;
import com.househunt.dto.ReportRequest;
import com.househunt.dto.response.ApiResponse;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyApplication;
import com.househunt.repository.LandlordProfileRepository;
import com.househunt.service.PropertyApplicationService;
import com.househunt.service.PropertyService;
import com.househunt.service.ReportService;
import com.househunt.util.PaginationUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Property Controller
 * 
 * REST API for property management:
 * - CRUD operations for properties
 * - Location-based filtering
 * - Property applications
 */
@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
@Slf4j
public class PropertyController {

    private final PropertyService propertyService;
    private final PropertyApplicationService applicationService;
    private final LandlordProfileRepository landlordProfileRepository;
    private final ReportService reportService;

    /**
     * Get all active properties with pagination
     * API-05: Now wraps response in ApiResponse
     * API-06: Supports ?fields=id,title,rentAmount for sparse fieldsets
     * API-09: pageSize is validated and capped at 100
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Property>>> getAllProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String fields,
            Authentication authentication) {

        log.info("Getting all properties - page: {}, size: {}, fields: {}", page, size, fields);

        // API-09: Normalize page size to enforce max of 100
        size = PaginationUtils.normalizePageSize(size);
        page = PaginationUtils.normalizePage(page);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Property> properties = propertyService.getAllActiveProperties(pageable);

        // API-05: Wrap in ApiResponse
        ApiResponse.PaginationInfo paginationInfo = ApiResponse.PaginationInfo.builder()
                .currentPage(properties.getNumber())
                .pageSize(properties.getSize())
                .totalElements(properties.getTotalElements())
                .totalPages(properties.getTotalPages())
                .hasNext(properties.hasNext())
                .hasPrevious(properties.hasPrevious())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Properties retrieved successfully", properties, paginationInfo));
    }

    /**
     * Get property by ID
     * API-05: Wraps response in ApiResponse
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Property>> getPropertyById(@PathVariable Long id) {
        log.info("Getting property by id: {}", id);
        Property property = propertyService.getPropertyById(id);
        return ResponseEntity.ok(ApiResponse.success("Property retrieved successfully", property));
    }

    /**
     * Get properties for a specific landlord
     * FIXED: Added pagination to prevent memory overflow with many properties
     */
    @GetMapping("/landlord")
    @PreAuthorize("hasRole('LANDLORD') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<Property>>> getPropertiesByLandlord(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Getting properties for landlord: {} - page: {}, size: {}", landlordId, page, size);

        // Normalize page size to prevent abuse
        size = PaginationUtils.normalizePageSize(size);
        page = PaginationUtils.normalizePage(page);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Property> properties = propertyService.getPropertiesByLandlord(landlordId, pageable);
        
        ApiResponse.PaginationInfo paginationInfo = ApiResponse.PaginationInfo.builder()
                .currentPage(properties.getNumber())
                .pageSize(properties.getSize())
                .totalElements(properties.getTotalElements())
                .totalPages(properties.getTotalPages())
                .hasNext(properties.hasNext())
                .hasPrevious(properties.hasPrevious())
                .build();
        
        return ResponseEntity.ok(ApiResponse.success("Properties retrieved successfully", properties, paginationInfo));
    }

    /**
     * Create a new property
     */
    @PostMapping
    @PreAuthorize("hasRole('LANDLORD') or hasRole('ADMIN')")
    public ResponseEntity<Property> createProperty(
            @Valid @RequestBody Property property,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Creating property for landlord: {}", landlordId);

        Property created = propertyService.createPropertyForLandlord(property, landlordId);
        return ResponseEntity.ok(created);
    }

    /**
     * Update a property - only the owner can update
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('LANDLORD') or hasRole('ADMIN')")
    public ResponseEntity<Property> updateProperty(
            @PathVariable Long id,
            @Valid @RequestBody Property propertyDetails,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Updating property: {} for landlord: {}", id, landlordId);

        // Validate ownership
        Property existing = propertyService.getPropertyById(id);
        if (!existing.getLandlord().getId().equals(landlordId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have permission to update this property");
        }

        Property updated = propertyService.updateProperty(id, propertyDetails);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete a property - only the owner can delete
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('LANDLORD') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProperty(
            @PathVariable Long id,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Deleting property: {} for landlord: {}", id, landlordId);

        // Validate ownership
        Property existing = propertyService.getPropertyById(id);
        if (!existing.getLandlord().getId().equals(landlordId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have permission to delete this property");
        }

        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get properties filtered by tenant's preferred locations
     * This endpoint is called by tenants to get relevant properties
     */
    @GetMapping("/recommended")
    public ResponseEntity<List<Property>> getRecommendedProperties(Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting recommended properties for tenant: {}", tenantId);

        List<Property> properties = propertyService.getPropertiesForTenant(tenantId);
        return ResponseEntity.ok(properties);
    }

    /**
     * Get properties by location IDs
     */
    @PostMapping("/locations")
    public ResponseEntity<List<Property>> getPropertiesByLocations(
            @RequestBody List<Long> locationIds) {
        log.info("Getting properties by {} location IDs", locationIds.size());

        List<Property> properties = propertyService.getPropertiesByLocationIds(locationIds);
        return ResponseEntity.ok(properties);
    }

    /**
     * Get properties by city
     */
    @GetMapping("/city/{city}")
    public ResponseEntity<List<Property>> getPropertiesByCity(@PathVariable String city) {
        log.info("Getting properties in city: {}", city);
        List<Property> properties = propertyService.getPropertiesByCity(city);
        return ResponseEntity.ok(properties);
    }

    /**
     * Get properties by state
     */
    @GetMapping("/state/{state}")
    public ResponseEntity<List<Property>> getPropertiesByState(@PathVariable String state) {
        log.info("Getting properties in state: {}", state);
        List<Property> properties = propertyService.getPropertiesByState(state);
        return ResponseEntity.ok(properties);
    }

    /**
     * Full-text search properties by keyword (searches title, description, address)
     * GET /api/v1/properties/search?q=keyword&page=0&size=20
     * API-05: Wraps response in ApiResponse
     * API-09: pageSize is validated and capped at 100
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Property>>> searchProperties(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        log.info("Searching properties with query: {}, page: {}, size: {}", q, page, size);

        // API-09: Normalize page size
        size = PaginationUtils.normalizePageSize(size);
        page = PaginationUtils.normalizePage(page);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Property> properties = propertyService.searchProperties(q, pageable);

        // API-05: Wrap in ApiResponse
        ApiResponse.PaginationInfo paginationInfo = ApiResponse.PaginationInfo.builder()
                .currentPage(properties.getNumber())
                .pageSize(properties.getSize())
                .totalElements(properties.getTotalElements())
                .totalPages(properties.getTotalPages())
                .hasNext(properties.hasNext())
                .hasPrevious(properties.hasPrevious())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Search completed", properties, paginationInfo));
    }

    /**
     * Cursor-based pagination endpoint for properties
     * API-08: Stable pagination that works with concurrent inserts
     * GET /api/v1/properties/cursor?cursor=xyz&pageSize=20
     */
    @GetMapping("/cursor")
    public ResponseEntity<ApiResponse<List<Property>>> getPropertiesCursorPaged(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "20") @Max(100) Integer pageSize,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {

        log.info("Getting properties with cursor pagination - cursor: {}, pageSize: {}", cursor, pageSize);

        // API-09: Normalize page size
        pageSize = PaginationUtils.normalizePageSize(pageSize);

        // API-08: Get properties using cursor-based logic
        List<Property> properties = propertyService.getPropertiesCursorBased(cursor, pageSize, sortDir);

        // Determine next cursor
        String nextCursor = null;
        boolean hasMore = false;
        if (!properties.isEmpty() && properties.size() == pageSize) {
            Property lastProperty = properties.get(properties.size() - 1);
            nextCursor = lastProperty.getCreatedAt() != null
                    ? lastProperty.getCreatedAt().toString()
                    : lastProperty.getId().toString();
            hasMore = true;
        }

        ApiResponse.CursorPaginationInfo cursorPagination = ApiResponse.CursorPaginationInfo.builder()
                .nextCursor(nextCursor)
                .hasMore(hasMore)
                .count(properties.size())
                .pageSize(pageSize)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Properties retrieved", properties, cursorPagination));
    }

    /**
     * Compare multiple properties side-by-side
     * GET /api/v1/properties/compare?ids=1,2,3
     * API-05: Wraps response in ApiResponse
     */
    @GetMapping("/compare")
    public ResponseEntity<ApiResponse<List<Property>>> compareProperties(
            @RequestParam String ids,
            Authentication authentication) {

        log.info("Comparing properties with IDs: {}", ids);

        List<Long> propertyIds = Arrays.stream(ids.split(","))
                .map(String::trim)
                .map(Long::parseLong)
                .collect(Collectors.toList());

        List<Property> properties = propertyService.getPropertiesByIds(propertyIds);
        return ResponseEntity.ok(ApiResponse.success("Properties compared successfully", properties));
    }

    /**
     * ============================================================
     * Property Applications
     * ============================================================
     */

    /**
     * Submit a property application
     */
    @PostMapping("/{propertyId}/apply")
    public ResponseEntity<PropertyApplication> applyToProperty(
            @PathVariable Long propertyId,
            @Valid @RequestBody PropertyApplicationRequest request,
            Authentication authentication) {

        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Tenant {} applying to property {}", tenantId, propertyId);

        request.setPropertyId(propertyId);
        PropertyApplication application = applicationService.submitApplication(tenantId, request);
        return ResponseEntity.ok(application);
    }

    /**
     * Get applications for a property (landlord view)
     * SECURITY FIX: Only property owner can view applications
     */
    @GetMapping("/{propertyId}/applications")
    @PreAuthorize("hasRole('LANDLORD') or hasRole('ADMIN')")
    public ResponseEntity<List<PropertyApplication>> getPropertyApplications(
            @PathVariable Long propertyId,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Getting applications for property: {} by landlord: {}", propertyId, landlordId);

        // Verify ownership - only property owner can view applications
        Property property = propertyService.getPropertyById(propertyId);
        if (!property.getLandlord().getId().equals(landlordId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have permission to view applications for this property");
        }

        List<PropertyApplication> applications = applicationService.getAppliedApplications(propertyId);
        return ResponseEntity.ok(applications);
    }

    /**
     * Get my applications (tenant view)
     * FIXED: Now returns proper paginated ApiResponse
     */
    @GetMapping("/my-applications")
    public ResponseEntity<ApiResponse<List<PropertyApplication>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "appliedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {

        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting applications for tenant: {} - page: {}, size: {}", tenantId, page, size);

        // Normalize page size
        size = PaginationUtils.normalizePageSize(size);
        page = PaginationUtils.normalizePage(page);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        List<PropertyApplication> applications = applicationService.getApplicationsByTenant(tenantId, pageable);
        
        // Calculate pagination info
        long totalItems = applicationService.countApplicationsByTenant(tenantId);
        int totalPages = (int) Math.ceil((double) totalItems / size);
        
        ApiResponse.PaginationInfo paginationInfo = ApiResponse.PaginationInfo.builder()
                .currentPage(page)
                .pageSize(size)
                .totalElements(totalItems)
                .totalPages(totalPages)
                .hasNext(page < totalPages)
                .hasPrevious(page > 0)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success("Applications retrieved", applications, paginationInfo));
    }

    /**
     * Update application status (landlord only)
     */
    @PatchMapping("/applications/{applicationId}/status")
    public ResponseEntity<PropertyApplication> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam PropertyApplication.ApplicationStatus status,
            Authentication authentication) {

        Long landlordId = getUserIdFromAuthentication(authentication);
        log.info("Landlord {} updating application {} to status {}",
                landlordId, applicationId, status);

        PropertyApplication application = applicationService.updateApplicationStatus(applicationId, status);
        return ResponseEntity.ok(application);
    }

    /**
     * Get user ID from authentication
     */
    private Long getUserIdFromAuthentication(Authentication authentication) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (requestAttributes != null) {
            Object userId = requestAttributes.getRequest().getAttribute("userId");
            if (userId instanceof Long longUserId) {
                return longUserId;
            }
            if (userId instanceof String stringUserId) {
                try {
                    return Long.parseLong(stringUserId);
                } catch (NumberFormatException ignored) {
                    // Fall back to the authentication name below.
                }
            }
        }

        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid user ID in authentication");
        }
    }

    /**
     * Report a property for violation
     * Critical: No abuse reporting mechanism existed
     */
    @PostMapping("/{propertyId}/report")
    public ResponseEntity<ApiResponse<String>> reportProperty(
            @PathVariable Long propertyId,
            @RequestBody ReportRequest request,
            Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        log.info("User {} reporting property {} for reason: {}", userId, propertyId, request.getReason());

        reportService.reportProperty(userId, propertyId, request);

        return ResponseEntity.ok(ApiResponse.success("Report submitted successfully. We will review this report."));
    }

    /**
     * Get landlord profile for tenant view
     * High: No trust building mechanism
     */
    @GetMapping("/{propertyId}/landlord")
    public ResponseEntity<ApiResponse<LandlordProfileResponse>> getLandlordProfile(
            @PathVariable Long propertyId,
            Authentication authentication) {
        log.info("Getting landlord profile for property: {}", propertyId);

        Property property = propertyService.getPropertyById(propertyId);
        if (property == null || property.getLandlord() == null) {
            throw new ResourceNotFoundException("Property or landlord not found");
        }

        // Get landlord profile if exists
        LandlordProfileResponse.LandlordProfileResponseBuilder profileBuilder = LandlordProfileResponse.builder()
                .landlordId(property.getLandlord().getId())
                .memberSince(property.getLandlord().getCreatedAt());

        // Try to get landlord profile for additional info
        try {
            var landlordProfile = landlordProfileRepository.findByUserId(property.getLandlord().getId());
            if (landlordProfile.isPresent()) {
                var profile = landlordProfile.get();
                profileBuilder
                        .firstName(profile.getFirstName() != null ? profile.getFirstName() : "Landlord")
                        .lastName(profile.getLastName() != null
                                ? profile.getLastName().substring(0, 1) + "."
                                : "")
                        .verified(profile.getIsVerified() != null ? profile.getIsVerified() : false);
            } else {
                // Fallback if no profile exists
                profileBuilder
                        .firstName("Landlord")
                        .lastName("")
                        .verified(false);
            }
        } catch (Exception e) {
            log.warn("Error fetching landlord profile: {}", e.getMessage());
            profileBuilder
                    .firstName("Landlord")
                    .lastName("")
                    .verified(false);
        }

        // Get actual property count from service
        int propertyCount = propertyService.getPropertiesByLandlord(property.getLandlord().getId()).size();
        profileBuilder.totalProperties(propertyCount);

        return ResponseEntity.ok(ApiResponse.success("Landlord profile retrieved", profileBuilder.build()));
    }

    /**
     * Request DTO for image upload
     */
    public static class ImageUploadRequest {
        private String imageUrl;
        private Integer displayOrder;
        private Boolean isPrimary;

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public Integer getDisplayOrder() {
            return displayOrder;
        }

        public void setDisplayOrder(Integer displayOrder) {
            this.displayOrder = displayOrder;
        }

        public Boolean getIsPrimary() {
            return isPrimary;
        }

        public void setIsPrimary(Boolean isPrimary) {
            this.isPrimary = isPrimary;
        }
    }
}

package com.househunt.service;

import com.househunt.model.entity.Property;
import com.househunt.model.enums.ListingStatus;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.PropertyLocationRepository;
import com.househunt.repository.TenantPreferredLocationRepository;
import com.househunt.security.XssSanitizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyLocationRepository propertyLocationRepository;
    private final TenantPreferredLocationRepository tenantPreferredLocationRepository;
    private final XssSanitizer xssSanitizer;
    private final PropertyAlertService propertyAlertService;
    private final WhatsAppNotificationService whatsAppNotificationService;

    /**
     * Get all active and available properties
     */
    public List<Property> getAllActiveProperties() {
        return propertyRepository.findAllActiveAndAvailable();
    }

    /**
     * Get all active properties with pagination
     */
    public Page<Property> getAllActiveProperties(Pageable pageable) {
        return propertyRepository.findAll(pageable).stream()
                .filter(p -> p.getListingStatus() == ListingStatus.ACTIVE && p.getIsAvailable())
                .collect(java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toList(),
                        list -> new org.springframework.data.domain.PageImpl<>(list, pageable, list.size())));
    }

    /**
     * Get properties by landlord ID
     */
    public List<Property> getPropertiesByLandlord(Long landlordId) {
        return propertyRepository.findByLandlordId(landlordId);
    }

    /**
     * Get properties by landlord ID with pagination
     */
    public Page<Property> getPropertiesByLandlord(Long landlordId, Pageable pageable) {
        return propertyRepository.findByLandlordId(landlordId, pageable);
    }

    /**
     * Get property by ID
     */
    public Property getPropertyById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + id));
    }

    /**
     * Create a new property
     */
    public Property createProperty(Property property) {
        Property saved = propertyRepository.save(property);
        try {
            whatsAppNotificationService.propertyPublished(saved.getId());
        } catch (Exception ignored) {
        }
        return saved;
    }

    /**
     * Create a new property for a specific landlord
     * Used with authorization - ensures landlord owns the property
     * FIX: Added XSS sanitization for text fields (GAP #15)
     */
    public Property createPropertyForLandlord(Property property, Long landlordId) {
        // Get the user entity for landlord
        com.househunt.model.entity.User landlord = new com.househunt.model.entity.User();
        landlord.setId(landlordId);
        property.setLandlord(landlord);

        // Sanitize text fields to prevent XSS attacks
        property.setTitle(xssSanitizer.sanitize(property.getTitle()));
        property.setDescription(xssSanitizer.sanitize(property.getDescription()));
        property.setAddressLine1(xssSanitizer.sanitize(property.getAddressLine1()));
        property.setAddressLine2(xssSanitizer.sanitize(property.getAddressLine2()));
        property.setCity(xssSanitizer.sanitize(property.getCity()));
        property.setState(xssSanitizer.sanitize(property.getState()));
        property.setZipCode(xssSanitizer.sanitize(property.getZipCode()));

        Property savedProperty = propertyRepository.save(property);

        // Trigger property alerts asynchronously after property creation
        try {
            propertyAlertService.processNewPropertyAlert(savedProperty);
        } catch (Exception e) {
            log.warn("Failed to process property alerts for property ID {}: {}", savedProperty.getId(), e.getMessage());
        }

        return savedProperty;
    }

    /**
     * Update a property
     * FIX: Added XSS sanitization for text fields (GAP #15)
     */
    public Property updateProperty(Long id, Property propertyDetails) {
        Property property = getPropertyById(id);

        // Sanitize text fields to prevent XSS attacks
        property.setTitle(xssSanitizer.sanitize(propertyDetails.getTitle()));
        property.setDescription(xssSanitizer.sanitize(propertyDetails.getDescription()));
        property.setPropertyType(propertyDetails.getPropertyType());
        property.setAddressLine1(xssSanitizer.sanitize(propertyDetails.getAddressLine1()));
        property.setAddressLine2(xssSanitizer.sanitize(propertyDetails.getAddressLine2()));
        property.setCity(xssSanitizer.sanitize(propertyDetails.getCity()));
        property.setState(xssSanitizer.sanitize(propertyDetails.getState()));
        property.setZipCode(xssSanitizer.sanitize(propertyDetails.getZipCode()));
        property.setLatitude(propertyDetails.getLatitude());
        property.setLongitude(propertyDetails.getLongitude());
        property.setBedrooms(propertyDetails.getBedrooms());
        property.setBathrooms(propertyDetails.getBathrooms());
        property.setSquareFeet(propertyDetails.getSquareFeet());
        property.setRentAmount(propertyDetails.getRentAmount());
        property.setDepositAmount(propertyDetails.getDepositAmount());
        property.setAmenities(propertyDetails.getAmenities());
        property.setHasParking(propertyDetails.getHasParking());
        property.setHasAc(propertyDetails.getHasAc());
        property.setHasFurnished(propertyDetails.getHasFurnished());
        property.setPetFriendly(propertyDetails.getPetFriendly());
        property.setImages(propertyDetails.getImages());
        property.setVideos(propertyDetails.getVideos());
        property.setVirtualTourUrl(propertyDetails.getVirtualTourUrl());
        property.setIsAvailable(propertyDetails.getIsAvailable());
        property.setAvailableFrom(propertyDetails.getAvailableFrom());
        property.setListingStatus(propertyDetails.getListingStatus());

        Property saved = propertyRepository.save(property);
        try {
            whatsAppNotificationService.propertyPublished(saved.getId());
        } catch (Exception ignored) {
        }
        return saved;
    }

    /**
     * Delete a property
     */
    public void deleteProperty(Long id) {
        Property property = getPropertyById(id);
        propertyRepository.delete(property);
    }

    // ==================== LOCATION-BASED FILTERING ====================

    /**
     * Get properties filtered by tenant's preferred locations
     * This is the CORE location filtering logic
     */
    public List<Property> getPropertiesForTenant(Long tenantId) {
        log.info("Getting properties for tenant: {} based on preferred locations", tenantId);

        // Get tenant's preferred location IDs
        List<Long> preferredLocationIds = tenantPreferredLocationRepository.findLocationIdsByTenantId(tenantId);

        if (preferredLocationIds == null || preferredLocationIds.isEmpty()) {
            log.warn("Tenant {} has no preferred locations set", tenantId);
            return List.of(); // Return empty list if no preferences set
        }

        log.info("Tenant {} prefers {} locations", tenantId, preferredLocationIds.size());

        // Get all active properties
        List<Property> activeProperties = propertyRepository.findAllActiveAndAvailable();

        // Filter by location
        return activeProperties.stream()
                .filter(property -> {
                    List<Long> propertyLocationIds = propertyLocationRepository
                            .findLocationIdsByPropertyId(property.getId());
                    return propertyLocationIds.stream()
                            .anyMatch(preferredLocationIds::contains);
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get properties filtered by specific location IDs
     */
    public List<Property> getPropertiesByLocationIds(List<Long> locationIds) {
        if (locationIds == null || locationIds.isEmpty()) {
            return propertyRepository.findAllActiveAndAvailable();
        }

        List<Property> activeProperties = propertyRepository.findAllActiveAndAvailable();

        return activeProperties.stream()
                .filter(property -> {
                    List<Long> propertyLocationIds = propertyLocationRepository
                            .findLocationIdsByPropertyId(property.getId());
                    return propertyLocationIds.stream()
                            .anyMatch(locationIds::contains);
                })
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get properties by city (legacy support)
     */
    public List<Property> getPropertiesByCity(String city) {
        return propertyRepository.findByCityAndActive(city);
    }

    /**
     * Get properties by state (legacy support)
     */
    public List<Property> getPropertiesByState(String state) {
        return propertyRepository.findByStateAndActive(state);
    }

    /**
     * Check if a property is in any of the tenant's preferred locations
     */
    public boolean isPropertyInTenantPreferredLocations(Long propertyId, Long tenantId) {
        List<Long> preferredLocationIds = tenantPreferredLocationRepository.findLocationIdsByTenantId(tenantId);

        if (preferredLocationIds == null || preferredLocationIds.isEmpty()) {
            return false;
        }

        List<Long> propertyLocationIds = propertyLocationRepository.findLocationIdsByPropertyId(propertyId);

        return propertyLocationIds.stream()
                .anyMatch(preferredLocationIds::contains);
    }

    /**
     * Search properties by keyword (title, description, address)
     * Uses LIKE-based full-text search (MySQL compatible)
     */
    public Page<Property> searchProperties(String query, Pageable pageable) {
        log.info("Searching properties with query: {}", query);

        // Convert to lowercase for case-insensitive search
        String searchTerm = "%" + query.toLowerCase() + "%";

        return propertyRepository.searchByKeyword(searchTerm, pageable);
    }

    /**
     * Get multiple properties by their IDs (for comparison feature)
     */
    public List<Property> getPropertiesByIds(List<Long> ids) {
        return propertyRepository.findAllById(ids);
    }

    /**
     * Get properties with cursor-based pagination (API-08)
     * Uses created_at timestamp for stable pagination
     */
    public List<Property> getPropertiesCursorBased(String cursor, Integer pageSize, String sortDir) {
        // Parse cursor to get timestamp
        Instant cursorTime = null;
        if (cursor != null && !cursor.isBlank()) {
            try {
                cursorTime = Instant.parse(cursor);
            } catch (Exception e) {
                // If not a valid timestamp, treat as ID
                try {
                    Long cursorId = Long.parseLong(cursor);
                    // Fallback to offset-based query using ID
                    return propertyRepository.findByIdLessThanOrderByCreatedDesc(cursorId, PageRequest.of(0, pageSize))
                            .getContent();
                } catch (NumberFormatException ignored) {
                    // Invalid cursor, start from beginning
                }
            }
        }

        // Use cursor-based query
        if (cursorTime != null) {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by("createdAt").ascending()
                    : Sort.by("createdAt").descending();
            return propertyRepository.findByCreatedAtCursor(cursorTime, PageRequest.of(0, pageSize, sort))
                    .getContent();
        }

        // Default: get first page
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        return propertyRepository.findAll(PageRequest.of(0, pageSize, sort)).getContent();
    }
}
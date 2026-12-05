package com.househunt.service;

import com.househunt.dto.location.*;
import com.househunt.model.entity.*;
import com.househunt.model.enums.ListingStatus;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationService {

    private final LocationRepository locationRepository;
    private final PropertyLocationRepository propertyLocationRepository;
    private final TenantPreferredLocationRepository tenantPreferredLocationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyAlertService propertyAlertService;

    // ==================== ADMIN LOCATION MANAGEMENT ====================

    /**
     * Create a new location (Admin only)
     */
    @Transactional
    public LocationResponse createLocation(LocationRequest request) {
        log.info("Creating new location: {}", request.getName());

        // Check if location already exists
        if (locationRepository.existsByNameAndCityAndState(
                request.getName(), request.getCity(), request.getState())) {
            throw new RuntimeException("Location already exists: " + request.getName() +
                    " in " + request.getCity() + ", " + request.getState());
        }

        Location location = Location.builder()
                .name(request.getName())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry() != null ? request.getCountry() : "Nigeria")
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isActive(true)
                .build();

        // Set parent if provided
        if (request.getParentId() != null) {
            Location parent = locationRepository.findById(request.getParentId())
                    .orElseThrow(
                            () -> new RuntimeException("Parent location not found with id: " + request.getParentId()));
            location.setParent(parent);
        }

        Location saved = locationRepository.save(location);
        log.info("Location created with id: {}", saved.getId());
        return mapToLocationResponse(saved);
    }

    /**
     * Update an existing location
     */
    @Transactional
    public LocationResponse updateLocation(Long id, LocationRequest request) {
        log.info("Updating location with id: {}", id);

        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Location not found with id: " + id));

        location.setName(request.getName());
        location.setCity(request.getCity());
        location.setState(request.getState());
        if (request.getCountry() != null) {
            location.setCountry(request.getCountry());
        }
        if (request.getLatitude() != null) {
            location.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            location.setLongitude(request.getLongitude());
        }

        if (request.getParentId() != null) {
            Location parent = locationRepository.findById(request.getParentId())
                    .orElseThrow(
                            () -> new RuntimeException("Parent location not found with id: " + request.getParentId()));
            location.setParent(parent);
        } else {
            location.setParent(null);
        }

        Location saved = locationRepository.save(location);
        return mapToLocationResponse(saved);
    }

    /**
     * Delete a location
     */
    @Transactional
    public void deleteLocation(Long id) {
        log.info("Deleting location with id: {}", id);

        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Location not found with id: " + id));

        // Check if location has children
        if (!location.getChildren().isEmpty()) {
            throw new RuntimeException("Cannot delete location with child locations. Remove children first.");
        }

        locationRepository.delete(location);
    }

    /**
     * Get all locations
     */
    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAll().stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get location by ID
     */
    public LocationResponse getLocationById(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Location not found with id: " + id));
        return mapToLocationResponse(location);
    }

    /**
     * Search locations
     */
    public List<LocationResponse> searchLocations(String query) {
        return locationRepository.searchLocations(query).stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get root locations (states/cities)
     */
    public List<LocationResponse> getRootLocations() {
        return locationRepository.findRootLocations().stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get child locations of a parent
     */
    public List<LocationResponse> getChildLocations(Long parentId) {
        return locationRepository.findByParentId(parentId).stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    // ==================== TENANT PREFERRED LOCATIONS ====================

    /**
     * Set tenant's preferred locations
     */
    @Transactional
    public List<LocationResponse> setTenantPreferredLocations(Long tenantId, TenantPreferredLocationsRequest request) {
        log.info("Setting preferred locations for tenant: {}", tenantId);

        TenantProfile tenant = tenantProfileRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant profile not found with id: " + tenantId));

        // Delete existing preferred locations
        tenantPreferredLocationRepository.deleteByTenantId(tenantId);

        // Add new preferred locations
        for (Long locationId : request.getLocationIds()) {
            Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new RuntimeException("Location not found with id: " + locationId));

            TenantPreferredLocation preferredLocation = TenantPreferredLocation.builder()
                    .tenant(tenant)
                    .location(location)
                    .build();
            tenantPreferredLocationRepository.save(preferredLocation);
        }

        log.info("Set {} preferred locations for tenant: {}", request.getLocationIds().size(), tenantId);
        return getTenantPreferredLocations(tenantId);
    }

    /**
     * Get tenant's preferred locations
     */
    public List<LocationResponse> getTenantPreferredLocations(Long tenantId) {
        return tenantPreferredLocationRepository.findByTenantId(tenantId).stream()
                .map(tpl -> mapToLocationResponse(tpl.getLocation()))
                .collect(Collectors.toList());
    }

    /**
     * Get tenant's preferred location IDs
     */
    public List<Long> getTenantPreferredLocationIds(Long tenantId) {
        return tenantPreferredLocationRepository.findLocationIdsByTenantId(tenantId);
    }

    // ==================== PROPERTY LOCATIONS ====================

    /**
     * Set property locations (Landlord)
     */
    @Transactional
    public List<LocationResponse> setPropertyLocations(Long propertyId, PropertyLocationsRequest request) {
        log.info("Setting locations for property: {}", propertyId);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + propertyId));

        // Delete existing locations
        propertyLocationRepository.deleteByPropertyId(propertyId);

        // Add new locations
        for (Long locationId : request.getLocationIds()) {
            Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new RuntimeException("Location not found with id: " + locationId));

            PropertyLocation propertyLocation = PropertyLocation.builder()
                    .property(property)
                    .location(location)
                    .build();
            propertyLocationRepository.save(propertyLocation);
        }

        log.info("Set {} locations for property: {}", request.getLocationIds().size(), propertyId);

        if (!request.getLocationIds().isEmpty()
                && Boolean.TRUE.equals(property.getIsAvailable())
                && property.getListingStatus() == ListingStatus.ACTIVE) {
            propertyAlertService.processNewPropertyAlert(property);
        }

        return getPropertyLocations(propertyId);
    }

    /**
     * Get property locations
     */
    public List<LocationResponse> getPropertyLocations(Long propertyId) {
        return propertyLocationRepository.findByPropertyId(propertyId).stream()
                .map(pl -> mapToLocationResponse(pl.getLocation()))
                .collect(Collectors.toList());
    }

    /**
     * Get property location IDs
     */
    public List<Long> getPropertyLocationIds(Long propertyId) {
        return propertyLocationRepository.findLocationIdsByPropertyId(propertyId);
    }

    // ==================== HELPERS ====================

    private LocationResponse mapToLocationResponse(Location location) {
        return LocationResponse.builder()
                .id(location.getId())
                .name(location.getName())
                .city(location.getCity())
                .state(location.getState())
                .country(location.getCountry())
                .parentId(location.getParent() != null ? location.getParent().getId() : null)
                .parentName(location.getParent() != null ? location.getParent().getName() : null)
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .isActive(location.getIsActive())
                .fullName(location.getFullName())
                .createdAt(location.getCreatedAt())
                .updatedAt(location.getUpdatedAt())
                .build();
    }
}
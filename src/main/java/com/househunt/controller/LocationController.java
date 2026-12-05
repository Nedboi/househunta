package com.househunt.controller;

import com.househunt.dto.location.*;
import com.househunt.model.entity.Property;
import com.househunt.service.LocationService;
import com.househunt.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {

    private final LocationService locationService;
    private final PropertyService propertyService;

    // ==================== PUBLIC ENDPOINTS ====================

    /**
     * Get all locations (public)
     * GET /api/locations
     */
    @GetMapping
    public ResponseEntity<List<LocationResponse>> getAllLocationsPublic() {
        log.info("Getting all locations (public)");
        List<LocationResponse> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    /**
     * Search locations
     * GET /api/locations/search?q=keyword
     */
    @GetMapping("/search")
    public ResponseEntity<List<LocationResponse>> searchLocations(@RequestParam String q) {
        log.info("Searching locations with query: {}", q);
        List<LocationResponse> locations = locationService.searchLocations(q);
        return ResponseEntity.ok(locations);
    }

    /**
     * Get root locations (states/cities)
     * GET /api/locations/root
     */
    @GetMapping("/root")
    public ResponseEntity<List<LocationResponse>> getRootLocations() {
        log.info("Getting root locations");
        List<LocationResponse> locations = locationService.getRootLocations();
        return ResponseEntity.ok(locations);
    }

    /**
     * Get child locations
     * GET /api/locations/{parentId}/children
     */
    @GetMapping("/{parentId}/children")
    public ResponseEntity<List<LocationResponse>> getChildLocations(@PathVariable Long parentId) {
        log.info("Getting child locations for parent: {}", parentId);
        List<LocationResponse> locations = locationService.getChildLocations(parentId);
        return ResponseEntity.ok(locations);
    }

    // ==================== TENANT ENDPOINTS ====================

    /**
     * Get tenant's preferred locations
     * GET /api/locations/tenant/preferred
     */
    @GetMapping("/tenant/preferred")
    public ResponseEntity<List<LocationResponse>> getTenantPreferredLocations(
            @RequestAttribute("tenantId") Long tenantId) {
        log.info("Getting preferred locations for tenant: {}", tenantId);
        List<LocationResponse> locations = locationService.getTenantPreferredLocations(tenantId);
        return ResponseEntity.ok(locations);
    }

    /**
     * Set tenant's preferred locations
     * POST /api/locations/tenant/preferred
     */
    @PostMapping("/tenant/preferred")
    public ResponseEntity<List<LocationResponse>> setTenantPreferredLocations(
            @RequestAttribute("tenantId") Long tenantId,
            @Valid @RequestBody TenantPreferredLocationsRequest request) {
        log.info("Setting preferred locations for tenant: {}", tenantId);
        List<LocationResponse> locations = locationService.setTenantPreferredLocations(tenantId, request);
        return ResponseEntity.ok(locations);
    }

    /**
     * Get properties based on tenant's preferred locations (filtered)
     * GET /api/locations/tenant/properties
     */
    @GetMapping("/tenant/properties")
    public ResponseEntity<List<Property>> getTenantProperties(
            @RequestAttribute("tenantId") Long tenantId) {
        log.info("Getting properties for tenant: {} based on preferred locations", tenantId);
        List<Property> properties = propertyService.getPropertiesForTenant(tenantId);
        return ResponseEntity.ok(properties);
    }

    // ==================== LANDLORD ENDPOINTS ====================

    /**
     * Get property locations
     * GET /api/locations/property/{propertyId}
     */
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<LocationResponse>> getPropertyLocations(@PathVariable Long propertyId) {
        log.info("Getting locations for property: {}", propertyId);
        List<LocationResponse> locations = locationService.getPropertyLocations(propertyId);
        return ResponseEntity.ok(locations);
    }

    /**
     * Set property locations
     * POST /api/locations/property/{propertyId}
     */
    @PostMapping("/property/{propertyId}")
    public ResponseEntity<List<LocationResponse>> setPropertyLocations(
            @PathVariable Long propertyId,
            @Valid @RequestBody PropertyLocationsRequest request) {
        log.info("Setting locations for property: {}", propertyId);
        List<LocationResponse> locations = locationService.setPropertyLocations(propertyId, request);
        return ResponseEntity.ok(locations);
    }

    // ==================== ADMIN ENDPOINTS ====================

    /**
     * Get all locations (Admin)
     * GET /api/locations/admin/all
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        log.info("Getting all locations (admin)");
        List<LocationResponse> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    /**
     * Get location by ID (Admin)
     * GET /api/locations/admin/{id}
     */
    @GetMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Long id) {
        log.info("Getting location by id: {}", id);
        LocationResponse location = locationService.getLocationById(id);
        return ResponseEntity.ok(location);
    }

    /**
     * Create location (Admin)
     * POST /api/locations/admin
     */
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody LocationRequest request) {
        log.info("Creating new location: {}", request.getName());
        LocationResponse location = locationService.createLocation(request);
        return ResponseEntity.ok(location);
    }

    /**
     * Update location (Admin)
     * PUT /api/locations/admin/{id}
     */
    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocationResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody LocationRequest request) {
        log.info("Updating location: {}", id);
        LocationResponse location = locationService.updateLocation(id, request);
        return ResponseEntity.ok(location);
    }

    /**
     * Delete location (Admin)
     * DELETE /api/locations/admin/{id}
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        log.info("Deleting location: {}", id);
        locationService.deleteLocation(id);
        return ResponseEntity.ok().build();
    }
}
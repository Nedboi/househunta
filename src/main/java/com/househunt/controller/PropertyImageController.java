package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.PropertyImage;
import com.househunt.service.PropertyImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for property image management
 * FIX: Property image upload endpoint (CRITICAL FIX #18)
 */
@RestController
@RequestMapping("/api/v1/properties/{propertyId}/images")
@RequiredArgsConstructor
@Slf4j
public class PropertyImageController {

    private final PropertyImageService propertyImageService;

    /**
     * Add a property image (URL-based)
     */
    @PostMapping
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ApiResponse<PropertyImage>> addImage(
            @PathVariable Long propertyId,
            @RequestBody Map<String, Object> requestBody) {

        String imageUrl = (String) requestBody.get("imageUrl");
        Integer displayOrder = requestBody.get("displayOrder") != null ? (Integer) requestBody.get("displayOrder")
                : null;
        Boolean isPrimary = requestBody.get("isPrimary") != null ? (Boolean) requestBody.get("isPrimary") : false;

        log.info("Adding image for property: {}, imageUrl: {}, isPrimary: {}",
                propertyId, imageUrl, isPrimary);

        PropertyImage image = propertyImageService.addImage(propertyId, imageUrl, displayOrder, isPrimary);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Image added successfully", image));
    }

    /**
     * Get all images for a property
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PropertyImage>>> getPropertyImages(
            @PathVariable Long propertyId) {

        List<PropertyImage> images = propertyImageService.getPropertyImages(propertyId);
        return ResponseEntity.ok(ApiResponse.success("Images retrieved successfully", images));
    }

    /**
     * Delete a property image
     */
    @DeleteMapping("/{imageId}")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId) {

        log.info("Deleting image {} for property: {}", imageId, propertyId);

        propertyImageService.deleteImage(propertyId, imageId);

        return ResponseEntity.ok(ApiResponse.success("Image deleted successfully", null));
    }

    /**
     * Set primary image
     */
    @PutMapping("/{imageId}/primary")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ApiResponse<Void>> setPrimaryImage(
            @PathVariable Long propertyId,
            @PathVariable Long imageId) {

        log.info("Setting image {} as primary for property: {}", imageId, propertyId);

        propertyImageService.setPrimary(propertyId, imageId);

        return ResponseEntity.ok(ApiResponse.success("Primary image updated successfully", null));
    }

    /**
     * Reorder images
     */
    @PutMapping("/reorder")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ApiResponse<Void>> reorderImages(
            @PathVariable Long propertyId,
            @RequestBody List<Long> imageIds) {

        log.info("Reordering images for property: {}", propertyId);

        propertyImageService.reorderImages(propertyId, imageIds);

        return ResponseEntity.ok(ApiResponse.success("Images reordered successfully", null));
    }
}
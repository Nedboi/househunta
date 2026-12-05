package com.househunt.service;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyImage;
import com.househunt.repository.PropertyImageRepository;
import com.househunt.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Property Image Service
 * Manages property images including upload, deletion, and reordering
 * Note: For production, integrate with S3/MinIO for actual file storage
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyImageService {

    private final PropertyImageRepository propertyImageRepository;
    private final PropertyRepository propertyRepository;

    /**
     * Add a new image to a property
     * For now, accepts URL (production would handle file upload to S3)
     */
    @Transactional
    public PropertyImage addImage(Long propertyId, String imageUrl, Integer displayOrder, Boolean isPrimary) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found: " + propertyId));

        // If this is primary, unset other primary images
        if (Boolean.TRUE.equals(isPrimary)) {
            clearPrimaryImages(propertyId);
        }

        // If no display order provided, add to end
        if (displayOrder == null) {
            List<PropertyImage> existing = propertyImageRepository
                    .findByPropertyIdAndIsDeletedFalseOrderByDisplayOrderAsc(propertyId);
            displayOrder = existing.size();
        }

        PropertyImage image = PropertyImage.builder()
                .property(property)
                .imageUrl(imageUrl)
                .displayOrder(displayOrder)
                .isPrimary(isPrimary != null ? isPrimary : false)
                .isDeleted(false)
                .build();

        return propertyImageRepository.save(image);
    }

    /**
     * Delete an image (soft delete)
     */
    @Transactional
    public boolean deleteImage(Long propertyId, Long imageId) {
        PropertyImage image = propertyImageRepository.findById(imageId)
                .orElse(null);

        if (image == null || !image.getProperty().getId().equals(propertyId)) {
            return false;
        }

        image.setIsDeleted(true);
        propertyImageRepository.save(image);

        // If deleted image was primary, set a new primary
        if (Boolean.TRUE.equals(image.getIsPrimary())) {
            List<PropertyImage> remaining = propertyImageRepository
                    .findByPropertyIdAndIsDeletedFalseOrderByDisplayOrderAsc(propertyId);
            if (!remaining.isEmpty()) {
                PropertyImage newPrimary = remaining.get(0);
                newPrimary.setIsPrimary(true);
                propertyImageRepository.save(newPrimary);
            }
        }

        return true;
    }

    /**
     * Reorder images for a property
     */
    @Transactional
    public boolean reorderImages(Long propertyId, List<Long> imageIds) {
        int order = 0;
        for (Long imageId : imageIds) {
            PropertyImage image = propertyImageRepository.findById(imageId)
                    .orElse(null);

            if (image != null && image.getProperty().getId().equals(propertyId)) {
                image.setDisplayOrder(order++);
                propertyImageRepository.save(image);
            }
        }
        return true;
    }

    /**
     * Set an image as primary
     */
    @Transactional
    public boolean setPrimary(Long propertyId, Long imageId) {
        clearPrimaryImages(propertyId);

        PropertyImage image = propertyImageRepository.findById(imageId)
                .orElse(null);

        if (image == null || !image.getProperty().getId().equals(propertyId)) {
            return false;
        }

        image.setIsPrimary(true);
        propertyImageRepository.save(image);
        return true;
    }

    /**
     * Get all images for a property
     */
    public List<PropertyImage> getPropertyImages(Long propertyId) {
        return propertyImageRepository.findByPropertyIdAndIsDeletedFalseOrderByDisplayOrderAsc(propertyId);
    }

    private void clearPrimaryImages(Long propertyId) {
        List<PropertyImage> primaryImages = propertyImageRepository
                .findByPropertyIdAndIsDeletedFalseAndIsPrimaryTrue(propertyId);

        for (PropertyImage image : primaryImages) {
            image.setIsPrimary(false);
            propertyImageRepository.save(image);
        }
    }
}
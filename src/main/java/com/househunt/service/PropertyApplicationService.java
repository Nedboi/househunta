package com.househunt.service;

import com.househunt.dto.PropertyApplicationRequest;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyApplication;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.enums.ListingStatus;
import com.househunt.repository.PropertyApplicationRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.TenantProfileRepository;
import com.househunt.security.XssSanitizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Property Application Service
 * 
 * Handles tenant applications to properties:
 * - Submit application
 * - Get applications for a property (landlord view)
 * - Get applications by tenant
 * - Update application status
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyApplicationService {

    private final PropertyApplicationRepository applicationRepository;
    private final PropertyRepository propertyRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final XssSanitizer xssSanitizer;

    // Rate limiting: max 10 applications per hour
    private static final int MAX_APPLICATIONS_PER_HOUR = 10;

    /**
     * Submit a new property application
     * FIX: Added property availability check and application deadline enforcement
     * (GAP #17, GAP #18)
     */
    @Transactional
    public PropertyApplication submitApplication(Long tenantId, PropertyApplicationRequest request) {
        log.info("Submitting application for property: {} by tenant: {}",
                request.getPropertyId(), tenantId);

        // Rate limiting: Check if tenant has exceeded application limit
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        long recentApplications = applicationRepository.countByTenantIdAndAppliedAtAfter(tenantId, oneHourAgo);
        if (recentApplications >= MAX_APPLICATIONS_PER_HOUR) {
            throw new RuntimeException("Rate limit exceeded. You can only submit " + MAX_APPLICATIONS_PER_HOUR
                    + " applications per hour.");
        }

        // Get the property
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found: " + request.getPropertyId()));

        // FIX: Check property availability before allowing application
        if (property.getListingStatus() != ListingStatus.ACTIVE || !Boolean.TRUE.equals(property.getIsAvailable())) {
            throw new RuntimeException("This property is no longer available for applications");
        }

        // FIX: Check application deadline (GAP #18)
        if (property.getApplicationDeadline() != null) {
            LocalDate today = LocalDate.now();
            if (property.getApplicationDeadline().isBefore(today)) {
                throw new RuntimeException("Application deadline has passed for this property");
            }
        }

        // Get the tenant profile
        TenantProfile tenant = tenantProfileRepository.findByUserId(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant profile not found for user: " + tenantId));

        // Check if already applied
        if (applicationRepository.existsByPropertyIdAndTenantId(request.getPropertyId(), tenantId)) {
            throw new RuntimeException("You have already applied to this property");
        }

        // Create application with sanitized cover letter
        PropertyApplication application = PropertyApplication.builder()
                .property(property)
                .tenant(tenant.getUser())
                .moveInDate(request.getMoveInDate() != null ? request.getMoveInDate().atStartOfDay() : null)
                .leaseDurationMonths(request.getLeaseDurationMonths())
                .coverLetter(xssSanitizer.sanitize(request.getMessage()))
                .build();

        PropertyApplication saved = applicationRepository.save(application);
        log.info("Application submitted successfully: {}", saved.getId());

        return saved;
    }

    /**
     * Get applications for a property (landlord view)
     */
    public List<PropertyApplication> getApplicationsForProperty(Long propertyId) {
        log.info("Getting applications for property: {}", propertyId);
        return applicationRepository.findByPropertyId(propertyId);
    }

    /**
     * Get applications by tenant with pagination
     */
    public List<PropertyApplication> getApplicationsByTenant(Long tenantId) {
        log.info("Getting applications by tenant: {}", tenantId);
        return applicationRepository.findByTenantId(tenantId);
    }

    /**
     * Get applications by tenant with pagination
     */
    public List<PropertyApplication> getApplicationsByTenant(Long tenantId, Pageable pageable) {
        log.info("Getting applications by tenant: {} with pagination", tenantId);
        return applicationRepository.findByTenantId(tenantId, pageable);
    }

    /**
     * Count applications by tenant
     */
    public long countApplicationsByTenant(Long tenantId) {
        log.info("Counting applications by tenant: {}", tenantId);
        return applicationRepository.countByTenantId(tenantId);
    }

    /**
     * Get applied applications for a property
     */
    public List<PropertyApplication> getAppliedApplications(Long propertyId) {
        log.info("Getting applied applications for property: {}", propertyId);
        return applicationRepository.findAppliedApplicationsByPropertyId(propertyId);
    }

    /**
     * Update application status
     */
    @Transactional
    public PropertyApplication updateApplicationStatus(Long applicationId,
            PropertyApplication.ApplicationStatus status) {
        log.info("Updating application: {} to status: {}", applicationId, status);

        PropertyApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found: " + applicationId));

        application.setStatus(status);
        return applicationRepository.save(application);
    }
}

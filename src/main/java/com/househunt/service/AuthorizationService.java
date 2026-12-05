package com.househunt.service;

import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * SEC-05: Service method authorization and property ownership verification
 * Ensures tenants cannot access landlord endpoints and landlords can only
 * modify their own properties
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthorizationService {

    private final UserRepository userRepository;

    /**
     * Verify that the current user is a landlord
     * SEC-05: Method-level authorization check
     */
    public void verifyLandlord(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != com.househunt.model.enums.UserRole.LANDLORD) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only landlords can perform this operation");
        }
    }

    /**
     * Verify that the current user is a tenant
     * SEC-05: Method-level authorization check
     */
    public void verifyTenant(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != com.househunt.model.enums.UserRole.TENANT) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only tenants can perform this operation");
        }
    }

    /**
     * Verify that the current user is an admin
     * SEC-05: Method-level authorization check
     */
    public void verifyAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != com.househunt.model.enums.UserRole.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only admins can perform this operation");
        }
    }

    /**
     * SEC-06: Verify property ownership - ensures landlord owns the property
     * 
     * @param propertyId       The property to verify
     * @param landlordId       The claimed landlord
     * @param actualLandlordId The actual owner of the property
     */
    public void verifyPropertyOwnership(Long propertyId, Long landlordId, Long actualLandlordId) {
        if (!landlordId.equals(actualLandlordId)) {
            log.warn("Unauthorized property access attempt: user {} tried to access property {} owned by {}",
                    landlordId, propertyId, actualLandlordId);
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have permission to access this property");
        }
    }
}
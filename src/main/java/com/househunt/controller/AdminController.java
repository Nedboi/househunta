package com.househunt.controller;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyApplication;
import com.househunt.model.entity.TenantProfile;
import com.househunt.model.entity.User;
import com.househunt.repository.PropertyApplicationRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.TenantProfileRepository;
import com.househunt.repository.UserRepository;
import com.househunt.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.househunt.dto.location.LocationRequest;
import com.househunt.dto.location.LocationResponse;

/**
 * Admin Dashboard Controller
 * Provides admin-only endpoints for platform management
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

        private final UserRepository userRepository;
        private final TenantProfileRepository tenantProfileRepository;
        private final PropertyRepository propertyRepository;
        private final PropertyApplicationRepository applicationRepository;
        private final LocationService locationService;

        /**
         * Get admin dashboard statistics
         */
        @GetMapping("/dashboard")
        public ResponseEntity<Map<String, Object>> getDashboardStats() {
                log.info("Admin dashboard stats requested");

                Map<String, Object> stats = new HashMap<>();

                // User statistics
                long totalUsers = userRepository.count();
                long activeUsers = userRepository.countByIsActiveTrueAndIsDeletedFalse();
                long tenantCount = userRepository.countByRole("TENANT");
                long landlordCount = userRepository.countByRole("LANDLORD");

                stats.put("users", Map.of(
                                "total", totalUsers,
                                "active", activeUsers,
                                "tenants", tenantCount,
                                "landlords", landlordCount));

                // Property statistics
                long totalProperties = propertyRepository.countByIsDeletedFalse();
                long activeProperties = propertyRepository.countByIsAvailableTrueAndIsDeletedFalse();
                long rentedProperties = propertyRepository.countByListingStatusAndIsDeletedFalse("RENTED");

                stats.put("properties", Map.of(
                                "total", totalProperties,
                                "active", activeProperties,
                                "rented", rentedProperties));

                // Application statistics
                long totalApplications = applicationRepository.countByIsDeletedFalse();
                long pendingApplications = applicationRepository
                                .countByStatusAndIsDeletedFalse(PropertyApplication.ApplicationStatus.APPLIED);
                long acceptedApplications = applicationRepository
                                .countByStatusAndIsDeletedFalse(PropertyApplication.ApplicationStatus.ACCEPTED);

                stats.put("applications", Map.of(
                                "total", totalApplications,
                                "pending", pendingApplications,
                                "accepted", acceptedApplications));

                // Recent activity
                LocalDateTime last24Hours = LocalDateTime.now().minusHours(24);
                long newUsers24h = userRepository.countByCreatedAtAfter(last24Hours);
                long newProperties24h = propertyRepository.countByCreatedAtAfter(last24Hours);
                long newApplications24h = applicationRepository.countByAppliedAtAfter(last24Hours);

                stats.put("last24Hours", Map.of(
                                "newUsers", newUsers24h,
                                "newProperties", newProperties24h,
                                "newApplications", newApplications24h));

                return ResponseEntity.ok(stats);
        }

        /**
         * Get all users with pagination
         */
        @GetMapping("/users")
        public ResponseEntity<Page<User>> getUsers(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(defaultValue = "createdAt") String sortBy,
                        @RequestParam(defaultValue = "desc") String sortDir) {

                Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();
                Pageable pageable = PageRequest.of(page, size, sort);

                Page<User> users = userRepository.findAllByIsDeletedFalse(pageable);
                return ResponseEntity.ok(users);
        }

        /**
         * Verify a tenant's KYC
         */
        @PostMapping("/users/{userId}/verify")
        public ResponseEntity<Map<String, String>> verifyUser(@PathVariable Long userId) {
                log.info("Admin verifying user: {}", userId);

                TenantProfile profile = tenantProfileRepository.findByUserId(userId)
                                .orElseThrow(() -> new IllegalArgumentException("Tenant profile not found"));

                profile.setIsVerified(true);
                profile.setVerificationDate(LocalDateTime.now());
                profile.setKycStatus(TenantProfile.KycStatus.APPROVED);
                tenantProfileRepository.save(profile);

                Map<String, String> response = new HashMap<>();
                response.put("message", "User verified successfully");
                response.put("userId", userId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Reject a tenant's KYC
         */
        @PostMapping("/users/{userId}/reject")
        public ResponseEntity<Map<String, String>> rejectUser(
                        @PathVariable Long userId,
                        @RequestBody(required = false) Map<String, String> body) {
                log.info("Admin rejecting user: {}", userId);

                TenantProfile profile = tenantProfileRepository.findByUserId(userId)
                                .orElseThrow(() -> new IllegalArgumentException("Tenant profile not found"));

                profile.setIsVerified(false);
                profile.setKycStatus(TenantProfile.KycStatus.REJECTED);
                tenantProfileRepository.save(profile);

                Map<String, String> response = new HashMap<>();
                response.put("message", "User verification rejected");
                response.put("userId", userId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Suspend a user account
         */
        @PostMapping("/users/{userId}/suspend")
        public ResponseEntity<Map<String, String>> suspendUser(@PathVariable Long userId) {
                log.info("Admin suspending user: {}", userId);

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                user.setIsActive(false);
                userRepository.save(user);

                Map<String, String> response = new HashMap<>();
                response.put("message", "User suspended successfully");
                response.put("userId", userId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Activate a user account
         */
        @PostMapping("/users/{userId}/activate")
        public ResponseEntity<Map<String, String>> activateUser(@PathVariable Long userId) {
                log.info("Admin activating user: {}", userId);

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                user.setIsActive(true);
                userRepository.save(user);

                Map<String, String> response = new HashMap<>();
                response.put("message", "User activated successfully");
                response.put("userId", userId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Delete a user (soft delete)
         */
        @DeleteMapping("/users/{userId}")
        public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long userId) {
                log.info("Admin deleting user: {}", userId);

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                user.setIsDeleted(true);
                user.setDeletedAt(LocalDateTime.now());
                userRepository.save(user);

                Map<String, String> response = new HashMap<>();
                response.put("message", "User deleted successfully");
                response.put("userId", userId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Get all properties with pagination
         */
        @GetMapping("/properties")
        public ResponseEntity<Page<Property>> getProperties(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size) {

                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
                Page<Property> properties = propertyRepository.findAllByIsDeletedFalse(pageable);
                return ResponseEntity.ok(properties);
        }

        /**
         * Delete a property (soft delete)
         */
        @DeleteMapping("/properties/{propertyId}")
        public ResponseEntity<Map<String, String>> deleteProperty(@PathVariable Long propertyId) {
                log.info("Admin deleting property: {}", propertyId);

                Property property = propertyRepository.findById(propertyId)
                                .orElseThrow(() -> new IllegalArgumentException("Property not found"));

                property.setIsDeleted(true);
                property.setDeletedAt(LocalDateTime.now());
                propertyRepository.save(property);

                Map<String, String> response = new HashMap<>();
                response.put("message", "Property deleted successfully");
                response.put("propertyId", propertyId.toString());

                return ResponseEntity.ok(response);
        }

        /**
         * Get all applications with pagination
         */
        @GetMapping("/applications")
        public ResponseEntity<List<PropertyApplication>> getApplications(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size) {

                Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
                List<PropertyApplication> applications = applicationRepository.findAllByIsDeletedFalse(pageable);
                return ResponseEntity.ok(applications);
        }

        /**
         * Get pending KYC verifications
         */
        @GetMapping("/verifications/pending")
        public ResponseEntity<List<TenantProfile>> getPendingVerifications() {
                List<TenantProfile> pending = tenantProfileRepository
                                .findByKycStatusAndIsDeletedFalse(TenantProfile.KycStatus.PENDING);
                return ResponseEntity.ok(pending);
        }

        // ==================== BULK LOCATION OPERATIONS ====================

        /**
         * Bulk create locations
         * POST /api/v1/admin/locations/bulk
         */
        @PostMapping("/locations/bulk")
        public ResponseEntity<Map<String, Object>> bulkCreateLocations(
                        @RequestBody List<LocationRequest> requests) {
                log.info("Admin bulk creating {} locations", requests.size());

                List<LocationResponse> created = new ArrayList<>();
                List<String> errors = new ArrayList<>();

                for (int i = 0; i < requests.size(); i++) {
                        try {
                                LocationResponse response = locationService.createLocation(requests.get(i));
                                created.add(response);
                        } catch (Exception e) {
                                errors.add("Row " + (i + 1) + ": " + e.getMessage());
                        }
                }

                Map<String, Object> result = new HashMap<>();
                result.put("created", created.size());
                result.put("failed", errors.size());
                result.put("locations", created);
                result.put("errors", errors);

                return ResponseEntity.ok(result);
        }

        /**
         * Bulk update locations
         * PUT /api/v1/admin/locations/bulk
         */
        @PutMapping("/locations/bulk")
        public ResponseEntity<Map<String, Object>> bulkUpdateLocations(
                        @RequestBody List<LocationRequest> requests) {
                log.info("Admin bulk updating {} locations", requests.size());

                List<LocationResponse> updated = new ArrayList<>();
                List<String> errors = new ArrayList<>();

                for (int i = 0; i < requests.size(); i++) {
                        try {
                                LocationRequest request = requests.get(i);
                                if (request.getId() == null) {
                                        errors.add("Row " + (i + 1) + ": Missing ID");
                                        continue;
                                }
                                LocationResponse response = locationService.updateLocation(request.getId(), request);
                                updated.add(response);
                        } catch (Exception e) {
                                errors.add("Row " + (i + 1) + ": " + e.getMessage());
                        }
                }

                Map<String, Object> result = new HashMap<>();
                result.put("updated", updated.size());
                result.put("failed", errors.size());
                ;
                result.put("locations", updated);
                result.put("errors", errors);

                return ResponseEntity.ok(result);
        }

        /**
         * Bulk delete locations (soft delete)
         * DELETE /api/v1/admin/locations/bulk
         */
        @DeleteMapping("/locations/bulk")
        public ResponseEntity<Map<String, Object>> bulkDeleteLocations(
                        @RequestBody List<Long> locationIds) {
                log.info("Admin bulk deleting {} locations", locationIds.size());

                int deleted = 0;
                List<String> errors = new ArrayList<>();

                for (Long id : locationIds) {
                        try {
                                locationService.deleteLocation(id);
                                deleted++;
                        } catch (Exception e) {
                                errors.add("ID " + id + ": " + e.getMessage());
                        }
                }

                Map<String, Object> result = new HashMap<>();
                result.put("deleted", deleted);
                result.put("failed", errors.size());
                result.put("errors", errors);

                return ResponseEntity.ok(result);
        }
}
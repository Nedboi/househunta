package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.User;
import com.househunt.service.GdprService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * GDPR Compliance Controller
 * 
 * Provides endpoints for data export and account deletion
 * Complies with GDPR Right to Access and Right to Erasure
 */
@RestController
@RequestMapping("/api/gdpr")
@RequiredArgsConstructor
@Slf4j
public class GdprController {

    private final GdprService gdprService;

    /**
     * Export all user data (GDPR Article 15 - Right of Access)
     * 
     * @param user Authenticated user
     * @return Complete user data in JSON format
     */
    @GetMapping("/export")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportData(
            @AuthenticationPrincipal User user) {
        log.info("Data export requested by user: {}", user.getId());

        try {
            Map<String, Object> data = gdprService.exportUserData(user.getId());
            return ResponseEntity.ok(ApiResponse.success("Data exported successfully", data));
        } catch (Exception e) {
            log.error("Error exporting user data for user {}: {}", user.getId(), e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Failed to export user data: " + e.getMessage()));
        }
    }

    /**
     * Request data export (async)
     * User will receive an email with download link
     * 
     * @param user Authenticated user
     * @return Confirmation of request
     */
    @PostMapping("/export/request")
    public ResponseEntity<ApiResponse<Void>> requestDataExport(
            @AuthenticationPrincipal User user) {
        log.info("Async data export requested by user: {}", user.getId());

        try {
            gdprService.requestDataExport(user.getId());
            return ResponseEntity.ok(ApiResponse.success("Data export requested. You will receive an email shortly."));
        } catch (Exception e) {
            log.error("Failed to request data export for user {}: {}", user.getId(), e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "Failed to request data export"));
        }
    }

    /**
     * Delete user account and all data (GDPR Article 17 - Right to Erasure)
     * 
     * @param user   Authenticated user
     * @param reason Reason for deletion
     * @return Confirmation of deletion
     */
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false, defaultValue = "User requested deletion") String reason) {
        log.info("Account deletion requested by user: {}, reason: {}", user.getId(), reason);

        try {
            gdprService.deleteUserData(user.getId(), reason);
            return ResponseEntity.ok(ApiResponse.success("Account deleted successfully. We're sorry to see you go."));
        } catch (Exception e) {
            log.error("Failed to delete account for user {}: {}", user.getId(), e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "Failed to delete account"));
        }
    }

    /**
     * Request account deletion (async with review)
     * 
     * @param user   Authenticated user
     * @param reason Reason for deletion
     * @return Confirmation of request
     */
    @PostMapping("/delete/request")
    public ResponseEntity<ApiResponse<Void>> requestAccountDeletion(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false, defaultValue = "User requested deletion") String reason) {
        log.info("Async account deletion requested by user: {}, reason: {}", user.getId(), reason);

        try {
            gdprService.requestAccountDeletion(user.getId(), reason);
            return ResponseEntity
                    .ok(ApiResponse.success("Account deletion requested. Our team will process this within 30 days."));
        } catch (Exception e) {
            log.error("Failed to request account deletion for user {}: {}", user.getId(), e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(500, "Failed to request account deletion"));
        }
    }

    /**
     * Get GDPR data processing information
     * 
     * @return Information about data processing
     */
    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getGdprInfo() {
        Map<String, Object> info = Map.of(
                "dataController", "HouseHunt Ltd",
                "dataProtectionOfficer", "dpo@househunt.com",
                "dataRetentionPeriod", "Account data: Until deletion request. Logs: 90 days.",
                "yourRights", Map.of(
                        "access", "You can request a copy of all your data",
                        "rectification", "You can correct inaccurate data",
                        "erasure", "You can request deletion of your data",
                        "portability", "You can export your data in JSON format",
                        "objection", "You can object to certain data processing"),
                "lastUpdated", "2026-03-27");

        return ResponseEntity.ok(ApiResponse.success("GDPR information retrieved", info));
    }
}
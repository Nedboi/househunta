package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.ABExperiment;
import com.househunt.security.CustomUserDetailsService;
import com.househunt.service.ABTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * A/B Testing API Controller
 * 
 * Provides endpoints for A/B test variant assignment and event tracking.
 */
@RestController
@RequestMapping("/api/v1/abtest")
@RequiredArgsConstructor
@Tag(name = "A/B Testing", description = "A/B test variant assignment and event tracking")
public class ABTestController {

    private final ABTestService abTestService;

    /**
     * Get variant for a user in an experiment
     * 
     * @param experimentId   - the experiment identifier
     * @param authentication - the authenticated user
     * @return the assigned variant
     */
    @GetMapping("/variant/{experimentId}")
    @Operation(summary = "Get A/B test variant", description = "Get or assign a variant for the current user in an experiment")
    public ResponseEntity<ApiResponse<Map<String, String>>> getVariant(
            @PathVariable String experimentId,
            Authentication authentication) {

        Long userId = CustomUserDetailsService.getCurrentUserId(authentication);
        String variant = abTestService.getVariant(userId, experimentId);

        return ResponseEntity.ok(ApiResponse.success(
                "Variant retrieved successfully",
                Map.of("experimentId", experimentId, "variant", variant)));
    }

    /**
     * Track an A/B test event
     * 
     * @param request        - the event tracking request
     * @param authentication - the authenticated user
     * @return confirmation
     */
    @PostMapping("/track")
    @Operation(summary = "Track A/B test event", description = "Track an event for A/B test analysis")
    public ResponseEntity<ApiResponse<?>> trackEvent(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        Long userId = CustomUserDetailsService.getCurrentUserId(authentication);

        String experimentId = (String) request.get("experimentId");
        String eventName = (String) request.get("eventName");
        @SuppressWarnings("unchecked")
        Map<String, Object> metadata = (Map<String, Object>) request.get("metadata");

        abTestService.trackEvent(userId, experimentId, eventName, metadata);

        return ResponseEntity.ok(ApiResponse.success("Event tracked successfully"));
    }

    /**
     * Get all active experiments (admin)
     */
    @GetMapping("/experiments")
    @Operation(summary = "Get active experiments", description = "Get list of all active A/B experiments")
    public ResponseEntity<ApiResponse<List<ABExperiment>>> getActiveExperiments() {
        List<ABExperiment> experiments = abTestService.getActiveExperiments();
        return ResponseEntity.ok(ApiResponse.success("Active experiments retrieved", experiments));
    }

    /**
     * Get experiment statistics (admin)
     */
    @GetMapping("/stats/{experimentId}")
    @Operation(summary = "Get experiment statistics", description = "Get statistics for an A/B experiment")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExperimentStats(
            @PathVariable String experimentId) {

        Map<String, Object> stats = abTestService.getExperimentStats(experimentId);

        if (stats == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "Experiment not found"));
        }

        return ResponseEntity.ok(ApiResponse.success("Stats retrieved", stats));
    }
}

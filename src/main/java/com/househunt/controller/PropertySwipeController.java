package com.househunt.controller;

import com.househunt.dto.matching.SwipeResult;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Renter swipe actions: like, skip, undo and the generic swipe endpoint.
 */
@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
public class PropertySwipeController {

    private final PropertyMatchingService matchingService;

    @PostMapping("/{propertyId}/like")
    public ApiResponse<SwipeResult> like(@PathVariable Long propertyId, Authentication authentication) {
        return ApiResponse.success(matchingService.like(CurrentUser.id(authentication), propertyId));
    }

    @PostMapping("/{propertyId}/skip")
    public ApiResponse<SwipeResult> skip(@PathVariable Long propertyId, Authentication authentication) {
        return ApiResponse.success(matchingService.skip(CurrentUser.id(authentication), propertyId));
    }

    @PostMapping("/{propertyId}/undo")
    public ApiResponse<SwipeResult> undo(@PathVariable Long propertyId, Authentication authentication) {
        return ApiResponse.success(matchingService.undo(CurrentUser.id(authentication), propertyId));
    }

    @PostMapping("/{propertyId}/swipe")
    public ApiResponse<SwipeResult> swipe(
            @PathVariable Long propertyId,
            @RequestParam(required = false) String direction,
            Authentication authentication) {
        Long tenantId = CurrentUser.id(authentication);
        if ("LEFT".equalsIgnoreCase(direction) || "SKIP".equalsIgnoreCase(direction)) {
            return ApiResponse.success(matchingService.skip(tenantId, propertyId));
        }
        return ApiResponse.success(matchingService.like(tenantId, propertyId));
    }
}
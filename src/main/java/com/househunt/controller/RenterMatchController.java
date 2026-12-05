package com.househunt.controller;

import com.househunt.dto.matching.DiscoverPropertyDto;
import com.househunt.dto.matching.RenterMatchDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.PropertyMatchNotification;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Renter dashboards: matches, liked properties and notifications.
 */
@RestController
@RequestMapping("/api/v1/renter")
@RequiredArgsConstructor
public class RenterMatchController {

    private final PropertyMatchingService matchingService;

    @GetMapping("/matches")
    public ApiResponse<List<RenterMatchDto>> matches(Authentication authentication) {
        return ApiResponse.success(matchingService.getRenterMatches(CurrentUser.id(authentication)));
    }

    @GetMapping("/likes")
    public ApiResponse<List<DiscoverPropertyDto>> likes(Authentication authentication) {
        return ApiResponse.success(matchingService.getRenterLikes(CurrentUser.id(authentication)));
    }

    @GetMapping("/notifications")
    public ApiResponse<List<PropertyMatchNotification>> notifications(Authentication authentication) {
        return ApiResponse.success(matchingService.getNotifications(CurrentUser.id(authentication)));
    }

    @PostMapping("/notifications/read")
    public ApiResponse<Long> markRead(Authentication authentication) {
        return ApiResponse.success(matchingService.markNotificationsRead(CurrentUser.id(authentication)));
    }
}
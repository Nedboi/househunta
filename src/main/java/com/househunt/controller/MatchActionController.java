package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.PropertyMatch;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Match detail and accept / decline actions (available to both parties).
 */
@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchActionController {

    private final PropertyMatchingService matchingService;

    @GetMapping("/{matchId}")
    public ApiResponse<PropertyMatch> get(@PathVariable Long matchId, Authentication authentication) {
        return ApiResponse.success(matchingService.getMatchForUser(matchId, CurrentUser.id(authentication)));
    }

    @PostMapping("/{matchId}/accept")
    public ApiResponse<PropertyMatch> accept(@PathVariable Long matchId, Authentication authentication) {
        return ApiResponse.success(matchingService.accept(matchId, CurrentUser.id(authentication)));
    }

    @PostMapping("/{matchId}/decline")
    public ApiResponse<PropertyMatch> decline(@PathVariable Long matchId, Authentication authentication) {
        return ApiResponse.success(matchingService.decline(matchId, CurrentUser.id(authentication)));
    }
}
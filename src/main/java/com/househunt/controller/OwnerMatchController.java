package com.househunt.controller;

import com.househunt.dto.matching.MatchedTenantDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Owner dashboard: renters who liked a property and passed the criteria.
 */
@RestController
@RequestMapping("/api/v1/owner")
@RequiredArgsConstructor
public class OwnerMatchController {

    private final PropertyMatchingService matchingService;

    @GetMapping("/matched-tenants")
    public ApiResponse<List<MatchedTenantDto>> matchedTenants(Authentication authentication) {
        return ApiResponse.success(matchingService.getMatchedTenants(CurrentUser.id(authentication)));
    }
}
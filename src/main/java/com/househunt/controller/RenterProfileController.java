package com.househunt.controller;

import com.househunt.dto.matching.RenterProfileDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.RenterProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Renter tenancy profile (registration / profile page fields).
 */
@RestController
@RequestMapping("/api/v1/renter/profile")
@RequiredArgsConstructor
public class RenterProfileController {

    private final RenterProfileService profileService;

    @GetMapping
    public ApiResponse<RenterProfileDto> get(Authentication authentication) {
        return ApiResponse.success(profileService.get(CurrentUser.id(authentication)));
    }

    @PutMapping
    public ApiResponse<RenterProfileDto> update(
            @RequestBody RenterProfileDto dto,
            Authentication authentication) {
        return ApiResponse.success(profileService.update(CurrentUser.id(authentication), dto));
    }
}
package com.househunt.controller;

import com.househunt.dto.matching.DiscoverFilterRequest;
import com.househunt.dto.matching.DiscoverPropertyDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Renter property discovery feed with advanced filters.
 */
@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
public class PropertyDiscoveryController {

    private final PropertyMatchingService matchingService;

    @GetMapping("/discover")
    public ApiResponse<List<DiscoverPropertyDto>> discover(
            Authentication authentication,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String neighbourhood,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) BigDecimal minRent,
            @RequestParam(required = false) BigDecimal maxRent,
            @RequestParam(required = false) Integer bedrooms,
            @RequestParam(required = false) Integer bathrooms,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Boolean furnished,
            @RequestParam(required = false) Boolean parking,
            @RequestParam(required = false) String amenities,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        Long tenantId = CurrentUser.id(authentication);
        List<String> amenityList = (amenities == null || amenities.isBlank())
                ? null
                : Arrays.stream(amenities.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();

        DiscoverFilterRequest filter = DiscoverFilterRequest.builder()
                .state(state).city(city).neighbourhood(neighbourhood).area(area)
                .minRent(minRent).maxRent(maxRent)
                .bedrooms(bedrooms).bathrooms(bathrooms)
                .propertyType(propertyType).furnished(furnished).parking(parking)
                .amenities(amenityList)
                .page(page).size(size)
                .build();

        return ApiResponse.success(matchingService.discover(tenantId, filter));
    }

    @GetMapping("/discover/filters")
    public ApiResponse<Map<String, Object>> filterOptions() {
        return ApiResponse.success(matchingService.discoverFilterOptions());
    }
}
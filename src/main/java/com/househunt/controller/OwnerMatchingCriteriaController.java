package com.househunt.controller;

import com.househunt.dto.matching.MatchingCriteriaDto;
import com.househunt.dto.response.ApiResponse;
import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Property;
import com.househunt.repository.PropertyRepository;
import com.househunt.security.CurrentUser;
import com.househunt.service.PropertyMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Per-property tenant matching preferences for owners / agents.
 */
@RestController
@RequestMapping("/api/v1/owner/properties")
@RequiredArgsConstructor
public class OwnerMatchingCriteriaController {

    private final PropertyMatchingService matchingService;
    private final PropertyRepository propertyRepository;

    @GetMapping("/{propertyId}/matching-criteria")
    public ApiResponse<MatchingCriteriaDto> get(@PathVariable Long propertyId, Authentication authentication) {
        verifyOwnership(propertyId, authentication);
        return ApiResponse.success(matchingService.getCriteria(propertyId));
    }

    @PutMapping("/{propertyId}/matching-criteria")
    public ApiResponse<MatchingCriteriaDto> save(
            @PathVariable Long propertyId,
            @RequestBody MatchingCriteriaDto dto,
            Authentication authentication) {
        verifyOwnership(propertyId, authentication);
        return ApiResponse.success(matchingService.saveCriteria(propertyId, dto));
    }

    private void verifyOwnership(Long propertyId, Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + propertyId));
        boolean owner = property.getLandlord() != null && userId.equals(property.getLandlord().getId());
        if (!admin && !owner) {
            throw new AccessDeniedException("You do not own this property");
        }
    }
}
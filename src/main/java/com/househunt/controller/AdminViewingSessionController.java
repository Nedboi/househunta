package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.viewing.CreateViewingSessionRequest;
import com.househunt.dto.viewing.UpdateViewingSessionRequest;
import com.househunt.dto.viewing.ViewingSessionDto;
import com.househunt.dto.viewing.ViewingSessionFilter;
import com.househunt.security.CurrentUser;
import com.househunt.service.AdminViewingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/admin/viewing-sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin Property Viewing Management", description = "Administrative APIs for all viewing sessions")
public class AdminViewingSessionController {

    private final AdminViewingSessionService adminViewingSessionService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all viewing sessions with filters")
    public ApiResponse<List<ViewingSessionDto>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String lga,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String capacityStatus) {
        ViewingSessionFilter filter = ViewingSessionFilter.builder()
                .status(status)
                .lga(lga)
                .agentId(agentId)
                .propertyId(propertyId)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .capacityStatus(capacityStatus)
                .build();
        List<ViewingSessionDto> sessions = adminViewingSessionService.list(Optional.of(filter));
        return ApiResponse.success("Viewing sessions retrieved successfully", sessions);
    }

    @GetMapping("/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Viewing ecosystem analytics")
    public ApiResponse<Map<String, Object>> analytics() {
        return ApiResponse.success("Analytics retrieved successfully", adminViewingSessionService.analytics());
    }

    @GetMapping("/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get a viewing session by id")
    public ApiResponse<ViewingSessionDto> get(@PathVariable Long sessionId) {
        return ApiResponse.success("Viewing session retrieved successfully",
                adminViewingSessionService.get(sessionId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a viewing session on behalf of an agent")
    public ApiResponse<ViewingSessionDto> create(
            @Valid @RequestBody CreateViewingSessionRequest request) {
        return ApiResponse.success("Viewing session created successfully",
                adminViewingSessionService.create(request));
    }

    @PutMapping("/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Edit a viewing session")
    public ApiResponse<ViewingSessionDto> update(
            @PathVariable Long sessionId,
            @Valid @RequestBody UpdateViewingSessionRequest request) {
        return ApiResponse.success("Viewing session updated successfully",
                adminViewingSessionService.update(sessionId, null, request));
    }

    @PostMapping("/{sessionId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cancel a viewing session")
    public ApiResponse<Void> cancel(@PathVariable Long sessionId, Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        adminViewingSessionService.cancel(sessionId, userId);
        return ApiResponse.success("Viewing session cancelled", null);
    }
}

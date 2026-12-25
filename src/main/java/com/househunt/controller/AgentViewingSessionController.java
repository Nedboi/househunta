package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.viewing.AttendanceUpdateRequest;
import com.househunt.dto.viewing.CreateViewingSessionRequest;
import com.househunt.dto.viewing.UpdateViewingSessionRequest;
import com.househunt.dto.viewing.ViewingRegistrationDto;
import com.househunt.dto.viewing.ViewingSessionDto;
import com.househunt.security.CurrentUser;
import com.househunt.service.ViewingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/agent/viewing-sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Agent Group Viewings", description = "Agent-facing group viewing session management APIs")
public class AgentViewingSessionController {

    private final ViewingSessionService viewingSessionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "List the current agent's viewing sessions")
    public ApiResponse<List<ViewingSessionDto>> listSessions(Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        List<ViewingSessionDto> sessions = viewingSessionService.listByAgent(userId);
        return ApiResponse.success("Viewing sessions retrieved successfully", sessions);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Create a viewing session for one of the agent's properties")
    public ApiResponse<ViewingSessionDto> create(
            @Valid @RequestBody CreateViewingSessionRequest request,
            Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        if (request.getAgentId() == null) {
            request.setAgentId(viewingSessionService.getAgentIdForUser(userId));
        }
        ViewingSessionDto session = viewingSessionService.create(request);
        return ApiResponse.success("Viewing session created successfully", session);
    }

    @PutMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Edit a viewing session")
    public ApiResponse<ViewingSessionDto> update(
            @PathVariable Long sessionId,
            @Valid @RequestBody UpdateViewingSessionRequest request,
            Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        return ApiResponse.success("Viewing session updated successfully",
                viewingSessionService.update(sessionId, userId, request));
    }

    @DeleteMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Cancel a viewing session")
    public ApiResponse<Void> cancel(
            @PathVariable Long sessionId,
            Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        viewingSessionService.cancel(sessionId, userId, "Cancelled by agent");
        return ApiResponse.success("Viewing session cancelled", null);
    }

    @GetMapping("/{sessionId}/participants")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "List registered participants of a session")
    public ApiResponse<List<ViewingRegistrationDto>> getParticipants(
            @PathVariable Long sessionId,
            Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        return ApiResponse.success("Participants retrieved successfully",
                viewingSessionService.getParticipants(sessionId, userId));
    }

    @PutMapping("/{sessionId}/attendance")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    @Operation(summary = "Update attendance for participants of a session")
    public ApiResponse<Void> updateAttendance(
            @PathVariable Long sessionId,
            @Valid @RequestBody AttendanceUpdateRequest request,
            Authentication authentication) {
        Long userId = CurrentUser.id(authentication);
        viewingSessionService.setAttendance(sessionId, userId, request);
        return ApiResponse.success("Attendance updated successfully", null);
    }
}

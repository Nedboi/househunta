package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.viewing.RenterAttendanceUpdateRequest;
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
@RequestMapping("/api/v1/viewing-sessions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Property Viewings", description = "Renter-facing group viewing session APIs")
public class ViewingSessionController {

    private final ViewingSessionService viewingSessionService;

    @GetMapping("/property/{propertyId}")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "List viewing sessions for a property")
    public ApiResponse<List<ViewingSessionDto>> listPropertySessions(
            @PathVariable Long propertyId) {
        List<ViewingSessionDto> sessions = viewingSessionService.listByProperty(propertyId);
        return ApiResponse.success("Property viewing sessions retrieved successfully", sessions);
    }

    @PostMapping("/{sessionId}/join")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "Join a viewing session")
    public ApiResponse<ViewingRegistrationDto> join(
            @PathVariable Long sessionId,
            Authentication authentication) {
        Long renterId = CurrentUser.id(authentication);
        ViewingRegistrationDto registration = viewingSessionService.join(sessionId, renterId);
        return ApiResponse.success(bookingMessage(registration), registration);
    }

    @DeleteMapping("/{sessionId}/leave")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "Leave / cancel participation in a viewing session")
    public ApiResponse<Void> leave(
            @PathVariable Long sessionId,
            Authentication authentication) {
        Long renterId = CurrentUser.id(authentication);
        viewingSessionService.leave(sessionId, renterId);
        return ApiResponse.success("Participation cancelled", null);
    }

    @GetMapping("/my-viewings")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "List the current renter's viewings")
    public ApiResponse<List<ViewingRegistrationDto>> myViewings(
            Authentication authentication) {
        Long renterId = CurrentUser.id(authentication);
        return ApiResponse.success("My viewings retrieved successfully",
                viewingSessionService.getMyViewings(renterId));
    }

    @GetMapping("/my-viewings/{bookingId}")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "Get a booking detail")
    public ApiResponse<ViewingRegistrationDto> myBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {
        Long renterId = CurrentUser.id(authentication);
        return ApiResponse.success("Booking retrieved successfully",
                viewingSessionService.getMyBooking(bookingId, renterId));
    }

    @PutMapping("/{sessionId}/attendance")
    @PreAuthorize("hasRole('TENANT')")
    @Operation(summary = "Confirm attendance for a past viewing session")
    public ApiResponse<ViewingRegistrationDto> confirmAttendance(
            @PathVariable Long sessionId,
            @Valid @RequestBody RenterAttendanceUpdateRequest request,
            Authentication authentication) {
        Long renterId = CurrentUser.id(authentication);
        ViewingRegistrationDto registration = viewingSessionService
                .confirmRenterAttendance(sessionId, renterId, request.getStatus());
        return ApiResponse.success("Attendance confirmed", registration);
    }

    private String bookingMessage(ViewingRegistrationDto registration) {
        String date = registration.getScheduledDate() != null
                ? registration.getScheduledDate().toString() : "";
        String time = registration.getStartTime() != null
                ? registration.getStartTime().toString() : "";
        return "You're booked! You've successfully joined the property viewing scheduled for "
                + date + " at " + time + ".";
    }
}

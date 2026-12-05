package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.Appointment;
import com.househunt.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Appointment Management", description = "APIs for managing viewing appointments between tenants and agents")
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Create a new appointment request
     */
    @PostMapping
    @Operation(summary = "Create appointment", description = "Schedule a viewing appointment with an agent")
    public ResponseEntity<ApiResponse<Appointment>> createAppointment(
            @RequestParam Long tenantId,
            @RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
            @RequestParam(required = false) String tenantNotes,
            @RequestParam(required = false) Long matchId) {

        try {
            Appointment appointment = appointmentService.createAppointment(
                    tenantId, propertyId, appointmentDate, startTime, endTime, tenantNotes, matchId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Appointment created successfully", appointment));
        } catch (Exception e) {
            log.error("Failed to create appointment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Confirm an appointment (agent only)
     */
    @PutMapping("/{appointmentId}/confirm")
    @Operation(summary = "Confirm appointment", description = "Agent confirms a pending appointment")
    public ResponseEntity<ApiResponse<Appointment>> confirmAppointment(
            @PathVariable Long appointmentId,
            @RequestParam Long agentUserId,
            @RequestParam(required = false) String agentNotes) {

        try {
            Appointment appointment = appointmentService.confirmAppointment(appointmentId, agentUserId, agentNotes);
            return ResponseEntity.ok(ApiResponse.success("Appointment confirmed successfully", appointment));
        } catch (Exception e) {
            log.error("Failed to confirm appointment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Cancel an appointment
     */
    @PutMapping("/{appointmentId}/cancel")
    @Operation(summary = "Cancel appointment", description = "Cancel an appointment (tenant or agent)")
    public ResponseEntity<ApiResponse<Appointment>> cancelAppointment(
            @PathVariable Long appointmentId,
            @RequestParam Long userId,
            @RequestParam(required = false) String reason) {

        try {
            Appointment appointment = appointmentService.cancelAppointment(appointmentId, userId, reason);
            return ResponseEntity.ok(ApiResponse.success("Appointment cancelled successfully", appointment));
        } catch (Exception e) {
            log.error("Failed to cancel appointment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Reschedule an appointment
     */
    @PutMapping("/{appointmentId}/reschedule")
    @Operation(summary = "Reschedule appointment", description = "Reschedule an appointment to a new time slot")
    public ResponseEntity<ApiResponse<Appointment>> rescheduleAppointment(
            @PathVariable Long appointmentId,
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime newStartTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime newEndTime,
            @RequestParam(required = false) String reason) {

        try {
            Appointment appointment = appointmentService.rescheduleAppointment(
                    appointmentId, userId, newDate, newStartTime, newEndTime, reason);
            return ResponseEntity.ok(ApiResponse.success("Appointment rescheduled successfully", appointment));
        } catch (Exception e) {
            log.error("Failed to reschedule appointment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Mark appointment as completed (agent only)
     */
    @PutMapping("/{appointmentId}/complete")
    @Operation(summary = "Complete appointment", description = "Mark appointment as completed (agent only)")
    public ResponseEntity<ApiResponse<Appointment>> completeAppointment(
            @PathVariable Long appointmentId,
            @RequestParam Long agentUserId) {

        try {
            Appointment appointment = appointmentService.completeAppointment(appointmentId, agentUserId);
            return ResponseEntity.ok(ApiResponse.success("Appointment marked as completed", appointment));
        } catch (Exception e) {
            log.error("Failed to complete appointment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Mark tenant as no-show (agent only)
     */
    @PutMapping("/{appointmentId}/no-show")
    @Operation(summary = "Mark no-show", description = "Mark tenant as no-show for appointment (agent only)")
    public ResponseEntity<ApiResponse<Appointment>> markNoShow(
            @PathVariable Long appointmentId,
            @RequestParam Long agentUserId) {

        try {
            Appointment appointment = appointmentService.markNoShow(appointmentId, agentUserId);
            return ResponseEntity.ok(ApiResponse.success("Appointment marked as no-show", appointment));
        } catch (Exception e) {
            log.error("Failed to mark no-show: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get appointment by ID
     */
    @GetMapping("/{appointmentId}")
    @Operation(summary = "Get appointment", description = "Retrieve appointment details by ID")
    public ResponseEntity<ApiResponse<Appointment>> getAppointment(@PathVariable Long appointmentId) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(appointmentId);
            return ResponseEntity.ok(ApiResponse.success("Appointment retrieved successfully", appointment));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(404, e.getMessage()));
        }
    }

    /**
     * Get tenant's appointments
     */
    @GetMapping("/tenant/{tenantId}")
    @Operation(summary = "Get tenant appointments", description = "Retrieve all appointments for a tenant")
    public ResponseEntity<ApiResponse<List<Appointment>>> getTenantAppointments(@PathVariable Long tenantId) {
        try {
            List<Appointment> appointments = appointmentService.getTenantAppointments(tenantId);
            return ResponseEntity.ok(ApiResponse.success("Tenant appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get agent's appointments
     */
    @GetMapping("/agent/{agentId}")
    @Operation(summary = "Get agent appointments", description = "Retrieve all appointments for an agent")
    public ResponseEntity<ApiResponse<List<Appointment>>> getAgentAppointments(@PathVariable Long agentId) {
        try {
            List<Appointment> appointments = appointmentService.getAgentAppointments(agentId);
            return ResponseEntity.ok(ApiResponse.success("Agent appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get agent's appointments for a specific date
     */
    @GetMapping("/agent/{agentId}/date/{date}")
    @Operation(summary = "Get agent daily appointments", description = "Retrieve agent's appointments for a specific date")
    public ResponseEntity<ApiResponse<List<Appointment>>> getAgentAppointmentsForDate(
            @PathVariable Long agentId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        try {
            List<Appointment> appointments = appointmentService.getAgentAppointmentsForDate(agentId, date);
            return ResponseEntity
                    .ok(ApiResponse.success("Agent daily appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get pending appointments for agent
     */
    @GetMapping("/agent/{agentId}/pending")
    @Operation(summary = "Get pending appointments", description = "Retrieve pending appointments for an agent")
    public ResponseEntity<ApiResponse<List<Appointment>>> getPendingAppointments(@PathVariable Long agentId) {
        try {
            List<Appointment> appointments = appointmentService.getPendingAppointmentsForAgent(agentId);
            return ResponseEntity.ok(ApiResponse.success("Pending appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get upcoming confirmed appointments for tenant
     */
    @GetMapping("/tenant/{tenantId}/upcoming")
    @Operation(summary = "Get upcoming appointments", description = "Retrieve upcoming confirmed appointments for a tenant")
    public ResponseEntity<ApiResponse<List<Appointment>>> getUpcomingAppointments(@PathVariable Long tenantId) {
        try {
            List<Appointment> appointments = appointmentService.getUpcomingTenantAppointments(tenantId);
            return ResponseEntity.ok(ApiResponse.success("Upcoming appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get appointments for a match
     */
    @GetMapping("/match/{matchId}")
    @Operation(summary = "Get match appointments", description = "Retrieve all appointments for a specific match")
    public ResponseEntity<ApiResponse<List<Appointment>>> getMatchAppointments(@PathVariable Long matchId) {
        try {
            List<Appointment> appointments = appointmentService.getMatchAppointments(matchId);
            return ResponseEntity.ok(ApiResponse.success("Match appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Check if time slot is available for agent
     */
    @GetMapping("/agent/{agentId}/availability")
    @Operation(summary = "Check availability", description = "Check if a time slot is available for an agent")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkAvailability(
            @PathVariable Long agentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime) {

        try {
            boolean available = appointmentService.isTimeSlotAvailable(agentId, date, startTime, endTime);
            return ResponseEntity.ok(ApiResponse.success("Availability checked successfully",
                    Map.of("available", available)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Get available time slots for agent on a date
     */
    @GetMapping("/agent/{agentId}/available-slots")
    @Operation(summary = "Get available slots", description = "Get available time slots for an agent on a specific date")
    public ResponseEntity<ApiResponse<List<AppointmentService.TimeSlot>>> getAvailableSlots(
            @PathVariable Long agentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "09:00") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime dayStart,
            @RequestParam(defaultValue = "17:00") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime dayEnd,
            @RequestParam(defaultValue = "60") int slotDurationMinutes) {

        try {
            List<AppointmentService.TimeSlot> slots = appointmentService.getAvailableTimeSlots(
                    agentId, date, dayStart, dayEnd, slotDurationMinutes);
            return ResponseEntity.ok(ApiResponse.success("Available slots retrieved successfully", slots));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, e.getMessage()));
        }
    }
}
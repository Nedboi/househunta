package com.househunt.service;

import com.househunt.exception.*;
import com.househunt.model.entity.*;
import com.househunt.model.enums.AppointmentStatus;
import com.househunt.repository.AppointmentRepository;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.SwipeMatchRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing viewing appointments between tenants and agents
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PropertyAgentRepository propertyAgentRepository;
    private final PropertyRepository propertyRepository;
    private final SwipeMatchRepository swipeMatchRepository;
    private final UserRepository userRepository;
    private final AgentService agentService;
    private final EventPublisherService eventPublisherService;
    private final AgentPropertyCacheService agentPropertyCacheService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Create a new appointment request
     * Includes: rate limiting, agent overload check, concurrency control, fallback
     * logic
     */
    @Transactional
    public Appointment createAppointment(Long tenantId, Long propertyId, LocalDate appointmentDate,
            LocalTime startTime, LocalTime endTime, String tenantNotes, Long matchId) {
        log.info("Creating appointment: tenant={}, property={}, date={}, time={}-{}",
                tenantId, propertyId, appointmentDate, startTime, endTime);

        // 1. RATE LIMITING: Check tenant daily/pending limits
        checkTenantRateLimit(tenantId);

        // 2. Validate tenant
        User tenant = userRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));

        // 3. Validate property
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + propertyId));

        // 4. Get assigned agent for property (with cache fallback)
        Agent agent = getAgentForPropertyWithFallback(propertyId);

        // 5. AGENT OVERLOAD CHECK
        checkAgentCapacity(agent.getId(), appointmentDate);

        // 6. Validate time slot
        validateTimeSlot(startTime, endTime);

        // 7. CONCURRENCY CONTROL: Check for conflicts with pessimistic lock
        checkForConflictsWithLock(agent.getId(), appointmentDate, startTime, endTime);

        // 8. Create appointment
        Appointment appointment = Appointment.builder()
                .tenant(tenant)
                .agent(agent)
                .property(property)
                .match(matchId != null ? swipeMatchRepository.getReferenceById(matchId) : null)
                .appointmentDate(appointmentDate)
                .startTime(startTime)
                .endTime(endTime)
                .status(AppointmentStatus.PENDING)
                .tenantNotes(tenantNotes)
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created with ID: {}", savedAppointment.getId());

        // 9. Publish notification event (non-blocking)
        publishAppointmentEvent(savedAppointment, tenantId, agent.getUser().getId(), property);

        return savedAppointment;
    }

    /**
     * Confirm an appointment
     */
    @Transactional
    public Appointment confirmAppointment(Long appointmentId, Long agentUserId, String agentNotes) {
        log.info("Confirming appointment: {}", appointmentId);

        Appointment appointment = getAppointmentById(appointmentId);

        // Verify agent ownership
        if (!appointment.getAgent().getUser().getId().equals(agentUserId)) {
            throw new IllegalArgumentException("Agent does not own this appointment");
        }

        if (!appointment.canBeConfirmed()) {
            throw new IllegalStateException(
                    "Appointment cannot be confirmed in current state: " + appointment.getStatus());
        }

        appointment.confirm();
        if (agentNotes != null) {
            appointment.setAgentNotes(agentNotes);
        }

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment {} confirmed", appointmentId);

        // Publish notification event
        try {
            eventPublisherService.publishAppointmentConfirmed(
                    appointment.getTenant().getId(),
                    agentUserId,
                    appointmentId,
                    appointment.getProperty().getTitle(),
                    appointment.getAppointmentDate().toString(),
                    appointment.getStartTime().toString());
        } catch (Exception e) {
            log.error("Failed to publish appointment confirmed event: {}", e.getMessage());
        }

        return savedAppointment;
    }

    /**
     * Reject/cancel an appointment
     */
    @Transactional
    public Appointment cancelAppointment(Long appointmentId, Long userId, String reason) {
        log.info("Cancelling appointment: {} by user: {}", appointmentId, userId);

        Appointment appointment = getAppointmentById(appointmentId);

        // Verify ownership (tenant or agent can cancel)
        boolean isTenant = appointment.getTenant().getId().equals(userId);
        boolean isAgent = appointment.getAgent().getUser().getId().equals(userId);

        if (!isTenant && !isAgent) {
            throw new IllegalArgumentException("User does not have permission to cancel this appointment");
        }

        if (!appointment.canBeCancelled()) {
            throw new IllegalStateException(
                    "Appointment cannot be cancelled in current state: " + appointment.getStatus());
        }

        appointment.cancel(reason);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment {} cancelled", appointmentId);

        // Publish notification event
        try {
            Long recipientId = isTenant ? appointment.getAgent().getUser().getId() : appointment.getTenant().getId();
            eventPublisherService.publishAppointmentCancelled(
                    userId,
                    recipientId,
                    appointmentId,
                    appointment.getProperty().getTitle(),
                    reason);
        } catch (Exception e) {
            log.error("Failed to publish appointment cancelled event: {}", e.getMessage());
        }

        return savedAppointment;
    }

    /**
     * Reschedule an appointment
     */
    @Transactional
    public Appointment rescheduleAppointment(Long appointmentId, Long userId,
            LocalDate newDate, LocalTime newStartTime,
            LocalTime newEndTime, String reason) {
        log.info("Rescheduling appointment: {} to {} {}-{}", appointmentId, newDate, newStartTime, newEndTime);

        Appointment originalAppointment = getAppointmentById(appointmentId);

        // Verify ownership
        boolean isTenant = originalAppointment.getTenant().getId().equals(userId);
        boolean isAgent = originalAppointment.getAgent().getUser().getId().equals(userId);

        if (!isTenant && !isAgent) {
            throw new IllegalArgumentException("User does not have permission to reschedule this appointment");
        }

        // Validate new time slot
        validateTimeSlot(newStartTime, newEndTime);

        // Check for conflicts with new time
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(
                originalAppointment.getAgent().getId(), newDate, newStartTime, newEndTime);

        if (!conflicts.isEmpty()) {
            throw new ResourceConflictException("New time slot conflicts with existing appointment");
        }

        // Create rescheduled appointment
        Appointment newAppointment = originalAppointment.reschedule(newDate, newStartTime, newEndTime, reason);
        appointmentRepository.save(originalAppointment);
        Appointment savedNewAppointment = appointmentRepository.save(newAppointment);

        log.info("Appointment {} rescheduled to new appointment {}", appointmentId, savedNewAppointment.getId());

        // Publish notification event
        try {
            Long recipientId = isTenant ? originalAppointment.getAgent().getUser().getId()
                    : originalAppointment.getTenant().getId();
            eventPublisherService.publishAppointmentRescheduled(
                    userId,
                    recipientId,
                    savedNewAppointment.getId(),
                    originalAppointment.getProperty().getTitle(),
                    newDate.toString(),
                    newStartTime.toString(),
                    reason);
        } catch (Exception e) {
            log.error("Failed to publish appointment rescheduled event: {}", e.getMessage());
        }

        return savedNewAppointment;
    }

    /**
     * Mark appointment as completed
     */
    @Transactional
    public Appointment completeAppointment(Long appointmentId, Long agentUserId) {
        log.info("Completing appointment: {}", appointmentId);

        Appointment appointment = getAppointmentById(appointmentId);

        if (!appointment.getAgent().getUser().getId().equals(agentUserId)) {
            throw new IllegalArgumentException("Agent does not own this appointment");
        }

        appointment.complete();
        return appointmentRepository.save(appointment);
    }

    /**
     * Mark tenant as no-show
     */
    @Transactional
    public Appointment markNoShow(Long appointmentId, Long agentUserId) {
        log.info("Marking no-show for appointment: {}", appointmentId);

        Appointment appointment = getAppointmentById(appointmentId);

        if (!appointment.getAgent().getUser().getId().equals(agentUserId)) {
            throw new IllegalArgumentException("Agent does not own this appointment");
        }

        appointment.markNoShow();
        return appointmentRepository.save(appointment);
    }

    /**
     * Get appointment by ID
     */
    public Appointment getAppointmentById(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
    }

    /**
     * Get appointments for tenant
     */
    public List<Appointment> getTenantAppointments(Long tenantId) {
        return appointmentRepository.findByTenantIdOrderByAppointmentDateDescStartTimeDesc(tenantId);
    }

    /**
     * Get appointments for agent
     */
    public List<Appointment> getAgentAppointments(Long agentId) {
        return appointmentRepository.findByAgentIdOrderByAppointmentDateDescStartTimeDesc(agentId);
    }

    /**
     * Get agent's appointments for a specific date
     */
    public List<Appointment> getAgentAppointmentsForDate(Long agentId, LocalDate date) {
        return appointmentRepository.findByAgentIdAndDate(agentId, date);
    }

    /**
     * Get pending appointments for agent
     */
    public List<Appointment> getPendingAppointmentsForAgent(Long agentId) {
        return appointmentRepository.findByAgentIdAndStatus(agentId, AppointmentStatus.PENDING);
    }

    /**
     * Get upcoming confirmed appointments for tenant
     */
    public List<Appointment> getUpcomingTenantAppointments(Long tenantId) {
        return appointmentRepository.findByTenantIdAndStatus(tenantId, AppointmentStatus.CONFIRMED);
    }

    /**
     * Get appointments for a match
     */
    public List<Appointment> getMatchAppointments(Long matchId) {
        return appointmentRepository.findByMatchId(matchId);
    }

    /**
     * Check if time slot is available for agent
     */
    public boolean isTimeSlotAvailable(Long agentId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(
                agentId, date, startTime, endTime);
        return conflicts.isEmpty();
    }

    /**
     * Get agent's available time slots for a date
     */
    public List<TimeSlot> getAvailableTimeSlots(Long agentId, LocalDate date, LocalTime dayStart,
            LocalTime dayEnd, int slotDurationMinutes) {
        // Validate agent exists
        agentService.getAgentById(agentId);
        List<Appointment> existingAppointments = appointmentRepository.findByAgentIdAndDate(agentId, date);

        List<TimeSlot> availableSlots = new java.util.ArrayList<>();
        LocalTime currentTime = dayStart;

        while (currentTime.plusMinutes(slotDurationMinutes).isBefore(dayEnd) ||
                currentTime.plusMinutes(slotDurationMinutes).equals(dayEnd)) {
            LocalTime slotEnd = currentTime.plusMinutes(slotDurationMinutes);

            boolean isAvailable = true;
            for (Appointment existing : existingAppointments) {
                if (currentTime.isBefore(existing.getEndTime()) && slotEnd.isAfter(existing.getStartTime())) {
                    isAvailable = false;
                    break;
                }
            }

            if (isAvailable) {
                availableSlots.add(new TimeSlot(currentTime, slotEnd));
            }

            currentTime = slotEnd;
        }

        return availableSlots;
    }

    /**
     * Validate time slot
     */
    private void validateTimeSlot(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (startTime.isBefore(LocalTime.of(8, 0)) || endTime.isAfter(LocalTime.of(20, 0))) {
            throw new IllegalArgumentException("Appointments must be between 8:00 AM and 8:00 PM");
        }

        // Minimum 30 minute slot
        if (startTime.plusMinutes(30).isAfter(endTime)) {
            throw new IllegalArgumentException("Appointment must be at least 30 minutes");
        }
    }

    /**
     * Time slot helper class
     */
    public record TimeSlot(LocalTime startTime, LocalTime endTime) {
        public String format() {
            return startTime.toString() + " - " + endTime.toString();
        }
    }

    // ========================================================================
    // PRIVATE HELPER METHODS FOR PHASE 7: PERFORMANCE & EDGE CASES
    // ========================================================================

    /**
     * Check tenant rate limits for appointment creation
     * - Max 5 appointments per day
     * - Max 3 pending appointments at any time
     */
    private void checkTenantRateLimit(Long tenantId) {
        String dailyKey = "rate:appointment:daily:" + tenantId + ":" + LocalDate.now();

        // Check daily limit
        Long dailyCount = redisTemplate.opsForValue().increment(dailyKey);
        if (dailyCount != null && dailyCount == 1) {
            redisTemplate.expire(dailyKey, 24, TimeUnit.HOURS);
        }
        if (dailyCount != null && dailyCount > 5) {
            throw new RateLimitExceededException(
                    "You have reached the maximum of 5 appointment requests per day",
                    tenantId, dailyCount.intValue(), 5, "tomorrow");
        }

        // Check pending limit
        Long pendingCount = appointmentRepository.countPendingByTenantId(tenantId);
        if (pendingCount != null && pendingCount >= 3) {
            throw new RateLimitExceededException(
                    "You have reached the maximum of 3 pending appointments",
                    tenantId, pendingCount.intValue(), 3, "after an appointment is confirmed");
        }
    }

    /**
     * Get agent for property with fallback logic
     * 1. Try cache
     * 2. Try database
     * 3. Throw exception with helpful message
     */
    private Agent getAgentForPropertyWithFallback(Long propertyId) {
        // Try cache first
        Optional<Agent> cachedAgent = agentPropertyCacheService.getAgentForProperty(propertyId);
        if (cachedAgent.isPresent()) {
            return cachedAgent.get();
        }

        // Fallback to database
        Optional<PropertyAgent> propertyAgent = propertyAgentRepository.findActiveByPropertyId(propertyId);
        if (propertyAgent.isPresent()) {
            // Cache for future use
            Agent agent = propertyAgent.get().getAgent();
            agentPropertyCacheService.cachePropertyAgentMapping(propertyId, agent.getId());
            return agent;
        }

        // No agent assigned - throw exception with helpful message
        throw new ResourceConflictException(
                "No agent is currently assigned to this property. " +
                        "Please contact the landlord directly or try another property.");
    }

    /**
     * Check agent capacity for a given date
     * Throws AgentOverloadException if at max capacity
     */
    private void checkAgentCapacity(Long agentId, LocalDate appointmentDate) {
        long currentCount = appointmentRepository.countByAgentIdAndDate(agentId, appointmentDate);
        int maxAppointmentsPerDay = agentService.getAgentById(agentId).getMaxAppointmentsPerDay();

        if (currentCount >= maxAppointmentsPerDay) {
            throw new AgentOverloadException(
                    "Agent has reached maximum appointments for this date. Please select another date.",
                    agentId, (int) currentCount, maxAppointmentsPerDay);
        }

        // Warn at 80% capacity
        if (currentCount >= (maxAppointmentsPerDay * 0.8)) {
            log.warn("Agent {} is at 80% capacity for date {}: {}/{}",
                    agentId, appointmentDate, currentCount, maxAppointmentsPerDay);
        }
    }

    /**
     * Check for scheduling conflicts using pessimistic lock
     * Prevents double-booking from concurrent requests
     */
    private void checkForConflictsWithLock(Long agentId, LocalDate appointmentDate,
            LocalTime startTime, LocalTime endTime) {
        // Use pessimistic lock via query
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointmentsWithLock(
                agentId, appointmentDate, startTime, endTime);

        if (!conflicts.isEmpty()) {
            throw new AppointmentConflictException(
                    "This time slot is no longer available. Please select a different time.",
                    agentId, appointmentDate.toString(), startTime + " - " + endTime);
        }
    }

    /**
     * Publish appointment event (non-blocking, failure-safe)
     */
    private void publishAppointmentEvent(Appointment appointment, Long tenantId, Long agentId, Property property) {
        try {
            eventPublisherService.publishAppointmentRequested(
                    tenantId,
                    agentId,
                    appointment.getId(),
                    property.getTitle(),
                    appointment.getAppointmentDate().toString(),
                    appointment.getStartTime().toString());
        } catch (Exception e) {
            log.error("Failed to publish appointment requested event: {}", e.getMessage());
            // Don't fail the transaction - event publishing is non-critical
        }
    }
}

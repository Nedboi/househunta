package com.househunt.service;

import com.househunt.dto.viewing.AttendanceUpdateRequest;
import com.househunt.dto.viewing.CreateViewingSessionRequest;
import com.househunt.dto.viewing.UpdateViewingSessionRequest;
import com.househunt.dto.viewing.ViewingRegistrationDto;
import com.househunt.dto.viewing.ViewingSessionDto;
import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.ResourceConflictException;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.model.entity.User;
import com.househunt.model.entity.ViewingRegistration;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ListingStatus;
import com.househunt.model.enums.ViewingAttendanceStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.UserRepository;
import com.househunt.repository.ViewingRegistrationRepository;
import com.househunt.repository.ViewingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Core service for the group viewing / pool viewing scheduling system.
 * Handles session creation, renter joins/leaves, session edits/cancels,
 * participant attendance management and renter "my viewings".
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ViewingSessionService {

    private final ViewingSessionRepository viewingSessionRepository;
    private final ViewingRegistrationRepository viewingRegistrationRepository;
    private final PropertyRepository propertyRepository;
    private final AgentRepository agentRepository;
    private final PropertyAgentRepository propertyAgentRepository;
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;
    private final ViewingNotificationService viewingNotificationService;

    // ------------------------------------------------------------------
    // Session lifecycle
    // ------------------------------------------------------------------

    public ViewingSessionDto create(CreateViewingSessionRequest request) {
        Long agentId = request.getAgentId();
        if (agentId == null) {
            throw new IllegalArgumentException("Agent ID is required");
        }
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", request.getPropertyId()));
        verifyAgentOwnsProperty(agentId, property.getId());
        requirePropertyAvailable(property);

        if (request.getStartTime() == null || request.getEndTime() == null
                || !request.getStartTime().isBefore(request.getEndTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId));
        if (agent.getIsActive() == null || !agent.getIsActive()) {
            throw new IllegalStateException("Agent is deactivated");
        }
        ViewingSession session = ViewingSession.builder()
                .property(property)
                .agent(agent)
                .scheduledDate(request.getScheduledDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .meetingLocation(request.getMeetingLocation())
                .instructions(request.getInstructions())
                .capacity(request.getCapacity())
                .status(ViewingSessionStatus.OPEN)
                .build();
        session = viewingSessionRepository.save(session);
        log.info("Viewing session created: id={}, propertyId={}, agentId={}, date={}, start={}, end={}",
                session.getId(), property.getId(), agentId, session.getScheduledDate(),
                session.getStartTime(), session.getEndTime());
        return toDto(session);
    }

    public List<ViewingSessionDto> listByProperty(Long propertyId) {
        requirePropertyExists(propertyId);
        List<ViewingSession> sessions = viewingSessionRepository
                .findByPropertyIdOrderByScheduledDateAscStartTimeAsc(propertyId);
        List<ViewingSessionDto> result = new ArrayList<>();
        for (ViewingSession s : sessions) {
            if (s.getStatus() == ViewingSessionStatus.CANCELLED) {
                continue;
            }
            result.add(toDto(s));
        }
        return result;
    }

    public List<ViewingSessionDto> listByAgent(Long agentId) {
        return viewingSessionRepository.findByAgentIdOrderByScheduledDateAsc(agentId).stream()
                .filter(s -> s.getStatus() != ViewingSessionStatus.CANCELLED)
                .map(this::toDto)
                .toList();
    }

    public ViewingSessionDto get(Long sessionId) {
        ViewingSession session = getRequiredSession(sessionId);
        return toDto(session);
    }

    @Transactional
    public ViewingRegistrationDto join(Long sessionId, Long renterId) {
        User renter = userRepository.findById(renterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", renterId));
        if (!subscriptionService.hasActiveSubscription(renterId)) {
            throw new AccessDeniedException("An active subscription is required to join a viewing session");
        }
        // Lock the session row to make capacity enforcement transactional.
        ViewingSession session = viewingSessionRepository.findWithLockById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Viewing session", "id", sessionId));
        if (session.getStatus() == ViewingSessionStatus.CANCELLED) {
            throw new IllegalStateException("Viewing session has been cancelled");
        }
        if (session.getStatus() != ViewingSessionStatus.OPEN) {
            throw new IllegalStateException("Viewing session is not open for registration");
        }
        if (session.isPast()) {
            throw new IllegalStateException("Viewing session has already ended");
        }
        if (viewingRegistrationRepository.existsByViewingSessionIdAndRenterId(sessionId, renterId)) {
            throw new ResourceConflictException("Duplicate booking",
                    "Viewing session registration", sessionId + "/" + renterId);
        }
        if (!isPropertyAvailable(session.getProperty())) {
            throw new IllegalStateException("This property is not available");
        }
        int confirmed = countConfirmed(sessionId);
        if (session.getCapacity() != null && confirmed >= session.getCapacity()) {
            throw new IllegalStateException("Viewing session is full");
        }
        ViewingRegistration registration = ViewingRegistration.builder()
                .viewingSession(session)
                .renter(renter)
                .registrationStatus(ViewingRegistrationStatus.CONFIRMED)
                .attendanceStatus(ViewingAttendanceStatus.PENDING)
                .registeredAt(LocalDateTime.now())
                .build();
        registration = viewingRegistrationRepository.save(registration);
        int newCount = confirmed + 1;
        if (session.getCapacity() != null && newCount >= session.getCapacity()) {
            session.setStatus(ViewingSessionStatus.FULL);
        }
        viewingSessionRepository.save(session);
        log.info("Renter {} joined viewing session {}", renterId, sessionId);
        viewingNotificationService.notifyRenterJoined(renterId, session, newCount);
        if (session.getAgent() != null && session.getAgent().getUser() != null) {
            viewingNotificationService.notifyAgentNewRegistration(
                    session.getAgent().getUser().getId(), session, newCount);
        }
        return toDto(registration);
    }

    @Transactional
    public void leave(Long sessionId, Long renterId) {
        ViewingRegistration registration = viewingRegistrationRepository
                .findByViewingSessionIdAndRenterId(sessionId, renterId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Viewing registration", "sessionId/renterId", sessionId + "/" + renterId));
        if (registration.getRegistrationStatus() != ViewingRegistrationStatus.CONFIRMED) {
            throw new IllegalStateException("Registration is already cancelled");
        }
        registration.cancel();
        viewingRegistrationRepository.save(registration);
        int remaining = countConfirmed(sessionId);
        ViewingSession session = registration.getViewingSession();
        if (session != null) {
            if (session.getCapacity() != null
                    && remaining < session.getCapacity() && session.getStatus() == ViewingSessionStatus.FULL) {
                session.setStatus(ViewingSessionStatus.OPEN);
            }
            viewingSessionRepository.save(session);
            log.info("Renter {} left viewing session {}", renterId, sessionId);
            viewingNotificationService.notifyRenterLeft(renterId, session);
            if (session.getAgent() != null && session.getAgent().getUser() != null) {
                viewingNotificationService.notifyAgentRenterCancelled(
                        session.getAgent().getUser().getId(), session, remaining);
            }
        }
    }

    @Transactional
    public ViewingSessionDto update(Long sessionId, Long requesterUserId, UpdateViewingSessionRequest request) {
        ViewingSession session = getRequiredSession(sessionId);
        Long agentId = getAgentIdForUser(requesterUserId);
        verifyAgentOwnsSession(session, agentId);
        if (request.getStartTime() != null || request.getEndTime() != null) {
            if (request.getStartTime() == null || request.getEndTime() == null) {
                throw new IllegalArgumentException("Both start time and end time must be provided to update times");
            }
            if (!request.getStartTime().isBefore(request.getEndTime())) {
                throw new IllegalArgumentException("End time must be after start time");
            }
        }
        boolean timeChanged = request.getStartTime() != null || request.getEndTime() != null
                || request.getScheduledDate() != null;
        if (request.getScheduledDate() != null) {
            session.setScheduledDate(request.getScheduledDate());
        }
        if (request.getStartTime() != null) {
            session.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            session.setEndTime(request.getEndTime());
        }
        if (request.getCapacity() != null) {
            session.setCapacity(request.getCapacity());
        }
        if (request.getMeetingLocation() != null) {
            session.setMeetingLocation(request.getMeetingLocation());
        }
        if (request.getInstructions() != null) {
            session.setInstructions(request.getInstructions());
        }
        viewingSessionRepository.save(session);
        log.info("Viewing session {} updated by user {}", sessionId, requesterUserId);
        if (timeChanged) {
            // Material change: notify affected participants.
            List<Long> renterIds = confirmedRenterIds(sessionId);
            viewingNotificationService.notifySessionEdited(session, renterIds);
        }
        return toDto(session);
    }

    @Transactional
    public void cancel(Long sessionId, Long requesterUserId, String reason) {
        ViewingSession session = getRequiredSession(sessionId);
        Long agentId = getAgentIdForUser(requesterUserId);
        verifyAgentOwnsSession(session, agentId);
        session.setStatus(ViewingSessionStatus.CANCELLED);
        session.setCancelledAt(LocalDateTime.now());
        viewingSessionRepository.save(session);
        log.info("Viewing session {} cancelled by user {}", sessionId, requesterUserId);
        List<Long> renterIds = confirmedRenterIds(sessionId);
        viewingNotificationService.notifySessionCancelled(session, renterIds);
    }

    // ------------------------------------------------------------------
    // Participants / attendance
    // ------------------------------------------------------------------

    public List<ViewingRegistrationDto> getParticipants(Long sessionId, Long requesterUserId) {
        ViewingSession session = getRequiredSession(sessionId);
        Long agentId = getAgentIdForUser(requesterUserId);
        verifyAgentOwnsSession(session, agentId);
        return viewingRegistrationRepository.findByViewingSessionId(sessionId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void setAttendance(Long sessionId, Long requesterUserId, AttendanceUpdateRequest request) {
        ViewingSession session = getRequiredSession(sessionId);
        Long agentId = getAgentIdForUser(requesterUserId);
        verifyAgentOwnsSession(session, agentId);
        for (AttendanceUpdateRequest.AttendanceChange change : request.getChanges()) {
            ViewingRegistration registration = viewingRegistrationRepository
                    .findByViewingSessionIdAndRenterId(sessionId, change.getRenterId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Viewing registration", "sessionId/renterId", sessionId + "/" + change.getRenterId()));
            if (registration.getRegistrationStatus() != ViewingRegistrationStatus.CONFIRMED) {
                throw new IllegalStateException("Only confirmed registrations can be marked with attendance");
            }
            registration.markAttendance(change.getStatus());
            viewingRegistrationRepository.save(registration);
        }
        log.info("Attendance updated for session {} by user {}", sessionId, requesterUserId);
    }

    @Transactional
    public ViewingRegistrationDto confirmRenterAttendance(Long sessionId, Long renterId,
            ViewingAttendanceStatus attendanceStatus) {
        if (attendanceStatus == null || attendanceStatus == ViewingAttendanceStatus.PENDING) {
            throw new IllegalArgumentException("Attendance status must be ATTENDED or ABSENT");
        }
        ViewingRegistration registration = viewingRegistrationRepository
                .findByViewingSessionIdAndRenterId(sessionId, renterId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Viewing registration", "sessionId/renterId", sessionId + "/" + renterId));
        if (registration.getRenter() == null || !registration.getRenter().getId().equals(renterId)) {
            throw new AccessDeniedException("You can only update your own booking");
        }
        ViewingSession session = registration.getViewingSession();
        if (session == null || (session.getStatus() != ViewingSessionStatus.COMPLETED && !session.isPast())) {
            throw new IllegalStateException("Attendance can only be confirmed after the viewing session has ended");
        }
        registration.markAttendance(attendanceStatus);
        viewingRegistrationRepository.save(registration);
        log.info("Renter {} marked attendance {} for session {}", renterId, attendanceStatus, sessionId);
        return toDto(registration);
    }

    // ------------------------------------------------------------------
    // Renter "My Viewings"
    // ------------------------------------------------------------------

    public List<ViewingRegistrationDto> getMyViewings(Long renterId) {
        return viewingRegistrationRepository.findByRenterId(renterId).stream()
                .map(this::toDto)
                .toList();
    }

    public ViewingRegistrationDto getMyBooking(Long bookingId, Long renterId) {
        ViewingRegistration registration = viewingRegistrationRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Viewing registration", "id", bookingId));
        if (registration.getRenter() == null || !registration.getRenter().getId().equals(renterId)) {
            throw new AccessDeniedException("You can only view your own bookings");
        }
        return toDto(registration);
    }

    // ------------------------------------------------------------------
    // Capacity / counters
    // ------------------------------------------------------------------

    public int countRegistered(Long sessionId) {
        return countConfirmed(sessionId);
    }

    public int countConfirmed(Long sessionId) {
        return (int) viewingRegistrationRepository
                .countByViewingSessionIdAndRegistrationStatus(sessionId, ViewingRegistrationStatus.CONFIRMED);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    public Long getAgentIdForUser(Long userId) {
        return agentRepository.findByUserId(userId)
                .map(Agent::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "userId", userId));
    }

    private ViewingSession getRequiredSession(Long sessionId) {
        return viewingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Viewing session", "id", sessionId));
    }

    private void verifyAgentOwnsSession(ViewingSession session, Long agentId) {
        if (session.getAgent() == null || session.getAgent().getId() == null
                || !session.getAgent().getId().equals(agentId)) {
            throw new AccessDeniedException("You do not have permission to manage this viewing session");
        }
    }

    private void verifyAgentOwnsProperty(Long agentId, Long propertyId) {
        PropertyAgent pa = propertyAgentRepository.findByPropertyIdAndIsActiveTrue(propertyId)
                .orElseThrow(() -> new AccessDeniedException("Agent does not have this property assigned"));
        if (pa.getAgent() == null || pa.getAgent().getId() == null
                || !pa.getAgent().getId().equals(agentId)) {
            throw new AccessDeniedException("Agent does not have this property assigned");
        }
    }

    private void requirePropertyExists(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new ResourceNotFoundException("Property", "id", propertyId);
        }
    }

    private boolean isPropertyAvailable(Property property) {
        return property != null && Boolean.TRUE.equals(property.getIsAvailable())
                && property.getListingStatus() == ListingStatus.ACTIVE;
    }

    private void requirePropertyAvailable(Property property) {
        if (!isPropertyAvailable(property)) {
            throw new IllegalStateException("This property is not available");
        }
    }

    private List<Long> confirmedRenterIds(Long sessionId) {
        return viewingRegistrationRepository.findByViewingSessionId(sessionId).stream()
                .filter(r -> r.getRegistrationStatus() == ViewingRegistrationStatus.CONFIRMED)
                .map(r -> r.getRenter().getId())
                .toList();
    }

    private ViewingRegistrationDto toDto(ViewingRegistration registration) {
        ViewingRegistrationDto dto = ViewingRegistrationDto.from(registration);
        if (dto != null && registration.getViewingSession() != null) {
            int count = countConfirmed(registration.getViewingSession().getId());
            dto.setRegisteredCount(count);
            Integer capacity = registration.getViewingSession().getCapacity();
            dto.setAvailableSpaces(capacity == null ? -1 : capacity - count);
        }
        return dto;
    }

    private ViewingSessionDto toDto(ViewingSession session) {
        int registered = countConfirmed(session.getId());
        return ViewingSessionDto.from(session, registered);
    }
}

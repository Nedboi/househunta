package com.househunt.service;

import com.househunt.dto.viewing.CreateViewingSessionRequest;
import com.househunt.dto.viewing.UpdateViewingSessionRequest;
import com.househunt.dto.viewing.ViewingSessionDto;
import com.househunt.dto.viewing.ViewingSessionFilter;
import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ViewingRegistrationStatus;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.ViewingRegistrationRepository;
import com.househunt.repository.ViewingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Administrative service: global visibility and control over all
 * viewing sessions across Lagos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdminViewingSessionService {

    private final ViewingSessionRepository viewingSessionRepository;
    private final ViewingRegistrationRepository viewingRegistrationRepository;
    private final PropertyRepository propertyRepository;
    private final AgentRepository agentRepository;
    private final PropertyAgentRepository propertyAgentRepository;
    private final ViewingNotificationService viewingNotificationService;
    private final AgentRetainerService agentRetainerService;

    public List<ViewingSessionDto> list(Optional<ViewingSessionFilter> filter) {
        List<ViewingSession> sessions = viewingSessionRepository.findAll();
        List<ViewingSessionDto> result = new ArrayList<>();
        for (ViewingSession s : sessions) {
            if (!matchesFilter(s, filter)) {
                continue;
            }
            result.add(toDto(s));
        }
        return result;
    }

    public ViewingSessionDto get(Long sessionId) {
        ViewingSession session = viewingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Viewing session", "id", sessionId));
        return toDto(session);
    }

    public ViewingSessionDto create(CreateViewingSessionRequest request) {
        Long agentId = request.getAgentId();
        if (agentId == null) {
            throw new IllegalArgumentException("Agent ID is required");
        }
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", "id", request.getPropertyId()));
        verifyAgentOwnsProperty(agentId, property.getId());
        if (request.getStartTime() == null || request.getEndTime() == null
                || !request.getStartTime().isBefore(request.getEndTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId));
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
        log.info("Admin created viewing session id={}", session.getId());
        return toDto(session);
    }

    public ViewingSessionDto update(Long sessionId, Long requesterUserId, UpdateViewingSessionRequest request) {
        ViewingSession session = viewingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Viewing session", "id", sessionId));
        // Only the owning agent or an admin may edit.
        if (requesterUserId != null) {
            Agent requesterAgent = agentRepository.findByUserId(requesterUserId).orElse(null);
            if (requesterAgent != null
                    && (session.getAgent() == null || !session.getAgent().getId().equals(requesterAgent.getId()))) {
                throw new AccessDeniedException("You do not have permission to edit this viewing session");
            }
        }
        if (request.getAgentId() != null) {
            // Reassignment: the new agent must own the property.
            Property property = session.getProperty();
            if (property == null) {
                throw new IllegalStateException("Session has no property");
            }
            verifyAgentOwnsProperty(request.getAgentId(), property.getId());
            session.setAgent(agentRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", request.getAgentId())));
        }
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
        log.info("Admin updated viewing session id={}", sessionId);
        if (timeChanged) {
            List<Long> renterIds = confirmedRenterIds(sessionId);
            viewingNotificationService.notifySessionEdited(session, renterIds);
        }
        return toDto(session);
    }

    public void cancel(Long sessionId, Long requesterUserId) {
        ViewingSession session = viewingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Viewing session", "id", sessionId));
        session.setStatus(ViewingSessionStatus.CANCELLED);
        session.setCancelledAt(java.time.LocalDateTime.now());
        viewingSessionRepository.save(session);
        log.info("Admin cancelled viewing session id={}", sessionId);
        List<Long> renterIds = confirmedRenterIds(sessionId);
        viewingNotificationService.notifySessionCancelled(session, renterIds);
    }

    // ------------------------------------------------------------------
    // Analytics
    // ------------------------------------------------------------------

    public Map<String, Object> analytics() {
        List<ViewingSession> all = viewingSessionRepository.findAll();
        long completed = viewingSessionRepository.countByStatus(ViewingSessionStatus.COMPLETED);
        long cancelled = viewingSessionRepository.countByStatus(ViewingSessionStatus.CANCELLED);
        long totalRegistered = viewingRegistrationRepository.countByRegistrationStatus(
                ViewingRegistrationStatus.CONFIRMED);
        long upcoming = all.stream()
                .filter(s -> s.getStatus() != ViewingSessionStatus.COMPLETED
                        && s.getStatus() != ViewingSessionStatus.CANCELLED)
                .count();

        Map<String, Long> byLga = new HashMap<>();
        Map<String, Long> byAgent = new HashMap<>();
        Map<String, Long> byProperty = new HashMap<>();
        for (ViewingSession s : all) {
            if (s.getProperty() != null) {
                byLga.merge(s.getProperty().getCity(), 1L, Long::sum);
            }
            if (s.getAgent() != null) {
                byAgent.merge(s.getAgent().getFullName(), 1L, Long::sum);
            }
            if (s.getProperty() != null) {
                byProperty.merge(s.getProperty().getTitle(), 1L, Long::sum);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalSessions", all.size());
        result.put("upcomingSessions", upcoming);
        result.put("totalRegisteredRenters", totalRegistered);
        result.put("completedSessions", completed);
        result.put("cancelledSessions", cancelled);
        result.put("averageAttendance", completed > 0 ? totalRegistered / completed : 0);
        result.put("byLga", byLga);
        result.put("byAgent", byAgent);
        result.put("byProperty", byProperty);
        result.put("agentMonthlyCompletedCounts", agentRetainerService.getMonthlyCompletedCounts());
        return result;
    }

    // ------------------------------------------------------------------
    // Filtering helpers
    // ------------------------------------------------------------------

    private boolean matchesFilter(ViewingSession s, Optional<ViewingSessionFilter> filter) {
        if (filter.isEmpty() || filter.get() == null) {
            return true;
        }
        ViewingSessionFilter f = filter.get();
        if (f.getStatus() != null && !f.getStatus().equals(s.getStatus().name())) {
            return false;
        }
        if (f.getPropertyId() != null && (s.getProperty() == null || !f.getPropertyId().equals(s.getProperty().getId()))) {
            return false;
        }
        if (f.getAgentId() != null && (s.getAgent() == null || !f.getAgentId().equals(s.getAgent().getId()))) {
            return false;
        }
        if (f.getDateFrom() != null && (s.getScheduledDate() == null || s.getScheduledDate().isBefore(f.getDateFrom()))) {
            return false;
        }
        if (f.getDateTo() != null && (s.getScheduledDate() == null || s.getScheduledDate().isAfter(f.getDateTo()))) {
            return false;
        }
        if (f.getLga() != null) {
            if (s.getProperty() == null || !f.getLga().equals(s.getProperty().getCity())) {
                return false;
            }
        }
        if (f.getCapacityStatus() != null && !capacityStatusMatches(s, f.getCapacityStatus())) {
            return false;
        }
        return true;
    }

    private boolean capacityStatusMatches(ViewingSession s, String expected) {
        int count = countConfirmed(s.getId());
        if (s.getCapacity() == null) {
            return "UNLIMITED".equals(expected);
        }
        if (count >= s.getCapacity()) {
            return "FULL".equals(expected);
        }
        return "OPEN".equals(expected);
    }

    private void verifyAgentOwnsProperty(Long agentId, Long propertyId) {
        PropertyAgent pa = propertyAgentRepository.findByPropertyIdAndIsActiveTrue(propertyId)
                .orElseThrow(() -> new AccessDeniedException("Agent does not have this property assigned"));
        if (pa.getAgent() == null || pa.getAgent().getId() == null
                || !pa.getAgent().getId().equals(agentId)) {
            throw new AccessDeniedException("Agent does not have this property assigned");
        }
    }

    private List<Long> confirmedRenterIds(Long sessionId) {
        return viewingRegistrationRepository.findByViewingSessionId(sessionId).stream()
                .filter(r -> r.getRegistrationStatus() == ViewingRegistrationStatus.CONFIRMED)
                .map(r -> r.getRenter().getId())
                .toList();
    }

    private int countConfirmed(Long sessionId) {
        return (int) viewingRegistrationRepository
                .countByViewingSessionIdAndRegistrationStatus(sessionId, ViewingRegistrationStatus.CONFIRMED);
    }

    private ViewingSessionDto toDto(ViewingSession session) {
        return ViewingSessionDto.from(session, countConfirmed(session.getId()));
    }
}

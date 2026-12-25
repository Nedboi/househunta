package com.househunt.scheduler;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ListingStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.ViewingRegistrationRepository;
import com.househunt.repository.ViewingSessionRepository;
import com.househunt.service.AgentRetainerService;
import com.househunt.service.ViewingNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Scheduler that keeps viewing sessions consistent:
 * - past sessions become COMPLETED,
 * - sessions of unavailable properties are cancelled,
 * - agent retainer qualification is evaluated after completions.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ViewingSessionScheduler {

    private final ViewingSessionRepository viewingSessionRepository;
    private final PropertyRepository propertyRepository;
    private final ViewingRegistrationRepository viewingRegistrationRepository;
    private final ViewingNotificationService viewingNotificationService;
    private final AgentRetainerService agentRetainerService;

    @Scheduled(fixedRate = 60000)
    public void completePastSessions() {
        List<ViewingSession> candidates = viewingSessionRepository.findByStatusIn(
                List.of(ViewingSessionStatus.OPEN, ViewingSessionStatus.FULL, ViewingSessionStatus.IN_PROGRESS));
        Set<Long> agentIds = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();
        for (ViewingSession s : candidates) {
            if (s.isPast()) {
                s.setStatus(ViewingSessionStatus.COMPLETED);
                s.setCompletedAt(now);
                viewingSessionRepository.save(s);
                if (s.getAgent() != null && s.getAgent().getId() != null) {
                    agentIds.add(s.getAgent().getId());
                }
            }
        }
        for (Long agentId : agentIds) {
            agentRetainerService.evaluateAgentMonthlyRetainer(agentId);
        }
    }

    @Scheduled(fixedRate = 60000)
    public void cancelSessionsForUnavailableProperties() {
        List<Property> unavailable = new ArrayList<>();
        unavailable.addAll(propertyRepository.findByIsAvailable(false));
        for (ListingStatus status : List.of(ListingStatus.INACTIVE, ListingStatus.RENTED, ListingStatus.PENDING)) {
            unavailable.addAll(propertyRepository.findByListingStatus(status));
        }
        Set<Long> seen = new HashSet<>();
        for (Property p : unavailable) {
            if (p == null || p.getId() == null || !seen.add(p.getId())) {
                continue;
            }
            List<ViewingSession> sessions = viewingSessionRepository
                    .findByPropertyIdOrderByScheduledDateAscStartTimeAsc(p.getId());
            for (ViewingSession s : sessions) {
                if ((s.getStatus() == ViewingSessionStatus.OPEN || s.getStatus() == ViewingSessionStatus.FULL)
                        && !s.isPast()) {
                    s.setStatus(ViewingSessionStatus.CANCELLED);
                    s.setCancelledAt(LocalDateTime.now());
                    viewingSessionRepository.save(s);
                    List<Long> renterIds = viewingRegistrationRepository.findByViewingSessionId(s.getId()).stream()
                            .filter(r -> r.getRegistrationStatus() == ViewingRegistrationStatus.CONFIRMED)
                            .map(r -> r.getRenter().getId())
                            .toList();
                    viewingNotificationService.notifySessionCancelled(s, renterIds);
                }
            }
        }
    }
}

package com.househunt.service;

import com.househunt.model.entity.Agent;
import com.househunt.model.entity.RetainerPayment;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.RetainerPaymentRepository;
import com.househunt.repository.ViewingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AgentRetainerServiceTest {

    @Mock
    private RetainerPaymentRepository retainerPaymentRepository;
    @Mock
    private ViewingSessionRepository viewingSessionRepository;
    @Mock
    private AgentRepository agentRepository;

    private AgentRetainerService service;

    private Agent agent;

    @BeforeEach
    void setUp() {
        service = new AgentRetainerService(retainerPaymentRepository, viewingSessionRepository, agentRepository);
        agent = Agent.builder().id(10L).isActive(true).build();
    }

    private ViewingSession completedSession(Agent agent, LocalDate date) {
        return ViewingSession.builder()
                .id((long) (Math.random() * 1000))
                .property(null)
                .agent(agent)
                .scheduledDate(date)
                .startTime(java.time.LocalTime.of(10, 0))
                .endTime(java.time.LocalTime.of(11, 0))
                .status(ViewingSessionStatus.COMPLETED)
                .build();
    }

    @Test
    void countCompletedViewings_filtersByAgentAndMonth() {
        LocalDate now = LocalDate.now();
        ViewingSession mine = completedSession(agent, now);
        ViewingSession otherAgent = completedSession(Agent.builder().id(99L).isActive(true).build(), now);
        ViewingSession otherMonth = completedSession(agent, now.minusMonths(1));

        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED))
                .thenReturn(new ArrayList<>(List.of(mine, otherAgent, otherMonth)));

        int count = service.countCompletedViewings(agent.getId(), String.format("%d-%02d", now.getYear(), now.getMonthValue()));

        assertEquals(1, count);
    }

    @Test
    void countCompletedViewings_nullArgs_returnsZero() {
        assertEquals(0, service.countCompletedViewings(null, null));
        assertEquals(0, service.countCompletedViewings(agent.getId(), null));
    }

    @Test
    void evaluateAgentMonthlyRetainer_createsPaymentWhenQualified() {
        LocalDate now = LocalDate.now();
        String month = String.format("%d-%02d", now.getYear(), now.getMonthValue());
        List<ViewingSession> sessions = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            sessions.add(completedSession(agent, now));
        }
        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)).thenReturn(sessions);
        when(retainerPaymentRepository.findByAgentIdAndMonth(agent.getId(), month)).thenReturn(Optional.empty());
        when(agentRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(retainerPaymentRepository.save(any(RetainerPayment.class))).thenAnswer(inv -> inv.getArgument(0));

        service.evaluateAgentMonthlyRetainer(agent.getId());

        verify(retainerPaymentRepository).save(any(RetainerPayment.class));
    }

    @Test
    void evaluateAgentMonthlyRetainer_idempotent_whenPaymentAlreadyExists() {
        LocalDate now = LocalDate.now();
        String month = String.format("%d-%02d", now.getYear(), now.getMonthValue());
        List<ViewingSession> sessions = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            sessions.add(completedSession(agent, now));
        }
        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)).thenReturn(sessions);
        when(retainerPaymentRepository.findByAgentIdAndMonth(agent.getId(), month)).thenReturn(Optional.of(
                RetainerPayment.builder().build()));

        service.evaluateAgentMonthlyRetainer(agent.getId());

        verify(retainerPaymentRepository, never()).save(any(RetainerPayment.class));
    }

    @Test
    void evaluateAgentMonthlyRetainer_doesNothingBelowThreshold() {
        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)).thenReturn(new ArrayList<>());
        when(retainerPaymentRepository.findByAgentIdAndMonth(any(), any())).thenReturn(Optional.empty());

        service.evaluateAgentMonthlyRetainer(agent.getId());

        verify(retainerPaymentRepository, never()).save(any(RetainerPayment.class));
    }

    @Test
    void getMonthlyCompletedCounts_groupsByMonthAndAgent() {
        LocalDate now = LocalDate.now();
        when(viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)).thenReturn(new ArrayList<>(List.of(
                completedSession(agent, now), completedSession(agent, now))));

        Map<String, Map<Long, Integer>> result = service.getMonthlyCompletedCounts();

        assertEquals(1, result.size());
        assertEquals(2, result.values().iterator().next().get(agent.getId()));
    }
}

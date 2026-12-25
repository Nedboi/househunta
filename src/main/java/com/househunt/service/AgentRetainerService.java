package com.househunt.service;

import com.househunt.model.entity.Agent;
import com.househunt.model.entity.RetainerPayment;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ViewingSessionStatus;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.RetainerPaymentRepository;
import com.househunt.repository.ViewingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

/**
 * Agent retainer qualification: an agent qualifies for the monthly
 * retainer (₦80,000) once they have 5 verified completed viewing sessions
 * in a calendar month. A viewing session counts as ONE completed viewing
 * regardless of how many renters attended.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentRetainerService {

    private static final BigDecimal RETAINER_AMOUNT = new BigDecimal("80000");
    private static final String RETAINER_CURRENCY = "NGN";

    private final RetainerPaymentRepository retainerPaymentRepository;
    private final ViewingSessionRepository viewingSessionRepository;
    private final AgentRepository agentRepository;

    public int countCompletedViewings(Long agentId, String month) {
        if (agentId == null || month == null) {
            return 0;
        }
        return (int) viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED).stream()
                .filter(s -> s.getAgent() != null && s.getAgent().getId() != null
                        && s.getAgent().getId().equals(agentId))
                .filter(s -> s.getScheduledDate() != null && monthKey(s.getScheduledDate()).equals(month))
                .count();
    }

    public Map<String, Map<Long, Integer>> getMonthlyCompletedCounts() {
        Map<String, Map<Long, Integer>> result = new TreeMap<>();
        for (ViewingSession s : viewingSessionRepository.findByStatus(ViewingSessionStatus.COMPLETED)) {
            if (s.getAgent() == null || s.getAgent().getId() == null || s.getScheduledDate() == null) {
                continue;
            }
            String month = monthKey(s.getScheduledDate());
            result.computeIfAbsent(month, m -> new TreeMap<>())
                    .merge(s.getAgent().getId(), 1, Integer::sum);
        }
        return result;
    }

    /**
     * Evaluate (and idempotently create) the retainer payment for the
     * current calendar month for the given agent.
     */
    public void evaluateAgentMonthlyRetainer(Long agentId) {
        if (agentId == null) {
            return;
        }
        String month = monthKey(LocalDate.now());
        if (countCompletedViewings(agentId, month) >= 5
                && retainerPaymentRepository.findByAgentIdAndMonth(agentId, month).isEmpty()) {
            Agent agent = agentRepository.findById(agentId)
                    .orElseThrow(() -> new RuntimeException("Agent not found: " + agentId));
            RetainerPayment payment = RetainerPayment.builder()
                    .agent(agent)
                    .month(month)
                    .amount(RETAINER_AMOUNT)
                    .currency(RETAINER_CURRENCY)
                    .status("PAID")
                    .build();
            retainerPaymentRepository.save(payment);
            log.info("Retainer qualification triggered for agent {} in month {}", agentId, month);
        }
    }

    private static String monthKey(LocalDate date) {
        return date.getYear() + "-" + String.format("%02d", date.getMonthValue());
    }
}

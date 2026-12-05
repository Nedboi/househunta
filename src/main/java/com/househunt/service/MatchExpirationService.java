package com.househunt.service;

import com.househunt.model.enums.MatchStatus;
import com.househunt.repository.SwipeMatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Match Expiration Service
 * Handles automatic expiration of matches that have exceeded their time limit
 * CRITICAL FIX #10: Implements scheduled match expiration
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MatchExpirationService {

    private final SwipeMatchRepository swipeMatchRepository;

    /**
     * Run daily at 1 AM to expire matches that have passed their expiration time
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void expireOldMatches() {
        log.info("Starting scheduled match expiration task");

        LocalDateTime now = LocalDateTime.now();

        // Find all active matches that have expired
        List<Long> expiredMatchIds = swipeMatchRepository.findExpiredMatchIds(now);

        if (expiredMatchIds.isEmpty()) {
            log.info("No expired matches found");
            return;
        }

        log.info("Found {} expired matches to process", expiredMatchIds.size());

        // Update match status to EXPIRED
        for (Long matchId : expiredMatchIds) {
            try {
                swipeMatchRepository.findById(matchId).ifPresent(match -> {
                    match.setMatchStatus(MatchStatus.EXPIRED);
                    match.setExpiredAt(now);
                    swipeMatchRepository.save(match);
                    log.debug("Expired match ID: {}", matchId);
                });
            } catch (Exception e) {
                log.error("Failed to expire match ID: {}", matchId, e);
            }
        }

        log.info("Completed match expiration task. Processed {} matches", expiredMatchIds.size());
    }

    /**
     * Manual endpoint to expire a specific match
     */
    @Transactional
    public boolean expireMatch(Long matchId) {
        return swipeMatchRepository.findById(matchId)
                .map(match -> {
                    if (match.getMatchStatus() == MatchStatus.ACTIVE) {
                        match.setMatchStatus(MatchStatus.EXPIRED);
                        match.setExpiredAt(LocalDateTime.now());
                        swipeMatchRepository.save(match);
                        log.info("Manually expired match ID: {}", matchId);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }
}
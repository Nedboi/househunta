package com.househunt.repository;

import com.househunt.model.entity.ABEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for A/B Test events
 */
@Repository
public interface ABEventRepository extends JpaRepository<ABEvent, Long> {

    /**
     * Find all events for a user in an experiment
     */
    List<ABEvent> findByUserIdAndExperimentId(Long userId, String experimentId);

    /**
     * Get event counts by variant for an experiment
     */
    @Query("SELECT e.variant, e.eventName, COUNT(e) FROM ABEvent e WHERE e.experimentId = ?1 AND e.eventName = ?2 GROUP BY e.variant")
    List<Object[]> countEventsByVariant(String experimentId, String eventName);

    /**
     * Get events within a time range
     */
    List<ABEvent> findByExperimentIdAndTimestampBetween(String experimentId, LocalDateTime start, LocalDateTime end);
}
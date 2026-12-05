package com.househunt.repository;

import com.househunt.model.entity.ABExperiment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for A/B Test experiments
 */
@Repository
public interface ABExperimentRepository extends JpaRepository<ABExperiment, Long> {

    /**
     * Find active experiment by ID
     */
    Optional<ABExperiment> findByExperimentIdAndActiveTrue(String experimentId);

    /**
     * Find all active experiments
     */
    List<ABExperiment> findByActiveTrue();

    /**
     * Find experiments that are currently running (within date range)
     */
    List<ABExperiment> findByActiveTrueAndStartDateBeforeAndEndDateIsNullOrEndDateAfter(
            java.time.LocalDateTime now, java.time.LocalDateTime after);
}
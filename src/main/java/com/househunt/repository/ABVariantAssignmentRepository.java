package com.househunt.repository;

import com.househunt.model.entity.ABVariantAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for A/B Test variant assignments
 */
@Repository
public interface ABVariantAssignmentRepository extends JpaRepository<ABVariantAssignment, Long> {

    /**
     * Find existing assignment for a user in an experiment
     */
    Optional<ABVariantAssignment> findByUserIdAndExperimentId(Long userId, String experimentId);
}
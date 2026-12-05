package com.househunt.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.ABEvent;
import com.househunt.model.entity.ABExperiment;
import com.househunt.model.entity.ABVariantAssignment;
import com.househunt.repository.ABEventRepository;
import com.househunt.repository.ABExperimentRepository;
import com.househunt.repository.ABVariantAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

/**
 * A/B Testing Service
 * 
 * Provides functionality for running A/B tests, assigning variants, and
 * tracking events.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ABTestService {

    private final ABExperimentRepository experimentRepository;
    private final ABVariantAssignmentRepository assignmentRepository;
    private final ABEventRepository eventRepository;
    private final ObjectMapper objectMapper;

    /**
     * Get or assign a variant for a user in an experiment
     * 
     * @param userId       - the user ID
     * @param experimentId - the experiment identifier
     * @return the assigned variant name
     */
    @Transactional
    public String getVariant(Long userId, String experimentId) {
        // Check if user already has an assignment
        var existingAssignment = assignmentRepository.findByUserIdAndExperimentId(userId, experimentId);
        if (existingAssignment.isPresent()) {
            return existingAssignment.get().getVariant();
        }

        // Get the experiment
        var experiment = experimentRepository.findByExperimentIdAndActiveTrue(experimentId);
        if (experiment.isEmpty()) {
            log.debug("Experiment {} not found or inactive, defaulting to control", experimentId);
            return "control";
        }

        ABExperiment exp = experiment.get();

        // Check if experiment is within date range
        if (!isExperimentRunning(exp)) {
            log.debug("Experiment {} is not currently running, defaulting to control", experimentId);
            return "control";
        }

        // Check if user is in traffic percentage
        if (!isUserInTraffic(userId, exp.getTrafficPercentage())) {
            log.debug("User {} not in traffic percentage for experiment {}, defaulting to control",
                    userId, experimentId);
            return "control";
        }

        // Assign a variant based on probability
        String variant = assignVariant(userId, exp.getVariants());

        // Save assignment
        ABVariantAssignment assignment = ABVariantAssignment.builder()
                .userId(userId)
                .experimentId(experimentId)
                .variant(variant)
                .assignedAt(LocalDateTime.now())
                .build();

        assignmentRepository.save(assignment);

        log.info("Assigned user {} to variant {} in experiment {}", userId, variant, experimentId);

        return variant;
    }

    /**
     * Track an event for A/B testing
     * 
     * @param userId       - the user ID
     * @param experimentId - the experiment identifier
     * @param eventName    - the event name
     * @param metadata     - optional metadata
     */
    @Transactional
    public void trackEvent(Long userId, String experimentId, String eventName, Map<String, Object> metadata) {
        // Get user's assigned variant
        var assignment = assignmentRepository.findByUserIdAndExperimentId(userId, experimentId);
        String variant = assignment.map(ABVariantAssignment::getVariant).orElse("unknown");

        // Create event record
        ABEvent event = ABEvent.builder()
                .userId(userId)
                .experimentId(experimentId)
                .variant(variant)
                .eventName(eventName)
                .timestamp(LocalDateTime.now())
                .build();

        // Add metadata if provided
        if (metadata != null && !metadata.isEmpty()) {
            try {
                event.setMetadata(objectMapper.writeValueAsString(metadata));
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize event metadata", e);
            }
        }

        eventRepository.save(event);

        log.debug("Tracked event {} for user {} in experiment {}, variant: {}",
                eventName, userId, experimentId, variant);
    }

    /**
     * Get all active experiments
     */
    public java.util.List<ABExperiment> getActiveExperiments() {
        return experimentRepository.findByActiveTrue();
    }

    /**
     * Create a new experiment
     */
    @Transactional
    public ABExperiment createExperiment(ABExperiment experiment) {
        return experimentRepository.save(experiment);
    }

    /**
     * Update an experiment
     */
    @Transactional
    public ABExperiment updateExperiment(ABExperiment experiment) {
        return experimentRepository.save(experiment);
    }

    /**
     * Get experiment statistics
     */
    public Map<String, Object> getExperimentStats(String experimentId) {
        var experiment = experimentRepository.findByExperimentIdAndActiveTrue(experimentId);
        if (experiment.isEmpty()) {
            return null;
        }

        // Get unique users per variant
        var assignments = assignmentRepository.findAll().stream()
                .filter(a -> a.getExperimentId().equals(experimentId))
                .toList();

        Map<String, Long> usersPerVariant = assignments.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        ABVariantAssignment::getVariant,
                        java.util.stream.Collectors.counting()));

        // Get event counts
        var eventCounts = eventRepository.countEventsByVariant(experimentId, "conversion");

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("experiment", experiment.get());
        stats.put("usersPerVariant", usersPerVariant);
        stats.put("conversionEvents", eventCounts);
        stats.put("totalAssignments", assignments.size());

        return stats;
    }

    private boolean isExperimentRunning(ABExperiment experiment) {
        LocalDateTime now = LocalDateTime.now();

        // Check start date
        if (now.isBefore(experiment.getStartDate())) {
            return false;
        }

        // Check end date if set
        if (experiment.getEndDate() != null && now.isAfter(experiment.getEndDate())) {
            return false;
        }

        return true;
    }

    private boolean isUserInTraffic(Long userId, int trafficPercentage) {
        // Simple hash-based determination
        int hash = Math.abs(userId.hashCode() % 100);
        return hash < trafficPercentage;
    }

    private String assignVariant(Long userId, String variantsJson) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Integer> variantWeights = objectMapper.readValue(variantsJson, Map.class);

            // Create a deterministic but random-looking assignment based on user ID
            Random random = new Random(userId.hashCode());
            int roll = random.nextInt(100);

            int cumulative = 0;
            for (Map.Entry<String, Integer> entry : variantWeights.entrySet()) {
                cumulative += entry.getValue();
                if (roll < cumulative) {
                    return entry.getKey();
                }
            }

            // Default to first variant if something goes wrong
            return variantWeights.keySet().iterator().next();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse variants JSON: {}", variantsJson, e);
            return "control";
        }
    }
}

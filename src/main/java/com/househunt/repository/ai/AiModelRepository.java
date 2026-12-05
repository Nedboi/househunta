package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiModelRepository extends JpaRepository<AiModel, Long> {

    List<AiModel> findByProviderIdAndIsAvailableTrueOrderByNameAsc(Long providerId);

    List<AiModel> findByIsAvailableTrueOrderByNameAsc();

    Optional<AiModel> findByProviderIdAndModelIdentifier(Long providerId, String modelIdentifier);

    Optional<AiModel> findByModelIdentifier(String modelIdentifier);

    List<AiModel> findByIsAvailableTrueAndSupportsVisionTrueOrderByAverageResponseTimeMsAsc();

    List<AiModel> findByIsDefaultTrue();

    @Query("SELECT m FROM AiModel m WHERE m.isAvailable = true AND m.supportsTools = true ORDER BY m.averageResponseTimeMs ASC")
    List<AiModel> findToolCapableAvailable();

    @Query("SELECT m FROM AiModel m WHERE m.isAvailable = true AND m.supportsReasoning = true ORDER BY m.averageResponseTimeMs ASC")
    List<AiModel> findReasoningCapableAvailable();
}

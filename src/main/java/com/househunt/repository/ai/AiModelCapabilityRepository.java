package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiModelCapability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiModelCapabilityRepository extends JpaRepository<AiModelCapability, Long> {

    List<AiModelCapability> findByModelIdAndEnabledTrue(Long modelId);

    boolean existsByModelIdAndCapability(Long modelId, String capability);

    @Modifying
    @Query("DELETE FROM AiModelCapability c WHERE c.modelId = ?1")
    void deleteByModelId(Long modelId);
}

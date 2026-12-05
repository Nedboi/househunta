package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiPromptVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiPromptVersionRepository extends JpaRepository<AiPromptVersion, Long> {

    List<AiPromptVersion> findByWorkerNameOrderByCreatedAtDesc(String workerName);

    Optional<AiPromptVersion> findByWorkerNameAndIsActiveTrue(String workerName);

    Optional<AiPromptVersion> findByWorkerNameAndVersion(String workerName, String version);

    List<AiPromptVersion> findByPromptKeyOrderByCreatedAtDesc(String promptKey);
}

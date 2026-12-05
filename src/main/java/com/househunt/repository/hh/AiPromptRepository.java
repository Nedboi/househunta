package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AiPrompt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiPromptRepository extends JpaRepository<AiPrompt, Long> {
    Optional<AiPrompt> findByWorkerNameAndIsActiveTrueOrderByCreatedAtDesc(String workerName);
}

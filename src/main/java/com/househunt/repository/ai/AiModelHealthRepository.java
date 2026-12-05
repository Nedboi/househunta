package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiModelHealth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiModelHealthRepository extends JpaRepository<AiModelHealth, Long> {

    Optional<AiModelHealth> findTopByModelIdOrderByCheckedAtDesc(Long modelId);

    List<AiModelHealth> findByStatusOrderByCheckedAtDesc(String status);
}

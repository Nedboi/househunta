package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiUsageLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiUsageLimitRepository extends JpaRepository<AiUsageLimit, Long> {

    Optional<AiUsageLimit> findByScopeTypeAndScopeKey(String scopeType, String scopeKey);

    List<AiUsageLimit> findByIsActiveTrue();
}

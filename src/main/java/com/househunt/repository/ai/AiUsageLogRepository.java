package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiUsageLogRepository extends JpaRepository<AiUsageLog, Long> {

    List<AiUsageLog> findByProviderNameAndModelIdentifierOrderByCreatedAtDesc(String providerName, String modelIdentifier);

    List<AiUsageLog> findByTaskKeyOrderByCreatedAtDesc(String taskKey);

    List<AiUsageLog> findByCreatedAtAfterOrderByCreatedAtDesc(java.time.LocalDateTime after);
}

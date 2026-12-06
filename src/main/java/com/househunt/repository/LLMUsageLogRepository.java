package com.househunt.repository;

import com.househunt.model.entity.LLMUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LLMUsageLogRepository extends JpaRepository<LLMUsageLog, Long> {

    List<LLMUsageLog> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    long countBySuccessFalse();
}
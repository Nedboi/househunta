package com.househunt.repository;

import com.househunt.model.entity.LLMConfigurationAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LLMConfigurationAuditRepository extends JpaRepository<LLMConfigurationAudit, Long> {

    List<LLMConfigurationAudit> findTop100ByOrderByCreatedAtDesc();
}
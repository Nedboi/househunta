package com.househunt.repository;

import com.househunt.model.entity.AIAgentConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIAgentConfigurationRepository extends JpaRepository<AIAgentConfiguration, Long> {

    List<AIAgentConfiguration> findByEnabledTrueOrderByNameAsc();

    boolean existsByName(String name);
}
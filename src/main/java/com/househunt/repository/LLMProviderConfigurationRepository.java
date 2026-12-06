package com.househunt.repository;

import com.househunt.model.entity.LLMProviderConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LLMProviderConfigurationRepository extends JpaRepository<LLMProviderConfiguration, Long> {

    List<LLMProviderConfiguration> findByStatusOrderByIsDefaultDescNameAsc(com.househunt.model.enums.LLMProviderStatus status);

    Optional<LLMProviderConfiguration> findFirstByIsDefaultTrue();

    boolean existsByName(String name);
}
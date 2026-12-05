package com.househunt.repository;

import com.househunt.model.entity.SwipeLimitConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SwipeLimitConfigRepository extends JpaRepository<SwipeLimitConfig, Long> {

    Optional<SwipeLimitConfig> findByConfigKeyAndIsActiveTrue(String configKey);

    boolean existsByConfigKeyAndIsActiveTrue(String configKey);
}

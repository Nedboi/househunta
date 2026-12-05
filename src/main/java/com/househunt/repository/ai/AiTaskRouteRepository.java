package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiTaskRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiTaskRouteRepository extends JpaRepository<AiTaskRoute, Long> {

    Optional<AiTaskRoute> findByTaskKey(String taskKey);

    List<AiTaskRoute> findByIsActiveTrue();
}

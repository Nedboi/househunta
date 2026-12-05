package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiFallbackRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiFallbackRouteRepository extends JpaRepository<AiFallbackRoute, Long> {

    List<AiFallbackRoute> findByTaskKeyAndIsActiveTrueOrderBySequenceOrderAsc(String taskKey);
}

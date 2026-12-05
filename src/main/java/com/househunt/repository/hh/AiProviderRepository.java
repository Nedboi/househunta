package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AiProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiProviderRepository extends JpaRepository<AiProvider, Long> {
    List<AiProvider> findByIsActiveTrueOrderByPriorityDesc();
}

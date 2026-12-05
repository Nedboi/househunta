package com.househunt.repository;

import com.househunt.model.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRepository extends JpaRepository<Agent, Long> {

    Optional<Agent> findByUserId(Long userId);

    Optional<Agent> findByUserIdAndIsActiveTrue(Long userId);

    List<Agent> findByIsActiveTrue();

    List<Agent> findByIsVerifiedTrueAndIsActiveTrue();

    @Query("SELECT a FROM Agent a WHERE a.isActive = true AND a.isDeleted = false ORDER BY a.createdAt DESC")
    List<Agent> findAllActiveAgents();

    @Query("SELECT COUNT(pa) FROM PropertyAgent pa WHERE pa.agent.id = :agentId AND pa.isActive = true")
    long countActivePropertiesByAgentId(@Param("agentId") Long agentId);

    @Query("SELECT a FROM Agent a WHERE a.isActive = true AND a.isDeleted = false " +
            "AND (SELECT COUNT(pa) FROM PropertyAgent pa WHERE pa.agent = a AND pa.isActive = true) < a.maxProperties")
    List<Agent> findAvailableAgents();

    boolean existsByUserId(Long userId);
}
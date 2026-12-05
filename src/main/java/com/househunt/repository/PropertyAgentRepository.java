package com.househunt.repository;

import com.househunt.model.entity.PropertyAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyAgentRepository extends JpaRepository<PropertyAgent, Long> {

    Optional<PropertyAgent> findByPropertyIdAndIsActiveTrue(Long propertyId);

    List<PropertyAgent> findByAgentIdAndIsActiveTrue(Long agentId);

    List<PropertyAgent> findByPropertyId(Long propertyId);

    @Query("SELECT pa FROM PropertyAgent pa WHERE pa.property.id = :propertyId AND pa.isActive = true")
    Optional<PropertyAgent> findActiveByPropertyId(@Param("propertyId") Long propertyId);

    @Query("SELECT pa FROM PropertyAgent pa WHERE pa.agent.id = :agentId AND pa.isActive = true")
    List<PropertyAgent> findActiveByAgentId(@Param("agentId") Long agentId);

    @Query("SELECT COUNT(pa) FROM PropertyAgent pa WHERE pa.agent.id = :agentId AND pa.isActive = true")
    long countActiveByAgentId(@Param("agentId") Long agentId);

    boolean existsByPropertyIdAndIsActiveTrue(Long propertyId);
}
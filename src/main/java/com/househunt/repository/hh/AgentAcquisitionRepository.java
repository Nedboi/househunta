package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AgentAcquisition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AgentAcquisitionRepository extends JpaRepository<AgentAcquisition, Long> {
    Optional<AgentAcquisition> findByWhatsappNumberE164(String whatsappNumberE164);
    Optional<AgentAcquisition> findByUserId(Long userId);
    Optional<AgentAcquisition> findByAgentId(Long agentId);
    Optional<AgentAcquisition> findByActivationToken(String activationToken);
}

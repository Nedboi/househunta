package com.househunt.service;

import com.househunt.exception.ResourceConflictException;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.model.entity.User;
import com.househunt.model.enums.UserRole;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.PropertyAgentRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing agents and property-agent assignments
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentService {

    private final AgentRepository agentRepository;
    private final PropertyAgentRepository propertyAgentRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    /**
     * Register a new agent
     */
    @Transactional
    public Agent registerAgent(Long userId, String firstName, String lastName, String phone,
            String companyName, String licenseNumber, String bio) {
        log.info("Registering agent for user ID: {}", userId);

        // Validate user exists and has AGENT role
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (user.getRole() != UserRole.AGENT) {
            throw new IllegalArgumentException("User must have AGENT role to register as agent");
        }

        // Check if agent already exists
        if (agentRepository.existsByUserId(userId)) {
            throw new ResourceConflictException("Agent profile already exists for user: " + userId);
        }

        Agent agent = Agent.builder()
                .user(user)
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .companyName(companyName)
                .licenseNumber(licenseNumber)
                .bio(bio)
                .isActive(true)
                .isVerified(false)
                .build();

        Agent savedAgent = agentRepository.save(agent);
        log.info("Agent registered successfully with ID: {}", savedAgent.getId());
        return savedAgent;
    }

    /**
     * Get agent by ID
     */
    public Agent getAgentById(Long agentId) {
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found: " + agentId));
    }

    /**
     * Get agent by user ID
     */
    public Agent getAgentByUserId(Long userId) {
        return agentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found for user: " + userId));
    }

    /**
     * Get agent for a property
     */
    public Optional<Agent> getAgentForProperty(Long propertyId) {
        return propertyAgentRepository.findActiveByPropertyId(propertyId)
                .map(PropertyAgent::getAgent);
    }

    /**
     * Assign agent to property
     */
    @Transactional
    public PropertyAgent assignAgentToProperty(Long propertyId, Long agentId, Long assignedByUserId) {
        log.info("Assigning agent {} to property {}", agentId, propertyId);

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + propertyId));

        Agent agent = getAgentById(agentId);
        User assignedBy = userRepository.findById(assignedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + assignedByUserId));

        // Check if property already has an active agent
        Optional<PropertyAgent> existingAssignment = propertyAgentRepository.findActiveByPropertyId(propertyId);
        if (existingAssignment.isPresent()) {
            // Unassign current agent
            PropertyAgent current = existingAssignment.get();
            current.unassign(assignedBy);
            propertyAgentRepository.save(current);
            log.info("Unassigned previous agent {} from property {}", current.getAgent().getId(), propertyId);
        }

        // Check agent capacity
        long currentPropertyCount = propertyAgentRepository.countActiveByAgentId(agentId);
        if (!agent.canTakeMoreProperties(currentPropertyCount)) {
            throw new ResourceConflictException(
                    "Agent has reached maximum property limit: " + agent.getMaxProperties());
        }

        // Create new assignment
        PropertyAgent assignment = PropertyAgent.builder()
                .property(property)
                .agent(agent)
                .assignedBy(assignedBy)
                .isActive(true)
                .build();

        PropertyAgent savedAssignment = propertyAgentRepository.save(assignment);
        log.info("Agent {} assigned to property {}", agentId, propertyId);
        return savedAssignment;
    }

    /**
     * Unassign agent from property
     */
    @Transactional
    public void unassignAgentFromProperty(Long propertyId, Long unassignedByUserId) {
        log.info("Unassigning agent from property {}", propertyId);

        PropertyAgent assignment = propertyAgentRepository.findActiveByPropertyId(propertyId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("No active agent assignment for property: " + propertyId));

        User unassignedBy = userRepository.findById(unassignedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + unassignedByUserId));

        assignment.unassign(unassignedBy);
        propertyAgentRepository.save(assignment);
        log.info("Agent unassigned from property {}", propertyId);
    }

    /**
     * Get all active agents
     */
    public List<Agent> getAllActiveAgents() {
        return agentRepository.findAllActiveAgents();
    }

    /**
     * Get available agents (not at max capacity)
     */
    public List<Agent> getAvailableAgents() {
        return agentRepository.findAvailableAgents();
    }

    /**
     * Update agent profile
     */
    @Transactional
    public Agent updateAgentProfile(Long agentId, String firstName, String lastName, String phone,
            String companyName, String bio) {
        Agent agent = getAgentById(agentId);

        if (firstName != null)
            agent.setFirstName(firstName);
        if (lastName != null)
            agent.setLastName(lastName);
        if (phone != null)
            agent.setPhone(phone);
        if (companyName != null)
            agent.setCompanyName(companyName);
        if (bio != null)
            agent.setBio(bio);

        return agentRepository.save(agent);
    }

    /**
     * Verify agent
     */
    @Transactional
    public Agent verifyAgent(Long agentId) {
        Agent agent = getAgentById(agentId);
        agent.setIsVerified(true);
        agent.setVerificationDate(LocalDateTime.now());
        return agentRepository.save(agent);
    }

    /**
     * Deactivate agent
     */
    @Transactional
    public void deactivateAgent(Long agentId) {
        Agent agent = getAgentById(agentId);
        agent.setIsActive(false);
        agentRepository.save(agent);
        log.info("Agent {} deactivated", agentId);
    }

    /**
     * Get agent's assigned properties
     */
    public List<PropertyAgent> getAgentProperties(Long agentId) {
        return propertyAgentRepository.findActiveByAgentId(agentId);
    }

    /**
     * Get agent's assigned property count
     */
    public long getAgentPropertyCount(Long agentId) {
        return propertyAgentRepository.countActiveByAgentId(agentId);
    }
}
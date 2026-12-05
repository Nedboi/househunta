package com.househunt.service;

import com.househunt.model.entity.Agent;
import com.househunt.model.entity.PropertyAgent;
import com.househunt.repository.AgentRepository;
import com.househunt.repository.PropertyAgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Service for caching agent-property mappings in Redis
 * Reduces database queries for frequently accessed agent assignments
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AgentPropertyCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final PropertyAgentRepository propertyAgentRepository;
    private final AgentRepository agentRepository;

    private static final String CACHE_PREFIX = "agent:property:";
    private static final String AGENT_CACHE_PREFIX = "property:agent:";
    private static final long CACHE_TTL_HOURS = 1;

    /**
     * Get agent for a property (cache-first approach)
     */
    public Optional<Agent> getAgentForProperty(Long propertyId) {
        String cacheKey = AGENT_CACHE_PREFIX + propertyId;

        try {
            // Try cache first
            Long agentId = (Long) redisTemplate.opsForValue().get(cacheKey);
            if (agentId != null) {
                log.debug("Cache hit for property {} -> agent {}", propertyId, agentId);
                return agentRepository.findById(agentId);
            }
        } catch (Exception e) {
            log.warn("Cache read failed for property {}: {}", propertyId, e.getMessage());
        }

        // Cache miss - query database
        log.debug("Cache miss for property {}, querying database", propertyId);
        Optional<PropertyAgent> propertyAgent = propertyAgentRepository
                .findActiveByPropertyId(propertyId);

        if (propertyAgent.isPresent()) {
            Agent agent = propertyAgent.get().getAgent();
            // Cache the result
            cachePropertyAgentMapping(propertyId, agent.getId());
            return Optional.of(agent);
        }

        return Optional.empty();
    }

    /**
     * Get properties assigned to an agent (cache-first approach)
     */
    @SuppressWarnings("unchecked")
    public List<PropertyAgent> getPropertiesForAgent(Long agentId) {
        String cacheKey = CACHE_PREFIX + agentId;

        try {
            // Try cache first
            List<PropertyAgent> cached = (List<PropertyAgent>) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("Cache hit for agent {} properties", agentId);
                return cached;
            }
        } catch (Exception e) {
            log.warn("Cache read failed for agent {}: {}", agentId, e.getMessage());
        }

        // Cache miss - query database
        log.debug("Cache miss for agent {}, querying database", agentId);
        List<PropertyAgent> properties = propertyAgentRepository.findActiveByAgentId(agentId);

        // Cache the result
        cacheAgentProperties(agentId, properties);

        return properties;
    }

    /**
     * Cache property -> agent mapping
     */
    public void cachePropertyAgentMapping(Long propertyId, Long agentId) {
        String cacheKey = AGENT_CACHE_PREFIX + propertyId;
        try {
            redisTemplate.opsForValue().set(cacheKey, agentId, CACHE_TTL_HOURS, TimeUnit.HOURS);
            log.debug("Cached property {} -> agent {}", propertyId, agentId);
        } catch (Exception e) {
            log.warn("Failed to cache property-agent mapping: {}", e.getMessage());
        }
    }

    /**
     * Cache agent -> properties mapping
     */
    public void cacheAgentProperties(Long agentId, List<PropertyAgent> properties) {
        String cacheKey = CACHE_PREFIX + agentId;
        try {
            redisTemplate.opsForValue().set(cacheKey, properties, CACHE_TTL_HOURS, TimeUnit.HOURS);
            log.debug("Cached agent {} properties ({} items)", agentId, properties.size());
        } catch (Exception e) {
            log.warn("Failed to cache agent properties: {}", e.getMessage());
        }
    }

    /**
     * Invalidate cache when agent assignment changes
     */
    public void invalidatePropertyAgentCache(Long propertyId, Long agentId) {
        try {
            // Invalidate property -> agent mapping
            String propertyKey = AGENT_CACHE_PREFIX + propertyId;
            redisTemplate.delete(propertyKey);

            // Invalidate agent -> properties mapping
            String agentKey = CACHE_PREFIX + agentId;
            redisTemplate.delete(agentKey);

            log.info("Invalidated cache for property {} and agent {}", propertyId, agentId);
        } catch (Exception e) {
            log.warn("Failed to invalidate cache: {}", e.getMessage());
        }
    }

    /**
     * Invalidate all agent caches (e.g., when agent is deactivated)
     */
    public void invalidateAgentCache(Long agentId) {
        try {
            // Get all properties for this agent first
            List<PropertyAgent> properties = propertyAgentRepository.findActiveByAgentId(agentId);

            // Invalidate each property -> agent mapping
            for (PropertyAgent pa : properties) {
                String propertyKey = AGENT_CACHE_PREFIX + pa.getProperty().getId();
                redisTemplate.delete(propertyKey);
            }

            // Invalidate agent -> properties mapping
            String agentKey = CACHE_PREFIX + agentId;
            redisTemplate.delete(agentKey);

            log.info("Invalidated all caches for agent {}", agentId);
        } catch (Exception e) {
            log.warn("Failed to invalidate agent cache: {}", e.getMessage());
        }
    }

    /**
     * Warm cache for active agents (called at startup or scheduled)
     */
    public void warmCacheForActiveAgents() {
        log.info("Starting cache warm-up for active agents");
        try {
            List<Agent> activeAgents = agentRepository.findAllActiveAgents();
            int count = 0;

            for (Agent agent : activeAgents) {
                List<PropertyAgent> properties = propertyAgentRepository.findActiveByAgentId(agent.getId());
                cacheAgentProperties(agent.getId(), properties);

                for (PropertyAgent pa : properties) {
                    cachePropertyAgentMapping(pa.getProperty().getId(), agent.getId());
                }
                count++;
            }

            log.info("Cache warm-up complete: {} agents cached", count);
        } catch (Exception e) {
            log.error("Cache warm-up failed: {}", e.getMessage());
        }
    }
}
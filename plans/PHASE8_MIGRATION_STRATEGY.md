# PHASE 8 — MIGRATION STRATEGY

**Status:** 🔄 IN PROGRESS  
**Date:** 2026-03-28

---

## Executive Summary

Phase 8 defines the migration strategy for transitioning from the existing landlord↔tenant system to the new agent-based system while maintaining backward compatibility and zero downtime.

---

## 8.1 Migration Principles

| Principle | Description |
|-----------|-------------|
| **Zero Downtime** | System remains operational during migration |
| **Backward Compatible** | Old chats continue working |
| **Gradual Rollout** | Feature flags control activation |
| **Rollback Ready** | Can revert at any point |
| **Data Integrity** | No data loss during migration |

---

## 8.2 Existing Data Analysis

### Current State:
```
conversations:
  - user1_id = landlord_id
  - user2_id = tenant_id
  - agent_id = NULL (doesn't exist yet)

swipe_matches:
  - landlord_id + tenant_id + property_id
  - No agent reference

users:
  - roles: TENANT, LANDLORD, ADMIN
  - AGENT role exists but rarely used
```

### Data to Migrate:
| Data Type | Count (est.) | Action |
|-----------|-------------|--------|
| Active conversations | ~5,000 | Keep as-is |
| Active matches | ~2,000 | Keep as-is |
| Properties without agent | ~500 | Assign default |
| Users with AGENT role | ~50 | Activate |

---

## 8.3 Migration Strategy

### STRATEGY: Parallel Running with Feature Flag

```
OLD SYSTEM                    NEW SYSTEM
──────────                    ──────────
landlord ↔ tenant             tenant ↔ agent
      │                             │
      ▼                             ▼
conversations                 conversations
(agent_id = NULL)             (agent_id = SET)

      │                             │
      └──────────┬──────────────────┘
                 │
                 ▼
       FEATURE FLAG: agent.system.enabled

IF enabled:
  → New matches use agent routing
  → New conversations have agent_id

IF disabled:
  → Legacy landlord↔tenant routing
  → Old conversations work as-is
```

---

## 8.4 Chat Migration Strategy

### Approach: NO MIGRATION OF EXISTING CHATS

**Why:**
1. Existing chats are between landlord↔tenant directly
2. Changing conversation participants would break chat history
3. Old chats may reference landlord-specific information
4. Risk of data corruption is too high

**Implementation:**
```sql
-- Old conversations: agent_id = NULL (legacy)
-- New conversations: agent_id = NOT NULL (agent-based)
-- Both types coexist in same table
```

**Code Logic:**
```java
// In MatchService.createConversation()
if (agent != null) {
    // NEW: Agent-based conversation
    conversation.setAgent(agent);
    conversation.setUser1(agent.getUser());
    conversation.setUser2(tenant);
} else {
    // LEGACY: Direct landlord-tenant
    conversation.setAgent(null);
    conversation.setUser1(landlord);
    conversation.setUser2(tenant);
}
```

**Result:**
- ✅ Old chats: Continue working (agent_id = NULL)
- ✅ New chats: Use agent routing (agent_id = SET)
- ✅ No data migration needed
- ✅ Zero downtime

---

## 8.5 Data Backfill Strategy

### Properties Without Agent

**Problem:** Existing properties may not have agents assigned.

**Solution:**
```sql
-- Find properties without active agents
SELECT p.id, p.landlord_id, p.title
FROM properties p
LEFT JOIN property_agents pa ON p.id = pa.property_id AND pa.is_active = TRUE
WHERE pa.id IS NULL AND p.is_available = TRUE;
```

**Backfill Script:**
```java
// AgentBackfillService.java
@Service
public class AgentBackfillService {
    
    @Transactional
    public void backfillAgents() {
        // 1. Find all active properties without agents
        List<Property> propertiesWithoutAgent = propertyRepository
            .findPropertiesWithoutActiveAgent();
        
        for (Property property : propertiesWithoutAgent) {
            User landlord = property.getLandlord();
            Optional<User> agentUser = userRepository
                .findByRoleAndEmail(UserRole.AGENT, landlord.getEmail());
            
            if (agentUser.isPresent()) {
                // Assign landlord's agent account to property
                Agent agent = agentRepository.findByUser(agentUser.get());
                agentService.assignAgentToProperty(property.getId(), agent.getId(), landlord.getId());
            } else {
                // Create agent account for landlord
                Agent agent = agentService.createAgentFromLandlord(landlord);
                agentService.assignAgentToProperty(property.getId(), agent.getId(), landlord.getId());
            }
        }
        
        log.info("Backfill complete: {} properties assigned agents", propertiesWithoutAgent.size());
    }
}
```

**Execution:**
```bash
# Run backfill migration
./mvnw spring-boot:run -Dspring-boot.run.arguments=--backfill-agents=true
```

---

## 8.6 Feature Flag Configuration

### application.properties:
```properties
# Agent System Feature Flag
feature.agent-system.enabled=${AGENT_SYSTEM_ENABLED:false}

# When TRUE:
# - New matches route through agents
# - New conversations have agent_id set
# - Appointment system active

# When FALSE (default):
# - Legacy landlord↔tenant routing
# - Old conversations work as-is
# - Appointments disabled
```

### Code Usage:
```java
@Value("${feature.agent-system.enabled:false}")
private boolean agentSystemEnabled;

// In MatchService
if (agentSystemEnabled && agent != null) {
    createAgentConversation(match, agent, tenant);
} else {
    createLegacyConversation(match, landlord, tenant);
}
```

---

## 8.7 Rollout Strategy

### Phase 1: Internal Testing (Week 1)
```
- Enable AGENT_SYSTEM_ENABLED=true in dev environment
- Test with synthetic data
- Verify all edge cases
- Load test concurrent appointments
- Verify rollback works
```

### Phase 2: Staging Deployment (Week 2)
```
- Deploy to staging with feature flag ON
- Run integration tests
- Verify backward compatibility
- Test with production-like data volume
- Monitor error rates
```

### Phase 3: Production Soft Launch (Week 3-4)
```
- Deploy to production with feature flag OFF
- Run backfill script for agent assignment
- Enable for 10% of new matches
- Monitor metrics for 48 hours
- If OK → increase to 50%
- If OK → increase to 100%
```

### Phase 4: Full Rollout (Week 5-6)
```
- Feature flag ON for all new matches
- Monitor for 1 week
- If stable → remove feature flag
- If issues → rollback to OFF
```

### Rollback Plan:
```sql
-- Emergency rollback: Disable agent system
UPDATE properties 
SET updated_at = NOW() 
WHERE id IN (SELECT property_id FROM property_agents WHERE is_active = TRUE);

-- Revert conversations created in last hour
UPDATE conversations 
SET agent_id = NULL 
WHERE agent_id IS NOT NULL 
AND created_at > NOW() - INTERVAL '1 hour';
```

---

## 8.8 Implementation Steps

### Step 1: Database Preparation
```bash
# Run V22 migration (adds agent system tables)
./mvnw flyway:migrate

# Run V23 migration (adds constraints)
./mvnw flyway:migrate
```

### Step 2: Deploy Backend
```bash
# Deploy new backend code
# Feature flag: AGENT_SYSTEM_ENABLED=false (safe)
git pull origin main
./mvnw clean package -DskipTests
java -jar househunt.jar
```

### Step 3: Run Backfill
```bash
# Assign agents to existing properties
./mvnw spring-boot:run -Dspring-boot.run.arguments=--backfill-agents

# Verify
mysql -e "SELECT COUNT(*) FROM property_agents WHERE is_active = TRUE"
```

### Step 4: Deploy Frontend
```bash
# Deploy new UI pages
# Old pages still work (backward compatible)
cp -r webapp/* /var/www/html/
```

### Step 5: Enable Feature Flag
```bash
# Staging first
export AGENT_SYSTEM_ENABLED=true
./mvnw spring-boot:run

# Verify
curl -X POST /api/appointments -d '{"tenantId":1,"propertyId":1,...}'
# Should create appointment with agent
```

### Step 6: Production Rollout
```bash
# Enable for 10% of traffic
export AGENT_SYSTEM_ENABLED=true
export AGENT_ROLLOUT_PERCENTAGE=10

# Monitor
watch -n 60 'curl -s /api/health | jq .'

# Increase if stable
export AGENT_ROLLOUT_PERCENTAGE=50
export AGENT_ROLLOUT_PERCENTAGE=100
```

---

## 8.9 Monitoring During Migration

### Key Metrics:
```sql
-- Legacy vs new conversations
SELECT 
    CASE WHEN agent_id IS NULL THEN 'Legacy' ELSE 'Agent' END as type,
    COUNT(*) as count
FROM conversations
WHERE created_at > NOW() - INTERVAL '7 days'
GROUP BY (agent_id IS NULL);

-- Appointment creation rate
SELECT DATE(created_at), COUNT(*) 
FROM appointments 
WHERE created_at > NOW() - INTERVAL '7 days'
GROUP BY DATE(created_at);
```

### Alerts:
```yaml
# Alert: High appointment creation failure rate
- alert: AppointmentCreationFailureRate
  expr: rate(appointment_creation_failed_total[5m]) > 0.1
  annotations:
    summary: "High appointment creation failure rate"
```

---

## 8.10 Rollback Procedures

### Scenario 1: High Error Rate
```bash
# Immediate rollback
export AGENT_SYSTEM_ENABLED=false
./mvnw spring-boot:run

# Monitor - error rate should drop to 0 for new matches
```

### Scenario 2: Data Corruption
```sql
-- Revert conversations created after feature enable
UPDATE conversations 
SET agent_id = NULL 
WHERE agent_id IS NOT NULL 
AND created_at > '2026-03-28 00:00:00';

-- Remove appointments created after feature enable
DELETE FROM appointments 
WHERE created_at > '2026-03-28 00:00:00';
```

---

## 8.11 Success Criteria

| Metric | Target | Measurement |
|--------|--------|-------------|
| Appointment creation success rate | > 95% | `successful_creations / total_attempts` |
| Chat message delivery rate | > 99% | `delivered / sent` |
| System uptime | > 99.9% | Health endpoint monitoring |
| Error rate (new matches) | < 1% | Error logs |
| Backward compatibility | 100% | Old chats still accessible |
| Cache hit rate | > 80% | Redis metrics |

---

## 8.12 Timeline

| Week | Milestone | Status |
|------|-----------|--------|
| 1 | Internal testing complete | ⬜ |
| 2 | Staging deployment | ⬜ |
| 3 | Production soft launch (10%) | ⬜ |
| 4 | Production expansion (50%) | ⬜ |
| 5 | Full rollout (100%) | ⬜ |
| 6 | Monitoring & stabilization | ⬜ |

---

## Phase 8 Complete. Ready for implementation upon approval.

# PHASE 1 — IMPACT ANALYSIS REPORT
## HouseHunt Agent Layer + Appointment Scheduling System

**Date:** 2026-03-28
**Architect:** Senior System Architect
**Status:** MANDATORY FIRST STEP — COMPLETE

---

## EXECUTIVE SUMMARY

This analysis identifies all modules, services, database structures, and UI components that will be affected by introducing an **Agent layer** that replaces direct tenant↔landlord communication with **tenant↔agent** communication, plus a new **appointment scheduling system**.

**Overall Impact Level: HIGH** — This is a fundamental architectural change that touches:
- 3 core services (MatchService, WhatsApp notifications, event system)
- 2 database tables (conversations, swipe_matches)
- 4 UI pages (tenant chat, landlord chat, landlord dashboard, admin panel)
- 1 new enum (UserRole.AGENT)
- 3 new tables (agents, property_agents, appointments)

---

## 1. MODULES AFFECTED

### 1.1 CHAT SYSTEM — 🔴 HIGH IMPACT

**Current State:**
- `conversations` table: `user1_id`, `user2_id` (landlord ↔ tenant)
- `messages` table: linked to conversation
- Tenant chat UI: shows landlord name/avatar
- Landlord chat UI: shows tenant name/avatar

**What Changes:**
| Component | Current | New |
|-----------|---------|-----|
| Conversation participants | landlord ↔ tenant | tenant ↔ agent |
| Conversation.user1 | landlord | agent (or tenant) |
| Conversation.user2 | tenant | agent (or tenant) |
| Tenant chat header | "Chat with landlord" | "Chat with [Agent Name]" |
| Landlord chat | Full chat UI | Summary/status view only |
| Message routing | tenant ↔ landlord | tenant ↔ agent |

**Risks:**
- Existing conversations with landlord↔tenant pairs become orphaned
- Need migration strategy for existing chat data
- WebSocket channels need rerouting

---

### 1.2 MATCH SYSTEM — 🟡 MEDIUM IMPACT

**Current State:**
- `SwipeMatch` entity: `landlord_id`, `tenant_id`, `property_id`
- `MatchService.createMatch()`: creates match + conversation
- `MatchEventListener`: handles post-match actions

**What Changes:**
| Component | Current | New |
|-----------|---------|-----|
| Match creation | Creates landlord↔tenant conversation | Creates tenant↔agent conversation |
| MatchService.createConversation() | Links landlord to tenant | Links agent to tenant |
| MatchEventListener | Publishes notification to landlord+tenant | Publishes notification to agent+tenant |
| WhatsApp notification recipient | landlord email/name | agent email/name |

**Risks:**
- MatchService.createConversation() must fetch agent from property_agents table
- Need fallback logic if no agent assigned to property
- MatchCreatedEvent structure needs new fields (agent_id)

---

### 1.3 NOTIFICATION SYSTEM (WhatsApp) — 🟡 MEDIUM IMPACT

**Current State:**
- `MatchCreatedEvent`: `landlordId`, `tenantId`, `matchId`, `landlordName`, `tenantName`
- WhatsApp messages sent to landlord and tenant on match

**What Changes:**
| Component | Current | New |
|-----------|---------|-----|
| Match notification recipients | landlord + tenant | agent + tenant |
| New match message to tenant | "You matched with landlord [name]" | "You matched with agent [name] for [property]" |
| New match message to landlord | "You matched with tenant [name]" | REMOVED (landlord sees summary) |
| New match message to agent | N/A | "New match: tenant [name] for [property]" |
| Appointment notifications | N/A | New: confirmation, rejection, reschedule |

**Risks:**
- Message templates need updating
- Need new NotificationType enum values (APPOINTMENT_REQUEST, APPOINTMENT_CONFIRMED, etc.)
- Agent must have whatsapp_number configured

---

### 1.4 UI FLOWS — 🔴 HIGH IMPACT

**Current State:**
- Tenant chat: sidebar shows landlord conversations
- Landlord chat: sidebar shows tenant conversations
- Both have identical chat interface

**What Changes:**

#### Tenant UI:
| Component | Current | New |
|-----------|---------|-----|
| Chat sidebar | "John Smith (Landlord)" | "Sarah Agent - [Property Name]" |
| Chat header | "Chat with John Smith" | "Chat with Sarah Agent" |
| Chat avatar | Landlord initials | Agent initials |
| Chat status | "Online" | "Online" + "Your agent for 123 Main St" |
| New button | None | "Schedule Viewing" button |
| New screen | None | Appointment booking modal |

#### Landlord UI:
| Component | Current | New |
|-----------|---------|-----|
| Chat page | Full chat interface | REMOVE or repurpose |
| Dashboard | Basic stats | ADD: Viewing pipeline, appointment calendar |
| Matches page | Shows matches | ADD: Agent activity summary |
| New page | None | Viewing pipeline dashboard |

#### Agent UI (NEW):
| Component | Current | New |
|-----------|---------|-----|
| Dashboard | N/A | Assigned properties, pending appointments, active chats |
| Chat page | N/A | Multi-tenant chat interface |
| Appointments page | N/A | Calendar view, accept/reject/reschedule |

#### Admin UI:
| Component | Current | New |
|-----------|---------|-----|
| Property management | Basic CRUD | ADD: Assign agent dropdown |
| New page | None | Agent management (CRUD) |

**Risks:**
- Landlord loses direct communication channel — may cause resistance
- Need clear UX messaging explaining new flow
- Agent onboarding flow needed

---

### 1.5 USER ROLES — 🟡 MEDIUM IMPACT

**Current State:**
- `UserRole` enum: `TENANT`, `LANDLORD`, `ADMIN`

**What Changes:**
- Add `AGENT` to `UserRole` enum
- Agent is a User with role=AGENT + agent profile data
- SecurityConfig needs new role-based access rules
- JWT token claims include agent role

**Risks:**
- Role-based authorization in SecurityConfig needs update
- Existing role checks in services may break
- Agent registration flow needed

---

### 1.6 PROPERTY SYSTEM — 🟢 LOW IMPACT

**Current State:**
- `properties` table: owned by landlord
- No agent assignment

**What Changes:**
- Add `property_agents` junction table
- Property entity: add transient `assignedAgent` field
- PropertyService: add method to assign/get agent

**Risks:**
- Properties without assigned agents need fallback handling

---

## 2. BACKWARD COMPATIBILITY RISKS

### 2.1 EXISTING CHAT DATA

**Risk:** Current conversations link landlord↔tenant directly via `user1_id`/`user2_id`.

**Impact:**
- If we change conversation semantics, existing chats become semantically incorrect
- A conversation that was "tenant chats with landlord" becomes ambiguous

**Mitigation Options:**
1. **Option A (Recommended):** Add `agent_id` column to conversations table. New conversations use agent_id; old conversations remain valid with user1/user2 as landlord/tenant. Keep old chats read-only or archived.
2. **Option B:** Migrate all existing conversations to new format (risky, data loss potential)
3. **Option C:** Create new conversations table (v2) and deprecate old one

### 2.2 MATCH FLOW

**Risk:** Existing matches that were created before agent system will have no agent assigned.

**Impact:**
- Chats for those matches won't have agent context
- Can't schedule appointments for old matches

**Mitigation:**
- Backfill script to assign default agents to existing active matches
- Feature flag: old matches continue with landlord chat; new matches use agent chat
- Gradual rollout: only new matches after deployment use agent system

### 2.3 WHATSAPP NOTIFICATIONS

**Risk:** Existing WhatsApp message templates reference landlord names.

**Impact:**
- Old notification templates become incorrect
- Need new templates for agent-based notifications

**Mitigation:**
- Create new template versions
- Keep old templates for backward compatibility
- Gradual template migration

### 2.4 API CONTRACTS

**Risk:** External integrations may depend on current chat API responses that include landlord info.

**Impact:**
- Breaking change in API response structure

**Mitigation:**
- API versioning (v1 = old, v2 = agent-based)
- Deprecation warnings in v1 responses
- 6-month migration window

---

## 3. COMPONENTS TO MODIFY

| # | Component | File Path | Change Type | Priority |
|---|-----------|-----------|-------------|----------|
| 1 | UserRole enum | `model/enums/UserRole.java` | ADD: AGENT | P0 |
| 2 | Agent entity | `model/entity/Agent.java` | CREATE | P0 |
| 3 | PropertyAgent entity | `model/entity/PropertyAgent.java` | CREATE | P0 |
| 4 | Appointment entity | `model/entity/Appointment.java` | CREATE | P0 |
| 5 | AppointmentStatus enum | `model/enums/AppointmentStatus.java` | CREATE | P0 |
| 6 | Conversation entity | `model/entity/Conversation.java` | MODIFY: add agent_id | P0 |
| 7 | MatchService | `service/MatchService.java` | MODIFY: agent routing | P0 |
| 8 | MatchEventListener | `listener/MatchEventListener.java` | MODIFY: agent notifications | P0 |
| 9 | EventPublisherService | `service/EventPublisherService.java` | MODIFY: agent event fields | P1 |
| 10 | WhatsAppService | `service/WhatsAppService.java` | MODIFY: agent recipients | P1 |
| 11 | NotificationType enum | `model/enums/NotificationType.java` | ADD: appointment types | P1 |
| 12 | Tenant chat UI | `webapp/tenant/chat.html` | MODIFY: show agent | P0 |
| 13 | Landlord chat UI | `webapp/landlord/chat.html` | MODIFY: summary view | P1 |
| 14 | Landlord dashboard | `webapp/landlord/dashboard.html` | MODIFY: add pipeline | P1 |
| 15 | Admin UI | (new page) | CREATE: agent management | P1 |
| 16 | Agent dashboard | (new page) | CREATE | P1 |
| 17 | SecurityConfig | `config/SecurityConfig.java` | MODIFY: AGENT role | P0 |
| 18 | Database migration | `db/migration/V22__agent_system.sql` | CREATE | P0 |

---

## 4. COMPONENTS TO CREATE

| # | Component | Purpose | Dependencies |
|---|-----------|---------|--------------|
| 1 | `agents` table | Store agent profiles | users table |
| 2 | `property_agents` table | Link agents to properties | agents, properties |
| 3 | `appointments` table | Store viewing appointments | tenant, agent, property |
| 4 | AgentService | Business logic for agents | AgentRepository |
| 5 | AppointmentService | Scheduling logic | AppointmentRepository |
| 6 | AgentController | REST APIs for agents | AgentService |
| 7 | AppointmentController | REST APIs for appointments | AppointmentService |
| 8 | AgentRepository | Data access for agents | agents table |
| 9 | AppointmentRepository | Data access for appointments | appointments table |
| 10 | PropertyAgentRepository | Data access for property_agents | property_agents table |

---

## 5. COMPONENTS TO DEPRECATE

| # | Component | Reason | Timeline |
|---|-----------|--------|----------|
| 1 | Landlord direct chat | Replaced by agent chat | 3 months |
| 2 | Landlord↔tenant conversation creation | Replaced by agent↔tenant | Immediate |
| 3 | Old WhatsApp templates (landlord-based) | Replaced by agent-based | 1 month |

---

## 6. MIGRATION STRATEGY OVERVIEW

### Phase A: Database Preparation
1. Create new tables (agents, property_agents, appointments)
2. Add agent_id to conversations table (nullable)
3. Add agent-related columns to users table

### Phase B: Backfill
1. Create default agent accounts for existing landlords
2. Assign default agents to existing properties
3. Migrate active match conversations to agent-based (optional)

### Phase C: Feature Flag Rollout
1. Deploy code with feature flag disabled
2. Enable for new users first
3. Enable for existing users gradually
4. Monitor error rates and rollback if needed

### Phase D: Cleanup
1. Remove old conversation creation logic
2. Archive old landlord↔tenant chats
3. Remove deprecated code

---

## 7. RISK MATRIX

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| Existing chats break | Medium | High | Add agent_id column, keep old chats valid |
| Landlord resistance | High | Medium | Clear UX messaging, summary dashboard |
| Agent overload | Medium | Medium | Load balancing, max appointments per agent |
| No agent assigned | Low | High | Fallback to landlord, admin alerts |
| Double booking | Low | High | Pessimistic locking on time slots |
| WhatsApp rate limits | Medium | Low | Existing rate limiting handles this |
| API breaking changes | Medium | Medium | API versioning, deprecation period |

---

## 8. ESTIMATED EFFORT

| Phase | Effort (days) | Team |
|-------|---------------|------|
| Database schema | 2 | Backend |
| Agent entity + service | 3 | Backend |
| Appointment system | 4 | Backend |
| Match flow refactor | 3 | Backend |
| Chat system update | 3 | Backend + Frontend |
| WhatsApp notification update | 2 | Backend |
| Tenant UI updates | 3 | Frontend |
| Agent UI (new) | 5 | Frontend |
| Landlord UI updates | 3 | Frontend |
| Admin UI updates | 2 | Frontend |
| Testing + QA | 5 | QA |
| Migration + deployment | 3 | DevOps |
| **TOTAL** | **38 days** | **Full team** |

---

## 9. DECISION POINTS

### Decision 1: Agent Role Model
**Option A:** Agent is a separate entity with its own profile
**Option B:** Agent is a User with role=AGENT + extended profile
**Recommendation:** Option B — reuses existing auth, JWT, security infrastructure

### Decision 2: Conversation Ownership
**Option A:** One agent per property, all tenant chats go to that agent
**Option B:** Agent assigned per match (more flexible)
**Recommendation:** Option A — simpler, matches real-world brokerage model

### Decision 3: Landlord Chat Access
**Option A:** Landlord loses chat access entirely
**Option B:** Landlord sees read-only chat history
**Option C:** Landlord can see but not send messages
**Recommendation:** Option B — preserves transparency without direct communication

### Decision 4: Migration Strategy
**Option A:** Hard cutover (all at once)
**Option B:** Gradual rollout with feature flags
**Option C:** Parallel systems (old + new running simultaneously)
**Recommendation:** Option B — safest for production

---

## 10. NEXT STEPS

1. ✅ Review and approve this impact analysis
2. Proceed to Phase 2: Database Refactor & Extension
3. Set up feature flags in configuration
4. Create agent registration flow
5. Begin database migration scripts

---

**APPROVAL REQUIRED** before proceeding to Phase 2.

**Document Version:** 1.0
**Last Updated:** 2026-03-28
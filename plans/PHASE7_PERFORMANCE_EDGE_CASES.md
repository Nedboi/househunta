# PHASE 7 — PERFORMANCE & EDGE CASES

**Status:** 🔄 IN PROGRESS  
**Date:** 2026-03-28

---

## Overview

Phase 7 addresses critical production concerns: concurrent appointment handling, agent availability, notification reliability, caching, rate limiting, and edge case management.

---

## 7.1 Edge Cases Identified

### Critical Edge Cases
| # | Edge Case | Impact | Priority |
|---|-----------|--------|----------|
| 1 | No agent assigned to property | Tenant cannot book | 🔴 Critical |
| 2 | Double booking (concurrent requests) | Data corruption | 🔴 Critical |
| 3 | Agent overload (>max appointments/day) | Service degradation | 🟡 High |
| 4 | Tenant cancels confirmed appointment | Agent schedule gap | 🟡 High |
| 5 | Agent becomes unavailable | Appointments orphaned | 🟡 High |
| 6 | WhatsApp notification fails | User not informed | 🟡 High |
| 7 | Property deleted with active appointments | Data integrity | 🟠 Medium |
| 8 | Agent deleted with active appointments | Data integrity | 🟠 Medium |

---

## 7.2 Implementation Plan

### 7.2.1 Fallback Logic — No Agent Assigned
**Problem:** Tenant tries to book appointment but property has no agent.

**Solution:**
```
Tenant clicks "Schedule Viewing"
    ↓
AppointmentService.createAppointment()
    ↓
PropertyAgentRepository.findActiveByPropertyId(propertyId)
    ↓
IF no agent:
  → Return error: "No agent assigned to this property"
  → UI shows: "Contact landlord directly" button
  → Fallback: Create conversation with landlord instead
```

### 7.2.2 Double Booking Prevention
**Problem:** Two tenants book same time slot simultaneously.

**Solution:**
- Database-level unique constraint on (agent_id, appointment_date, start_time)
- Pessimistic lock when checking availability
- Retry mechanism with exponential backoff

### 7.2.3 Agent Overload Protection
**Problem:** Agent gets too many appointments.

**Solution:**
- Check `agent.max_appointments_per_day` before creating
- Warn agent at 80% capacity
- Block new bookings at 100% capacity
- Allow agent to adjust max limit

### 7.2.4 Notification Retry
**Problem:** WhatsApp message fails to send.

**Solution:**
- Queue failed notifications in Redis
- Retry 3 times with exponential backoff (1s, 5s, 25s)
- Log failures for manual follow-up
- Fallback: In-app notification

### 7.2.5 Agent-Property Cache
**Problem:** Repeated DB queries for agent-property mapping.

**Solution:**
- Cache property→agent mapping in Redis
- TTL: 1 hour
- Invalidate on agent assignment change
- Cache-aside pattern

### 7.2.6 Rate Limiting
**Problem:** Tenant spam-creates appointments.

**Solution:**
- Max 5 appointment requests per tenant per day
- Max 3 pending appointments per tenant
- Rate limit: 1 request per minute per tenant

---

## 7.3 Files to Create/Modify

| File | Action | Purpose |
|------|--------|---------|
| `AppointmentService.java` | MODIFY | Add concurrency control, rate limiting |
| `AgentService.java` | MODIFY | Add availability checking |
| `WhatsAppService.java` | MODIFY | Add retry mechanism |
| `AgentPropertyCacheService.java` | CREATE | Cache agent-property mappings |
| `AppointmentConflictException.java` | CREATE | Custom exception for conflicts |
| `AgentOverloadException.java` | CREATE | Custom exception for overload |
| `RateLimitExceededException.java` | CREATE | Custom exception for rate limits |
| `V23__appointment_constraints.sql` | CREATE | DB constraints for double-booking |

---

**Phase 7 in progress...**
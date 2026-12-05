# PHASE 5 — UI/UX REFACTOR PLAN

**Status:** 🔄 IN PROGRESS
**Date:** 2026-03-28

---

## Overview

This phase implements the frontend changes to support the agent layer and appointment scheduling system. The system is a **mobile-first SPA** using HTML, CSS, and JavaScript.

---

## 1. TENANT UI UPDATES

### 1.1 Chat Screen (`webapp/tenant/chat.html`)
**Changes Required:**
- Replace "Chat with landlord" → "Chat with [Agent Name]"
- Show agent avatar instead of landlord avatar
- Add "Your agent for [Property Name]" subtitle
- Add "Schedule Viewing" button in chat header
- Update conversation list to show agent names

### 1.2 Property Details (`webapp/tenant/property-details.html`)
**Changes Required:**
- Add "Schedule Viewing" button (primary CTA)
- Show assigned agent info card
- Link to agent chat

### 1.3 NEW: Appointment Booking Modal
**New Component:**
- Date picker (calendar view)
- Time slot selector (available slots from API)
- Optional notes textarea
- Confirm/Cancel buttons
- Shows agent name and property title

### 1.4 NEW: Appointments Page (`webapp/tenant/appointments.html`)
**New Page:**
- List of upcoming appointments
- Status badges (Pending, Confirmed, Cancelled)
- Cancel/Reschedule actions
- Property and agent info

---

## 2. AGENT UI (NEW ROLE)

### 2.1 Agent Dashboard (`webapp/agent/dashboard.html`)
**New Page:**
- Stats cards: Assigned properties, Pending appointments, Active chats
- Recent activity feed
- Quick actions

### 2.2 Agent Chat (`webapp/agent/chat.html`)
**New Page:**
- Multi-tenant conversation list
- Chat interface (similar to tenant chat)
- Quick reply templates

### 2.3 Agent Appointments (`webapp/agent/appointments.html`)
**New Page:**
- Calendar view of appointments
- Pending appointments list
- Confirm/Reject/Reschedule actions
- Daily schedule view

---

## 3. LANDLORD UI UPDATES

### 3.1 Dashboard (`webapp/landlord/dashboard.html`)
**Changes:**
- Remove direct chat access
- Add "Viewing Pipeline" section
- Show appointment statistics
- Agent activity summary

### 3.2 Remove Chat Page
**Action:**
- Remove or repurpose `webapp/landlord/chat.html`
- Redirect to dashboard with messaging info

---

## 4. ADMIN UI UPDATES

### 4.1 Agent Management (New Section)
**New Pages:**
- Agent list with status
- Create/Edit agent form
- Assign agent to property dropdown
- Verify/Deactivate actions

---

## 5. SHARED COMPONENTS

### 5.1 Appointment Status Badge
**Component:**
- Pending (yellow)
- Confirmed (green)
- Cancelled (red)
- Completed (blue)
- No-show (gray)

### 5.2 Agent Info Card
**Component:**
- Agent avatar
- Name and company
- Verified badge
- Contact button

### 5.3 Time Slot Picker
**Component:**
- Available slots grid
- Booked slots (disabled)
- Selected slot highlight

---

## Implementation Order

1. ✅ Create shared CSS components (status badges, cards)
2. ✅ Update tenant chat.html (agent display)
3. ✅ Create appointment booking modal
4. ✅ Create tenant appointments page
5. ✅ Update tenant property-details.html
6. ✅ Create agent dashboard
7. ✅ Create agent chat interface
8. ✅ Create agent appointments page
9. ✅ Update landlord dashboard
10. ✅ Create admin agent management

---

## API Integration Points

### Tenant APIs:
- `GET /api/appointments/tenant/{tenantId}` — Get tenant appointments
- `POST /api/appointments` — Create appointment
- `PUT /api/appointments/{id}/cancel` — Cancel appointment
- `GET /api/agents/{agentId}` — Get agent info
- `GET /api/appointments/agent/{agentId}/available-slots` — Get available slots

### Agent APIs:
- `GET /api/agents/user/{userId}` — Get agent by user ID
- `GET /api/appointments/agent/{agentId}` — Get agent appointments
- `PUT /api/appointments/{id}/confirm` — Confirm appointment
- `PUT /api/appointments/{id}/reject` — Reject appointment

### Admin APIs:
- `GET /api/agents` — List all agents
- `POST /api/agents/register` — Register new agent
- `POST /api/agents/assign` — Assign agent to property

---

## Mobile-First Design Principles

- Touch-friendly buttons (min 44px tap target)
- Bottom navigation for mobile
- Swipe gestures for actions
- Responsive grid layouts
- Dark mode support
- Offline-capable with service worker

---

**Ready to begin implementation.**
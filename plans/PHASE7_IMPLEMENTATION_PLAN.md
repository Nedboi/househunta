# PHASE 7: Implementation Plan

## HouseHunt - Sprint-Based Development Guide

**Project:** HouseHunt - Tinder-style Real Estate Matching Platform  
**Phase:** 7 - Implementation  
**Last Updated:** 2026-03-25

---

## Overview

This document outlines the implementation plan for PHASE 7 of the HouseHunt project. Based on the system architecture (PHASE1), database design (PHASE2), and API specification (PHASE4), this plan breaks down the development into 6 logical sprints.

### Current System Status

| Component | Status | Notes |
|-----------|--------|-------|
| Authentication | ✅ Implemented | JWT-based auth with role support |
| Security Config | ✅ Implemented | Spring Security with JWT filter |
| User Entity | ✅ Implemented | User with TENANT/LANDLORD roles |
| Tenant Profile Entity | ✅ Implemented | Full profile attributes |
| Landlord Profile Entity | ✅ Implemented | Business profile support |
| Property Entity | ✅ Implemented | Full property attributes |
| Landlord Preference Entity | ✅ Implemented | Filtering criteria |
| Swipe Action Entity | ✅ Implemented | LEFT/RIGHT swipe tracking |
| Swipe Match Entity | ✅ Implemented | Match detection |
| Social Profile Entity | ✅ Implemented | Social media links |
| Location Entity | ✅ Implemented | Location-based filtering |
| Property Application Entity | ✅ Implemented | Application flow |
| Swipe Service | ✅ Implemented | Queue & matching logic |
| Swipe Controller | ✅ Implemented | REST endpoints |
| Property Service | ✅ Implemented | CRUD operations |
| Match Service | ✅ Implemented | Match management |
| Location Service | ✅ Implemented | Location management |
| Tenant Filtering Service | ✅ Implemented | Advanced filtering |
| WebSocket Config | ✅ Implemented | Real-time chat support |
| Frontend (Landlord) | ✅ Implemented | Dashboard, properties, swipe, chat |
| Frontend (Tenant) | ✅ Implemented | Profile, properties, onboarding |

### Components Still Needed

| Component | Priority | Description |
|-----------|----------|-------------|
| Tenant Controller | HIGH | Profile CRUD endpoints |
| Landlord Controller | HIGH | Profile CRUD endpoints |
| Property Controller | HIGH | Full property management |
| Application Controller | HIGH | Application flow management |
| Social Profile Controller | MEDIUM | Social link management |
| Chat Controller | HIGH | Messaging endpoints |
| Match Controller | MEDIUM | Match details endpoints |
| Frontend API Integration | HIGH | Connect UI to backend |
| Notification Service | MEDIUM | Push notifications |

---

## Sprint Breakdown

### Sprint 1: Auth + Roles Enhancement

**Duration:** 1 week  
**Goal:** Complete authentication system with full role-based access control

#### Tasks

##### Backend (3 days)
- [ ] 1.1 Enhance AuthService with profile creation on registration
  - Save TenantProfile when TENANT registers
  - Save LandlordProfile when LANDLORD registers
  - Add profile completeness scoring
  
- [ ] 1.2 Add token refresh mechanism
  - Implement refresh token endpoint
  - Add token expiration handling
  - Configure 24-hour token expiry
  
- [ ] 1.3 Enhance SecurityConfig
  - Add role-based endpoint access
  - Configure TENANT vs LANDLORD permissions
  - Add rate limiting for auth endpoints

##### Frontend (2 days)
- [ ] 1.4 Update login page to handle JWT storage
  - Store token in localStorage
  - Handle token expiration
  - Add auto-logout on token expiry
  
- [ ] 1.5 Add role-based routing
  - Redirect TENANT to tenant dashboard
  - Redirect LANDLORD to landlord dashboard
  - Protect routes by role

##### Testing (2 days)
- [ ] 1.6 Write unit tests for AuthService
- [ ] 1.7 Test role-based access control

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── service/AuthService.java (enhance)
├── security/SecurityConfig.java (enhance)
├── security/JwtTokenProvider.java (enhance)
webapp/
├── js/api.js (enhance auth methods)
├── index.html (enhance login)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/refresh | Refresh JWT token |
| POST | /api/auth/logout | Invalidate token |

---

### Sprint 2: Tenant Profiles + Social Linking

**Duration:** 1.5 weeks  
**Goal:** Complete tenant profile management and social media integration

#### Tasks

##### Backend (4 days)
- [ ] 2.1 Create TenantController
  - GET /api/v1/tenants/profile
  - PUT /api/v1/tenants/profile
  - POST /api/v1/tenants/profile/create
  
- [ ] 2.2 Create SocialProfileController
  - POST /api/v1/tenants/social-profile/add
  - PUT /api/v1/tenants/social-profile/update
  - DELETE /api/v1/tenants/social-profile/delete
  - GET /api/v1/tenants/social-profiles
  
- [ ] 2.3 Enhance TenantProfileRepository
  - Add search by criteria
  - Add pagination support
  
- [ ] 2.4 Add profile image upload support
  - Configure file storage
  - Add image URL field

##### Frontend (3 days)
- [ ] 2.5 Complete tenant/profile.html
  - Form for profile editing
  - Image upload UI
  - Profile completeness indicator
  
- [ ] 2.6 Complete tenant/social-profiles.html
  - Add/remove social links
  - Platform icons
  - Verification status display

##### Testing (2 days)
- [ ] 2.7 Write tests for TenantController
- [ ] 2.8 Test social profile CRUD

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── controller/TenantController.java (new)
├── controller/SocialProfileController.java (new)
├── repository/TenantProfileRepository.java (enhance)
webapp/tenant/
├── profile.html (complete)
├── social-profiles.html (complete)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/tenants/profile | Get tenant profile |
| PUT | /api/v1/tenants/profile | Update profile |
| POST | /api/v1/tenants/social-profile/add | Add social link |
| PUT | /api/v1/tenants/social-profile/update | Update link |
| DELETE | /api/v1/tenants/social-profile/delete | Remove link |
| GET | /api/v1/tenants/social-profiles | Get all links |

---

### Sprint 3: Property + Application

**Duration:** 1.5 weeks  
**Goal:** Complete property management and tenant application flow

#### Tasks

##### Backend (4 days)
- [ ] 3.1 Create LandlordController
  - GET /api/v1/landlords/profile
  - PUT /api/v1/landlords/profile
  - POST /api/v1/landlords/profile/create
  
- [ ] 3.2 Create PropertyController
  - GET /api/v1/landlords/properties
  - POST /api/v1/landlords/properties
  - PUT /api/v1/landlords/properties/{id}
  - DELETE /api/v1/landlords/properties/{id}
  - GET /api/properties (public listing)
  
- [ ] 3.3 Create ApplicationController
  - POST /api/v1/tenants/apply-property
  - GET /api/v1/tenants/applications
  - DELETE /api/v1/tenants/applications/{id}/withdraw
  - GET /api/v1/landlords/applications
  - PUT /api/v1/landlords/applications/{id}/status
  
- [ ] 3.4 Enhance PropertyService
  - Add property image handling
  - Add location association
  - Add availability status management

##### Frontend (3 days)
- [ ] 3.5 Complete landlord/properties.html
  - Property listing table
  - Add/edit property form
  - Image upload
  
- [ ] 3.6 Complete tenant/properties.html
  - Property search/browse
  - Property details view
  - Apply button
  
- [ ] 3.7 Add application status tracking
  - Show application status
  - Allow withdraw

##### Testing (2 days)
- [ ] 3.8 Write tests for PropertyController
- [ ] 3.9 Test application flow

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── controller/LandlordController.java (new)
├── controller/PropertyController.java (new)
├── controller/ApplicationController.java (new)
├── service/PropertyService.java (enhance)
webapp/landlord/
├── properties.html (complete)
webapp/tenant/
├── properties.html (complete)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/landlords/profile | Get landlord profile |
| PUT | /api/v1/landlords/profile | Update profile |
| GET | /api/v1/landlords/properties | List landlord properties |
| POST | /api/v1/landlords/properties | Create property |
| PUT | /api/v1/landlords/properties/{id} | Update property |
| DELETE | /api/v1/landlords/properties/{id} | Delete property |
| GET | /api/properties | Browse properties |
| POST | /api/v1/tenants/apply-property | Apply for property |
| GET | /api/v1/tenants/applications | Get tenant applications |
| DELETE | /api/v1/tenants/applications/{id}/withdraw | Withdraw application |
| GET | /api/v1/landlords/applications | Get landlord applications |
| PUT | /api/v1/landlords/applications/{id}/status | Update status |

---

### Sprint 4: Landlord Preference + Filtering Engine

**Duration:** 1.5 weeks  
**Goal:** Complete landlord preference management and tenant filtering

#### Tasks

##### Backend (4 days)
- [ ] 4.1 Create PreferenceController
  - POST /api/v1/landlords/preferences
  - PUT /api/v1/landlords/preferences/{id}
  - GET /api/v1/landlords/preferences
  
- [ ] 4.2 Enhance TenantFilteringService
  - Add composite filtering (multiple criteria)
  - Add match scoring algorithm
  - Add cache invalidation on preference change
  
- [ ] 4.3 Add location-based filtering
  - Integrate with existing LocationService
  - Filter by preferred locations
  - Add radius-based filtering
  
- [ ] 4.4 Add verification filtering
  - Filter by KYC status
  - Filter by social profile presence

##### Frontend (3 days)
- [ ] 4.5 Complete landlord/preferences.html
  - Preference form with all criteria
  - Property-specific preferences
  - Save/preview functionality
  
- [ ] 4.6 Add preference templates
  - Common preference presets
  - Copy from other properties

##### Testing (2 days)
- [ ] 4.7 Test filtering logic
- [ ] 4.8 Test preference CRUD

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── controller/PreferenceController.java (new)
├── service/TenantFilteringService.java (enhance)
webapp/landlord/
├── preferences.html (complete)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/landlords/preferences | Create preferences |
| PUT | /api/v1/landlords/preferences/{id} | Update preferences |
| GET | /api/v1/landlords/preferences | Get all preferences |

---

### Sprint 5: Swipe Engine + Matching

**Duration:** 1.5 weeks  
**Goal:** Complete swipe functionality and match detection

#### Tasks

##### Backend (4 days)
- [ ] 5.1 Enhance SwipeService
  - Add tenant swipe on property
  - Add bidirectional match detection
  - Add match conversation creation
  
- [ ] 5.2 Create MatchController
  - GET /api/v1/matches
  - GET /api/v1/matches/{id}
  - DELETE /api/v1/matches/{id}/unmatch
  
- [ ] 5.3 Add swipe analytics
  - Track swipe patterns
  - Add match rate metrics
  
- [ ] 5.4 Enhance match notifications
  - WebSocket notification on match
  - WhatsApp notification (integrate with existing)

##### Frontend (3 days)
- [ ] 5.5 Complete landlord/swipe.html
  - Swipe card UI (LEFT/RIGHT)
  - Tenant profile details
  - Match notification
  
- [ ] 5.6 Complete tenant/matches.html
  - Match list view
  - Property details in match
  - Initiate chat button
  
- [ ] 5.7 Complete landlord/matches.html
  - Match list
  - Tenant contact info

##### Testing (2 days)
- [ ] 5.8 Test swipe flow
- [ ] 5.9 Test match detection

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── controller/MatchController.java (new)
├── service/SwipeService.java (enhance)
├── service/MatchService.java (enhance)
webapp/landlord/
├── swipe.html (complete)
├── matches.html (complete)
webapp/tenant/
├── matches.html (complete)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/swipe/queue | Get tenant queue |
| POST | /api/v1/swipe | Record swipe |
| GET | /api/v1/matches | Get matches |
| GET | /api/v1/matches/{id} | Get match details |
| DELETE | /api/v1/matches/{id}/unmatch | Unmatch |

---

### Sprint 6: Chat + UI Polish

**Duration:** 2 weeks  
**Goal:** Complete real-time chat and polish user interface

#### Tasks

##### Backend (4 days)
- [ ] 6.1 Create ChatController
  - POST /api/v1/chat/initiate
  - GET /api/v1/chat/conversations
  - GET /api/v1/chat/conversations/{id}/messages
  - POST /api/v1/chat/conversations/{id}/messages
  - PUT /api/v1/chat/conversations/{id}/messages/read
  
- [ ] 6.2 Enhance WebSocket handling
  - Real-time message delivery
  - Typing indicators
  - Read receipts
  
- [ ] 6.3 Add message persistence
  - Store all messages
  - Support message history
  
- [ ] 6.4 Add notification system
  - Push notifications
  - Email notifications (optional)

##### Frontend (6 days)
- [ ] 6.5 Complete landlord/chat.html
  - Conversation list
  - Real-time messaging
  - Message input
  
- [ ] 6.6 Complete tenant/chat.html
  - Conversation list
  - Real-time messaging
  
- [ ] 6.7 UI Polish - Landlord
  - Consistent styling
  - Loading states
  - Error handling
  - Responsive design
  
- [ ] 6.8 UI Polish - Tenant
  - Consistent styling
  - Loading states
  - Error handling
  
- [ ] 6.9 Add onboarding flow
  - Complete tenant/onboarding.html
  - Profile setup wizard
  
- [ ] 6.10 Add dashboard views
  - Complete landlord/dashboard.html
  - Add statistics

##### Testing (4 days)
- [ ] 6.11 Test WebSocket messaging
- [ ] 6.12 Test chat functionality
- [ ] 6.13 UI/UX testing

#### Files to Create/Modify
```
src/main/java/com/househunt/
├── controller/ChatController.java (new)
├── service/ChatService.java (new)
├── entity/Conversation.java (enhance)
├── entity/Message.java (enhance)
webapp/landlord/
├── chat.html (complete)
├── dashboard.html (complete)
webapp/tenant/
├── chat.html (complete)
├── onboarding.html (complete)
```

#### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/chat/initiate | Start conversation |
| GET | /api/v1/chat/conversations | List conversations |
| GET | /api/v1/chat/conversations/{id}/messages | Get messages |
| POST | /api/v1/chat/conversations/{id}/messages | Send message |
| PUT | /api/v1/chat/conversations/{id}/messages/read | Mark read |
| WebSocket | /ws/chat | Real-time chat |

---

## Technical Dependencies

### Database Schema (Already Created)
- V1__initial_schema.sql
- V2__location_based_filtering.sql
- V3__whatsapp_notifications.sql
- V4__property_applications.sql

### Required Configuration
```properties
# application.properties additions
# File upload
file.upload.directory=./uploads
file.max.size=5242880

# WebSocket
ws.allowed.origins=*

# Push notifications
fcm.server.key=YOUR_KEY
```

### External Services
- WhatsApp Business API (existing config)
- File storage (local/S3)
- WebSocket for real-time

---

## Testing Strategy

### Unit Tests
- Service layer tests
- Controller tests with MockMvc
- Repository tests with H2

### Integration Tests
- API endpoint testing
- Database transactions
- Security flow

### UI/UX Testing
- Cross-browser testing
- Mobile responsiveness
- Accessibility

---

## Deployment Checklist

- [ ] Configure production database
- [ ] Set up Redis for caching
- [ ] Configure file storage
- [ ] Set up WebSocket server
- [ ] Configure SSL/TLS
- [ ] Set up CI/CD pipeline
- [ ] Configure logging
- [ ] Set up monitoring

---

## Risk Mitigation

| Risk | Mitigation |
|------|------------|
| Complex filtering queries | Use indexed columns, cache results |
| Real-time chat scaling | Use WebSocket with Redis pub/sub |
| File upload handling | Use async processing, cloud storage |
| Match notification delivery | Use queue-based notifications |

---

## Success Metrics

- All API endpoints return correct responses
- Swipe queue loads in < 500ms
- Real-time messages delivered in < 100ms
- UI responsive on mobile devices
- Profile completeness scoring accurate

---

## Version History

| Version | Date | Description |
|---------|------|-------------|
| 1.0 | 2026-03-25 | Initial implementation plan |

---

## Notes

- Sprint durations are estimates and may vary based on team capacity
- Frontend and backend tasks can be done in parallel
- Testing should be continuous throughout all sprints
- Regular code reviews recommended after each sprint

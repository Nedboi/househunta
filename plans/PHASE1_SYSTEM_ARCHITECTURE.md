# HouseHunt - System Architecture Document

## Project Overview

**Project Name:** HouseHunt  
**Type:** Mobile-optimized web platform connecting landlords and renters  
**Core Feature:** Swipe-based matching system (Tinder-style) adapted for real estate  
**Tech Stack:**
- Backend: Spring Boot (Java 21)
- Frontend: React SPA (mobile-optimized)
- Database: MySQL 8.x
- Authentication: JWT-based

---

## High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              CLIENT LAYER (React SPA)                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐   │
│  │ Tenant App  │  │Landlord App │  │  Admin App  │  │  WebSocket      │   │
│  │ (Swipe UI)  │  │(Swipe UI)   │  │ (Dashboard) │  │  (Chat)         │   │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └────────┬────────┘   │
└─────────┼────────────────┼────────────────┼──────────────────┼────────────┘
          │                │                │                  │
          ▼                ▼                ▼                  ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           API GATEWAY / LOAD BALANCER                        │
│                         (Spring Cloud Gateway or Nginx)                     │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           BACKEND SERVICES (Spring Boot)                    │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                        AUTHENTICATION SERVICE                         │  │
│  │  • JWT Token Generation/Validation                                    │  │
│  │  • Role-based Access Control (TENANT, LANDLORD, ADMIN)               │  │
│  │  • KYC Verification Status                                            │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                        USER SERVICE                                   │  │
│  │  • Tenant Profile Management                                          │  │
│  │  • Landlord Profile Management                                        │  │
│  │  • Social Profile Links (FB, LinkedIn, IG, Twitter)                  │  │
│  │  • Profile Completeness Scoring                                       │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                        PROPERTY SERVICE                                │  │
│  │  • Property Listings (CRUD)                                           │  │
│  │  • Property Images/Media                                              │  │
│  │  • Property Availability Status                                       │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    PREFERENCE FILTERING ENGINE                        │  │
│  │  • Landlord Preference Definition                                     │  │
│  │  • Tenant-Property Matching Criteria                                  │  │
│  │  • Dynamic Query Building                                             │  │
│  │  • AI Scoring Integration                                             │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                      SWIPE/MATCH ENGINE                               │  │
│  │  • Swipe Queue Generation                                             │  │
│  │  • Right/Left Swipe Processing                                        │  │
│  │  • Match Detection (bidirectional acceptance)                         │  │
│  │  • Match History Tracking                                             │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                      MESSAGING SERVICE                                │  │
│  │  • Real-time Chat (WebSocket)                                          │  │
│  │  • Message History                                                    │  │
│  │  • Read Receipts                                                      │  │
│  │  • Notification System                                                │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              DATA LAYER (MySQL)                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐   │
│  │   Users     │  │  Profiles   │  │ Properties  │  │    Matches      │   │
│  │   (Auth)    │  │ (Tenant/LL) │  │             │  │                 │   │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────────┘   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐   │
│  │ Preferences │  │  Messages   │  │   Social    │  │   KYC/Verify    │   │
│  │             │  │             │  │   Profiles  │  │                 │   │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Core Modules

### 1. Authentication System

**Purpose:** Handle user registration, login, and role-based access control

**Components:**
- `AuthController` - REST endpoints for auth operations
- `JwtTokenProvider` - JWT generation and validation
- `UserDetailsService` - Load user-specific data
- `RoleBasedAccessFilter` - Request filtering by roles

**User Roles:**
| Role | Description | Permissions |
|------|-------------|-------------|
| TENANT | Renter looking for property | Create profile, browse properties, swipe, chat |
| LANDLORD | Property owner | List properties, set preferences, swipe tenants, chat |
| ADMIN | Platform administrator | Manage users, view analytics, moderation |

**Security Features:**
- JWT tokens with 24-hour expiry
- Refresh token mechanism
- Password hashing (BCrypt)
- Rate limiting on auth endpoints

---

### 2. User Profile System

**Purpose:** Manage tenant and landlord profiles with all required attributes

**Tenant Profile Attributes:**
- Personal: `id`, `firstName`, `lastName`, `email`, `phone`
- Demographics: `age`, `dateOfBirth`, `gender`
- Family: `maritalStatus` (SINGLE, MARRIED, FAMILY)
- Employment: `employmentType` (EMPLOYED, SELF_EMPLOYED, FREELANCER, UNEMPLOYED)
- Financial: `incomeRange` (enum ranges)
- Education: `educationLevel` (HIGH_SCHOOL, BACHELORS, MASTERS, DOCTORATE)
- Rental: `rentalHistory` (years, references)
- Verification: `isVerified` (KYC status), `verificationDate`
- Social: `facebookUrl`, `linkedinUrl`, `instagramUrl`, `twitterUrl`
- Profile: `bio`, `profileImageUrl`, `completenessScore`

**Landlord Profile Attributes:**
- Personal: `id`, `firstName`, `lastName`, `email`, `phone`
- Business: `companyName` (optional), `businessLicense`
- Verification: `isVerified`, `verificationDate`
- Social: Same as tenant

---

### 3. Property Module

**Purpose:** Manage property listings by landlords

**Property Attributes:**
- Basic: `id`, `landlordId`, `title`, `description`, `propertyType`
- Location: `address`, `city`, `state`, `zipCode`, `latitude`, `longitude`
- Details: `bedrooms`, `bathrooms`, `squareFeet`, `rentAmount`, `depositAmount`
- Amenities: `hasParking`, `hasAC`, `hasFurnished`, `petFriendly`
- Media: `images` (JSON array), `virtualTourUrl`
- Status: `isAvailable`, `availableFrom`, `listingStatus`
- Preferences: `preferredMaritalStatus`, `preferredEmploymentType`, `preferredEducation`, `minIncome`, `ageRange`

---

### 4. Landlord Preference Filtering Engine (Core)

**Purpose:** Filter tenant pool based on landlord criteria

**Filtering Criteria:**
```java
class LandlordPreference {
    Long id;
    Long landlordId;
    Long propertyId;  // nullable - can be property-specific or global
    
    // Tenant criteria
    List<MaritalStatus> preferredMaritalStatus;  // SINGLE, MARRIED, FAMILY
    List<EmploymentType> employmentType;         // EMPLOYED, SELF_EMPLOYED, etc.
    List<EducationLevel> educationLevel;         // HIGH_SCHOOL, BACHELORS, etc.
    Integer minIncome;
    Integer ageMin;
    Integer ageMax;
    
    // Verification requirements
    Boolean requireVerified;        // KYC required
    Boolean requireSocialProfiles;  // Social links required
    
    Timestamp createdAt;
}
```

**Filter Logic:**
```
1. Landlord defines preferences (per property or global)
2. Tenant applies to property
3. Filter Engine checks:
   - tenant.maritalStatus IN preference.preferredMaritalStatus
   - tenant.employmentType IN preference.employmentType
   - tenant.educationLevel >= preference.educationLevel
   - tenant.incomeRange >= preference.minIncome
   - tenant.age BETWEEN (preference.ageMin, preference.ageMax)
   - IF preference.requireVerified THEN tenant.isVerified = true
   - IF preference.requireSocialProfiles THEN tenant has social links
4. Eligible tenants added to Swipe Queue
```

---

### 5. Swipe/Match Engine

**Purpose:** Handle the Tinder-style swipe interaction

**Data Flow:**
```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Tenant    │────▶│  Applies    │────▶│   Filter    │────▶│   Swipe     │
│  applies to │     │  to Prop    │     │   Engine    │     │   Queue     │
│  property   │     │             │     │             │     │             │
└─────────────┘     └─────────────┘     └─────────────┘     └──────┬──────┘
                                                                      │
     ┌──────────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  Landlord   │────▶│   Swipe     │────▶│   Match     │────▶│   Open      │
│  sees       │     │   Right/    │     │  Detected   │     │   Chat      │
│  filtered   │     │   Left      │     │  (both R)   │     │             │
│  profiles   │     │             │     │             │     │             │
└─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
```

**Swipe Operations:**
- `POST /api/swipe` - Record swipe action
  - Body: `{ propertyId, tenantId, swipeDirection: LEFT|RIGHT }`
- `GET /api/swipe/queue/{propertyId}` - Get next profile in queue
- `GET /api/matches` - Get all matches for user

**Match Detection:**
- Match occurs when LANDLORD swipes RIGHT on TENANT
- AND TENANT has previously swiped RIGHT on LANDLORD (or vice versa)
- Match creates conversation automatically

---

### 6. Messaging System

**Purpose:** Enable real-time chat between matched users

**Components:**
- `MessageController` - REST endpoints
- `WebSocketConfig` - WebSocket configuration
- `ChatService` - Message handling
- `NotificationService` - Push notifications

**Message Attributes:**
```java
class Message {
    Long id;
    Long conversationId;
    Long senderId;
    String content;
    MessageType type;  // TEXT, IMAGE, SYSTEM
    LocalDateTime timestamp;
    Boolean isRead;
}
```

**WebSocket Endpoint:** `/ws/chat`

---

### 7. Social Profile Module

**Purpose:** Manage social media links for profile verification

**Social Profile Attributes:**
```java
class SocialProfile {
    Long id;
    Long userId;
    String platform;      // FACEBOOK, LINKEDIN, INSTAGRAM, TWITTER
    String profileUrl;
    Boolean isVerified;   // Link exists and is accessible
    LocalDateTime linkedAt;
}
```

**Verification Logic:**
- User provides social profile URL
- System validates URL format for each platform
- (Optional) OAuth integration for verification

---

## Data Flow

### Tenant Application Flow
```
1. Tenant logs in (JWT token received)
2. Tenant browses available properties
3. Tenant clicks "Apply" on desired property
4. System checks if tenant matches landlord preferences
5. IF match: Tenant added to landlord's swipe queue
6. Landlord views tenant profile in swipe card
7. Landlord swipes RIGHT (accept) or LEFT (reject)
8. IF RIGHT: Match created, chat opened
9. Both parties can now message in real-time
```

### Swipe Queue Generation
```
1. Landlord requests swipe queue for property
2. Filter Engine queries:
   SELECT * FROM tenant_profiles tp
   WHERE tp.id NOT IN (already_swiped_tenant_ids)
   AND tp.maritalStatus IN (preferred_marital_status)
   AND tp.employmentType IN (preferred_employment_type)
   AND tp.educationLevel >= (preferred_education_level)
   AND tp.income_range_value >= (min_income)
   AND tp.age BETWEEN (age_min, age_max)
   AND (require_verified = false OR tp.is_verified = true)
   AND (require_social = false OR tp.has_social_links = true)
   ORDER BY tp.completeness_score DESC
   LIMIT 20;
3. Return paginated results
```

---

## Scalability Strategy

### 1. Efficient Filtering
- **Indexed columns:** marital_status, employment_type, education_level, income_range, age, is_verified
- **Composite indexes:** (property_id, is_verified), (income_range, age)
- **Query optimization:** Use EXISTS instead of IN for subqueries

### 2. Pagination
- **Cursor-based pagination** for swipe queue (better performance than offset)
- **Page size:** 20 profiles per request
- **Pre-fetch next page** when user reaches 5th profile

### 3. Caching
- **Redis cache** for:
  - Swipe queue (per property, per landlord)
  - User profiles (frequently accessed)
  - Property listings
- **Cache invalidation:** On profile update, preference change

### 4. Database Scaling
- **Read replicas** for query-heavy operations
- **Connection pooling** (HikariCP)
- **Batch operations** for bulk updates

---

## Security Requirements

### 1. KYC (Know Your Customer)
- **Required documents:** Government ID, proof of address
- **Verification flow:**
  1. User uploads ID document
  2. System stores document securely (encrypted)
  3. Admin reviews and approves
  4. `isVerified` flag set to true
- **Storage:** Encrypted at rest, access logged

### 2. Social Profile Verification
- Validate URL format
- (Optional) OAuth verification
- Display verification badge on profile

### 3. Sensitive Data Protection
- **Encryption:** AES-256 for PII (SSN, ID numbers)
- **Data masking:** Partial display of sensitive info
- **Access control:** Role-based data visibility
- **Audit logging:** All data access logged
- **GDPR compliance:** Data deletion on request

### 4. API Security
- JWT authentication on all endpoints
- CSRF protection
- Input validation and sanitization
- Rate limiting (100 req/min per user)
- SQL injection prevention (parameterized queries)

---

## API Endpoints Summary

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login, get JWT |
| POST | /api/auth/refresh | Refresh token |
| GET | /api/auth/me | Get current user |

### Tenant Profile
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/tenants/profile | Get own profile |
| PUT | /api/tenants/profile | Update profile |
| POST | /api/tenants/apply/{propertyId} | Apply to property |

### Landlord Profile
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/landlords/profile | Get own profile |
| PUT | /api/landlords/profile | Update profile |
| GET | /api/landlords/preferences | Get preferences |
| PUT | /api/landlords/preferences | Update preferences |

### Properties
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/properties | List properties |
| GET | /api/properties/{id} | Get property |
| POST | /api/properties | Create property |
| PUT | /api/properties/{id} | Update property |
| DELETE | /api/properties/{id} | Delete property |

### Swipe/Match
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/swipe/queue/{propertyId} | Get swipe queue |
| POST | /api/swipe | Record swipe |
| GET | /api/matches | Get matches |
| DELETE | /api/matches/{id} | Unmatch |

### Messages
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/messages/{conversationId} | Get messages |
| POST | /api/messages | Send message |
| WebSocket | /ws/chat | Real-time chat |

---

## Technology Stack Details

### Backend Dependencies (pom.xml)
```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- MySQL -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

---

## Next Steps

1. **Phase 2:** Database Design - Create MySQL schema with all tables
2. **Implementation:** Create JPA entities, repositories, services, controllers
3. **Frontend:** Build React SPA with swipe UI components
4. **Testing:** Integration tests for all APIs
5. **Deployment:** Docker containerization

---

*Document Version: 1.0*  
*Last Updated: 2026-03-25*

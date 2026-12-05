# HouseHunt - Database Design Document

## Database: MySQL 8.x

**Database Name:** househunt  
**Charset:** utf8mb4  
**Collation:** utf8mb4_unicode_ci  

---

## Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ TENANT_PROFILE : has
    USERS ||--o{ LANDLORD_PROFILE : has
    USERS ||--o{ SOCIAL_PROFILES : has
    LANDLORD_PROFILE ||--o{ PROPERTIES : lists
    LANDLORD_PROFILE ||--o{ LANDLORD_PREFERENCES : sets
    PROPERTIES ||--o{ LANDLORD_PREFERENCES : has
    PROPERTIES ||--o{ SWIPE_ACTIONS : receives
    TENANT_PROFILE ||--o{ SWIPE_ACTIONS : performs
    TENANT_PROFILE ||--o{ PROPERTY_APPLICATIONS : makes
    PROPERTIES ||--o{ PROPERTY_APPLICATIONS : receives
    SWIPE_ACTION ||--o| SWIPE_MATCH : creates
    USERS ||--o{ CONVERSATIONS : participates
    CONVERSATIONS ||--o{ MESSAGES : contains
```

---

## Core Tables

### 1. users (Authentication)

**Purpose:** Base table for all authenticated users

```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('TENANT', 'LANDLORD', 'ADMIN') NOT NULL DEFAULT 'TENANT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 2. tenant_profiles

**Purpose:** Extended profile information for tenant users (includes all filtering attributes)

```sql
CREATE TABLE tenant_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    
    -- Personal Information
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    date_of_birth DATE,
    age INT GENERATED ALWAYS AS (TIMESTAMPDIFF(YEAR, date_of_birth, CURDATE())) STORED,
    
    -- Demographics (Filtering Attributes)
    gender ENUM('MALE', 'FEMALE', 'NON_BINARY', 'OTHER') NOT NULL,
    marital_status ENUM('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED', 'FAMILY') NOT NULL DEFAULT 'SINGLE',
    
    -- Employment (Filtering Attributes)
    employment_type ENUM('EMPLOYED', 'SELF_EMPLOYED', 'FREELANCER', 'CONTRACTOR', 'UNEMPLOYED', 'STUDENT') NOT NULL,
    employer_name VARCHAR(255),
    job_title VARCHAR(100),
    
    -- Financial (Filtering Attributes)
    income_range ENUM(
        'UNDER_30K', '30K_50K', '50K_75K', '75K_100K', 
        '100K_150K', '150K_200K', 'OVER_200K'
    ) NOT NULL,
    income_verified BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Education (Filtering Attributes)
    education_level ENUM(
        'HIGH_SCHOOL', 'SOME_COLLEGE', 'ASSOCIATES', 
        'BACHELORS', 'MASTERS', 'DOCTORATE', 'OTHER'
    ) NOT NULL,
    
    -- Rental History
    rental_history_years INT DEFAULT 0,
    previous_landlord_contact VARCHAR(255),
    has_eviction_history BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Verification (KYC)
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_document_url VARCHAR(500),
    kyc_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    
    -- Profile Completeness (for AI scoring)
    profile_completeness_score INT NOT NULL DEFAULT 0,
    bio TEXT,
    profile_image_url VARCHAR(500),
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Key
    CONSTRAINT fk_tenant_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Indexes for Filtering
    INDEX idx_marital_status (marital_status),
    INDEX idx_employment_type (employment_type),
    INDEX idx_education_level (education_level),
    INDEX idx_income_range (income_range),
    INDEX idx_age (age),
    INDEX idx_is_verified (is_verified),
    INDEX idx_kyc_status (kyc_status),
    
    -- Composite Indexes for Filter Queries
    INDEX idx_filter_primary (marital_status, employment_type, education_level, income_range, age, is_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 3. landlord_profiles

**Purpose:** Extended profile information for landlord users

```sql
CREATE TABLE landlord_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    
    -- Personal Information
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    
    -- Business Information
    company_name VARCHAR(255),
    business_license VARCHAR(100),
    business_license_url VARCHAR(500),
    
    -- Verification
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    
    -- Profile
    profile_image_url VARCHAR(500),
    bio TEXT,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Key
    CONSTRAINT fk_landlord_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 4. properties

**Purpose:** Property listings by landlords

```sql
CREATE TABLE properties (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    landlord_id BIGINT NOT NULL,
    
    -- Basic Information
    title VARCHAR(255) NOT NULL,
    description TEXT,
    property_type ENUM('APARTMENT', 'HOUSE', 'CONDO', 'TOWNHOUSE', 'STUDIO', 'OTHER') NOT NULL,
    
    -- Location
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    
    -- Property Details
    bedrooms INT NOT NULL DEFAULT 0,
    bathrooms DECIMAL(3, 1) NOT NULL DEFAULT 1.0,
    square_feet INT,
    rent_amount DECIMAL(10, 2) NOT NULL,
    deposit_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    
    -- Amenities (JSON or bitmask)
    amenities JSON,
    has_parking BOOLEAN NOT NULL DEFAULT FALSE,
    has_ac BOOLEAN NOT NULL DEFAULT FALSE,
    has_furnished BOOLEAN NOT NULL DEFAULT FALSE,
    pet_friendly BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Media
    images JSON,  -- Array of image URLs
    virtual_tour_url VARCHAR(500),
    
    -- Availability
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    available_from DATE,
    listing_status ENUM('ACTIVE', 'INACTIVE', 'RENTED', 'PENDING') NOT NULL DEFAULT 'ACTIVE',
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_property_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_landlord (landlord_id),
    INDEX idx_city (city),
    INDEX idx_zip_code (zip_code),
    INDEX idx_property_type (property_type),
    INDEX idx_rent_amount (rent_amount),
    INDEX idx_listing_status (listing_status),
    INDEX idx_availability (is_available, listing_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 5. landlord_preferences (KEY TABLE)

**Purpose:** Define preferred tenant criteria per property or globally per landlord

```sql
CREATE TABLE landlord_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    landlord_id BIGINT NOT NULL,
    property_id BIGINT NULL,  -- NULL means global preference for all properties
    
    -- Tenant Criteria (Marital Status)
    preferred_marital_status JSON NOT NULL,  -- ['SINGLE', 'MARRIED', 'FAMILY']
    
    -- Tenant Criteria (Employment Type)
    preferred_employment_type JSON NOT NULL,  -- ['EMPLOYED', 'SELF_EMPLOYED', 'FREELANCER']
    
    -- Tenant Criteria (Education Level)
    preferred_education_level JSON NOT NULL,  -- ['BACHELORS', 'MASTERS', 'DOCTORATE']
    
    -- Tenant Criteria (Income)
    min_income VARCHAR(50),  -- Store as enum string: '50K_75K'
    
    -- Tenant Criteria (Age)
    age_min INT DEFAULT 18,
    age_max INT DEFAULT 99,
    
    -- Verification Requirements
    require_verified BOOLEAN NOT NULL DEFAULT FALSE,
    require_social_profiles BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Additional Preferences
    prefer_no_pets BOOLEAN NOT NULL DEFAULT FALSE,
    prefer_no_smoking BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_preferences_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_preferences_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    
    -- Unique constraint: one global preference per landlord
    UNIQUE KEY uk_landlord_global (landlord_id) WHERE (property_id IS NULL),
    
    -- Indexes
    INDEX idx_landlord (landlord_id),
    INDEX idx_property (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 6. property_applications

**Purpose:** Track tenant applications to properties

```sql
CREATE TABLE property_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    
    -- Application Details
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN') NOT NULL DEFAULT 'PENDING',
    application_message TEXT,
    
    -- Timestamps
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    
    -- Foreign Keys
    CONSTRAINT fk_application_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_application_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Unique: one application per tenant per property
    UNIQUE KEY uk_tenant_property (tenant_id, property_id),
    
    -- Indexes
    INDEX idx_property (property_id),
    INDEX idx_tenant (tenant_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 7. swipe_actions

**Purpose:** Track all swipe actions (left/right) by landlords on tenant profiles

```sql
CREATE TABLE swipe_actions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    
    -- Swipe Details
    swipe_direction ENUM('LEFT', 'RIGHT') NOT NULL,
    swipe_reason VARCHAR(255),  -- Optional reason for rejection
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_swipe_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Unique: one swipe per landlord per tenant per property
    UNIQUE KEY uk_landlord_tenant_property (landlord_id, tenant_id, property_id),
    
    -- Indexes
    INDEX idx_property (property_id),
    INDEX idx_landlord (landlord_id),
    INDEX idx_tenant (tenant_id),
    INDEX idx_direction (swipe_direction)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 8. swipe_matches

**Purpose:** Store successful matches (bidirectional right swipes)

```sql
CREATE TABLE swipe_matches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    
    -- Match Details
    match_status ENUM('ACTIVE', 'UNMATCHED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE',
    matched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    unmatched_at TIMESTAMP NULL,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_match_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Unique: one match per landlord per tenant per property
    UNIQUE KEY uk_match_parties (landlord_id, tenant_id, property_id),
    
    -- Indexes
    INDEX idx_property (property_id),
    INDEX idx_landlord (landlord_id),
    INDEX idx_tenant (tenant_id),
    INDEX idx_status (match_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 9. conversations

**Purpose:** Chat conversations between matched users

```sql
CREATE TABLE conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    
    -- Participants
    user1_id BIGINT NOT NULL,  -- The landlord
    user2_id BIGINT NOT NULL,  -- The tenant
    
    -- Conversation Details
    last_message_at TIMESTAMP NULL,
    last_message_preview VARCHAR(255),
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_conversation_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_user1 FOREIGN KEY (user1_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_user2 FOREIGN KEY (user2_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_match (match_id),
    INDEX idx_user1 (user1_id),
    INDEX idx_user2 (user2_id),
    INDEX idx_last_message (last_message_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 10. messages

**Purpose:** Individual messages within conversations

```sql
CREATE TABLE messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    
    -- Message Content
    content TEXT NOT NULL,
    message_type ENUM('TEXT', 'IMAGE', 'SYSTEM', 'FILE') NOT NULL DEFAULT 'TEXT',
    attachment_url VARCHAR(500),
    
    -- Read Status
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Keys
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_conversation (conversation_id),
    INDEX idx_sender (sender_id),
    INDEX idx_is_read (is_read),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 11. social_profiles

**Purpose:** Store social media profile links for users

```sql
CREATE TABLE social_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    
    -- Social Platform
    platform ENUM('FACEBOOK', 'LINKEDIN', 'INSTAGRAM', 'TWITTER', 'OTHER') NOT NULL,
    profile_url VARCHAR(500) NOT NULL,
    
    -- Verification
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_at TIMESTAMP NULL,
    
    -- Timestamps
    linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Key
    CONSTRAINT fk_social_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Unique: one link per platform per user
    UNIQUE KEY uk_user_platform (user_id, platform),
    
    -- Indexes
    INDEX idx_user (user_id),
    INDEX idx_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

## Indexing Strategy for Fast Filtering

### Primary Filter Query Pattern
```sql
-- Get tenants matching landlord preferences for swipe queue
SELECT tp.* 
FROM tenant_profiles tp
INNER JOIN users u ON tp.user_id = u.id
WHERE u.is_active = TRUE
  AND tp.marital_status IN ('SINGLE', 'MARRIED')
  AND tp.employment_type IN ('EMPLOYED', 'SELF_EMPLOYED')
  AND tp.education_level IN ('BACHELORS', 'MASTERS', 'DOCTORATE')
  AND tp.income_range >= '50K_75K'
  AND tp.age BETWEEN 25 AND 45
  AND (preference.require_verified = FALSE OR tp.is_verified = TRUE)
  AND tp.id NOT IN (SELECT tenant_id FROM swipe_actions WHERE property_id = ?)
ORDER BY tp.profile_completeness_score DESC
LIMIT 20;
```

### Index Strategy

| Table | Index Name | Columns | Purpose |
|-------|-----------|---------|---------|
| tenant_profiles | idx_filter_primary | (marital_status, employment_type, education_level, income_range, age, is_verified) | Main filter query |
| tenant_profiles | idx_income_range | income_range | Income filtering |
| tenant_profiles | idx_age | age | Age range filtering |
| tenant_profiles | idx_kyc_status | kyc_status, is_verified | Verification filtering |
| swipe_actions | uk_landlord_tenant_property | (landlord_id, tenant_id, property_id) | Exclude already-swiped |
| properties | idx_availability | (is_available, listing_status) | Active listings only |

### Query Optimization Tips

1. **Use covering indexes** for frequently accessed columns
2. **Avoid SELECT *** - specify columns needed
3. **Use EXISTS instead of IN** for subqueries
4. **Implement cursor-based pagination** for swipe queue
5. **Cache filtered results** in Redis with TTL

---

## Relationships and Constraints Summary

### Foreign Key Constraints

| Child Table | Parent Table | On Delete | On Update |
|-------------|--------------|-----------|-----------|
| tenant_profiles | users | CASCADE | CASCADE |
| landlord_profiles | users | CASCADE | CASCADE |
| properties | users (landlord) | CASCADE | CASCADE |
| landlord_preferences | users (landlord) | CASCADE | CASCADE |
| landlord_preferences | properties | CASCADE | CASCADE |
| property_applications | properties | CASCADE | CASCADE |
| property_applications | users (tenant) | CASCADE | CASCADE |
| swipe_actions | properties | CASCADE | CASCADE |
| swipe_actions | users (landlord) | CASCADE | CASCADE |
| swipe_actions | users (tenant) | CASCADE | CASCADE |
| swipe_matches | properties | CASCADE | CASCADE |
| swipe_matches | users (landlord) | CASCADE | CASCADE |
| swipe_matches | users (tenant) | CASCADE | CASCADE |
| conversations | swipe_matches | CASCADE | CASCADE |
| conversations | users | CASCADE | CASCADE |
| messages | conversations | CASCADE | CASCADE |
| messages | users (sender) | CASCADE | CASCADE |
| social_profiles | users | CASCADE | CASCADE |

### Enumerations Reference

```sql
-- Marital Status
ENUM('SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED', 'FAMILY')

-- Employment Type
ENUM('EMPLOYED', 'SELF_EMPLOYED', 'FREELANCER', 'CONTRACTOR', 'UNEMPLOYED', 'STUDENT')

-- Education Level
ENUM('HIGH_SCHOOL', 'SOME_COLLEGE', 'ASSOCIATES', 'BACHELORS', 'MASTERS', 'DOCTORATE', 'OTHER')

-- Income Range
ENUM('UNDER_30K', '30K_50K', '50K_75K', '75K_100K', '100K_150K', '150K_200K', 'OVER_200K')

-- User Roles
ENUM('TENANT', 'LANDLORD', 'ADMIN')

-- Property Type
ENUM('APARTMENT', 'HOUSE', 'CONDO', 'TOWNHOUSE', 'STUDIO', 'OTHER')

-- Listing Status
ENUM('ACTIVE', 'INACTIVE', 'RENTED', 'PENDING')

-- Application Status
ENUM('PENDING', 'APPROVED', 'REJECTED', 'WITHDRAWN')

-- Swipe Direction
ENUM('LEFT', 'RIGHT')

-- Match Status
ENUM('ACTIVE', 'UNMATCHED', 'EXPIRED')

-- Message Type
ENUM('TEXT', 'IMAGE', 'SYSTEM', 'FILE')

-- Social Platform
ENUM('FACEBOOK', 'LINKEDIN', 'INSTAGRAM', 'TWITTER', 'OTHER')

-- KYC Status
ENUM('PENDING', 'APPROVED', 'REJECTED')
```

---

## Migration Notes (MongoDB → MySQL)

1. **Data Mapping:** Map existing MongoDB documents to new schema
2. **ID Generation:** Use BIGINT AUTO_INCREMENT (not MongoDB ObjectId)
3. **Date Handling:** Store dates as TIMESTAMP or DATE
4. **JSON Fields:** Use JSON type for arrays (amenities, images, preferences)
5. **Enum Values:** Normalize to uppercase in MySQL

---

## Next Steps

1. **Execute schema** on MySQL database
2. **Create JPA entities** matching these tables
3. **Build repositories** with custom query methods
4. **Implement services** for business logic
5. **Create REST controllers** for API endpoints

---

*Document Version: 1.0*  
*Last Updated: 2026-03-25*

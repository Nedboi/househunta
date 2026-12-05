# PHASE 4: API Design Specification

## HouseHunt API Documentation

Base URL: `http://localhost:8080/api`

All endpoints (except `/auth/register` and `/auth/login`) require JWT authentication via `Authorization: Bearer <token>` header.

---

## Table of Contents

1. [Authentication](#authentication)
2. [Tenant](#tenant)
3. [Landlord](#landlord)
4. [Matching](#matching)
5. [Common Data Types](#common-data-types)

---

## Authentication

### POST /auth/register

Register a new user (tenant or landlord).

**Method:** `POST`  
**URL:** `/api/auth/register`  
**Auth Required:** No

**Request Payload:**

```json
{
  "email": "user@example.com",
  "password": "password123",
  "role": "TENANT",
  "firstName": "John",
  "lastName": "Doe"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| email | String | Yes | Valid email address (unique) |
| password | String | Yes | Minimum 6 characters |
| role | UserRole | Yes | TENANT or LANDLORD |
| firstName | String | No | User's first name |
| lastName | String | No | User's last name |

**Response Payload (200 OK):**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "role": "TENANT",
  "userId": 1
}
```

**Error Responses:**
- 400 Bad Request: Invalid input or email already exists
- 500 Internal Server Error: Server failure

---

### POST /auth/login

Authenticate user and receive JWT token.

**Method:** `POST`  
**URL:** `/api/auth/login`  
**Auth Required:** No

**Request Payload:**

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| email | String | Yes | Registered email address |
| password | String | Yes | User's password |

**Response Payload (200 OK):**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "role": "TENANT",
  "userId": 1
}
```

**Error Responses:**
- 401 Unauthorized: Invalid credentials
- 404 Not Found: User not found

---

### POST /auth/logout

Invalidate the current JWT token.

**Method:** `POST`  
**URL:** `/api/auth/logout`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "message": "Successfully logged out"
}
```

---

### GET /auth/me

Get current authenticated user information.

**Method:** `GET`  
**URL:** `/api/auth/me`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "email": "user@example.com",
  "role": "TENANT"
}
```

---

## Tenant

### POST /api/v1/tenants/profile/create

Create a new tenant profile.

**Method:** `POST`  
**URL:** `/api/v1/tenants/profile/create`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1995-05-15",
  "gender": "MALE",
  "maritalStatus": "SINGLE",
  "employmentType": "EMPLOYED",
  "employerName": "Tech Corp",
  "jobTitle": "Software Engineer",
  "incomeRange": "MEDIUM",
  "incomeVerified": false,
  "educationLevel": "BACHELORS",
  "rentalHistoryYears": 3,
  "previousLandlordContact": "landlord@example.com",
  "hasEvictionHistory": false,
  "bio": "Professional looking for a clean apartment",
  "profileImageUrl": "https://storage.example.com/images/profile1.jpg"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| firstName | String | Yes | First name |
| lastName | String | Yes | Last name |
| phone | String | No | Phone number |
| dateOfBirth | LocalDate | No | Date of birth |
| gender | Gender | Yes | MALE, FEMALE, OTHER |
| maritalStatus | MaritalStatus | Yes | SINGLE, MARRIED, DIVORCED, WIDOWED |
| employmentType | EmploymentType | Yes | EMPLOYED, SELF_EMPLOYED, UNEMPLOYED |
| employerName | String | No | Current employer |
| jobTitle | String | No | Job title |
| incomeRange | IncomeRange | Yes | LOW, MEDIUM, HIGH |
| incomeVerified | Boolean | No | Income verification status |
| educationLevel | EducationLevel | Yes | HIGH_SCHOOL, BACHELORS, MASTERS, DOCTORATE |
| rentalHistoryYears | Integer | No | Years of rental history |
| previousLandlordContact | String | No | Previous landlord contact |
| hasEvictionHistory | Boolean | No | Eviction history flag |
| bio | String | No | Profile bio |
| profileImageUrl | String | No | Profile image URL |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "userId": 1,
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1995-05-15",
  "gender": "MALE",
  "maritalStatus": "SINGLE",
  "employmentType": "EMPLOYED",
  "employerName": "Tech Corp",
  "jobTitle": "Software Engineer",
  "incomeRange": "MEDIUM",
  "incomeVerified": false,
  "educationLevel": "BACHELORS",
  "rentalHistoryYears": 3,
  "hasEvictionHistory": false,
  "isVerified": false,
  "kycStatus": "PENDING",
  "profileCompletenessScore": 75,
  "bio": "Professional looking for a clean apartment",
  "profileImageUrl": "https://storage.example.com/images/profile1.jpg",
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

**Error Responses:**
- 400 Bad Request: Invalid input
- 401 Unauthorized: Not authenticated
- 403 Forbidden: Not a tenant role
- 409 Conflict: Profile already exists

---

### PUT /api/v1/tenants/profile/update

Update an existing tenant profile.

**Method:** `PUT`  
**URL:** `/api/v1/tenants/profile/update`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1995-05-15",
  "gender": "MALE",
  "maritalStatus": "SINGLE",
  "employmentType": "EMPLOYED",
  "employerName": "Tech Corp",
  "jobTitle": "Senior Software Engineer",
  "incomeRange": "HIGH",
  "incomeVerified": true,
  "educationLevel": "MASTERS",
  "rentalHistoryYears": 5,
  "previousLandlordContact": "landlord@example.com",
  "hasEvictionHistory": false,
  "bio": "Experienced professional seeking premium housing",
  "profileImageUrl": "https://storage.example.com/images/profile2.jpg"
}
```

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "userId": 1,
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1995-05-15",
  "gender": "MALE",
  "maritalStatus": "SINGLE",
  "employmentType": "EMPLOYED",
  "employerName": "Tech Corp",
  "jobTitle": "Senior Software Engineer",
  "incomeRange": "HIGH",
  "incomeVerified": true,
  "educationLevel": "MASTERS",
  "rentalHistoryYears": 5,
  "hasEvictionHistory": false,
  "isVerified": false,
  "kycStatus": "PENDING",
  "profileCompletenessScore": 85,
  "bio": "Experienced professional seeking premium housing",
  "profileImageUrl": "https://storage.example.com/images/profile2.jpg",
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

**Error Responses:**
- 400 Bad Request: Invalid input
- 401 Unauthorized: Not authenticated
- 403 Forbidden: Not a tenant role
- 404 Not Found: Profile not found

---

### GET /api/v1/tenants/profile

Get current tenant's profile.

**Method:** `GET`  
**URL:** `/api/v1/tenants/profile`  
**Auth Required:** Yes (TENANT role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "userId": 1,
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "dateOfBirth": "1995-05-15",
  "gender": "MALE",
  "maritalStatus": "SINGLE",
  "employmentType": "EMPLOYED",
  "employerName": "Tech Corp",
  "jobTitle": "Senior Software Engineer",
  "incomeRange": "HIGH",
  "incomeVerified": true,
  "educationLevel": "MASTERS",
  "rentalHistoryYears": 5,
  "hasEvictionHistory": false,
  "isVerified": false,
  "kycStatus": "PENDING",
  "profileCompletenessScore": 85,
  "bio": "Experienced professional seeking premium housing",
  "profileImageUrl": "https://storage.example.com/images/profile2.jpg",
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### POST /api/v1/tenants/social-profile/add

Add a social profile link to tenant profile.

**Method:** `POST`  
**URL:** `/api/v1/tenants/social-profile/add`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "platform": "LINKEDIN",
  "profileUrl": "https://linkedin.com/in/johndoe"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| platform | SocialPlatform | Yes | LINKEDIN, TWITTER, INSTAGRAM, FACEBOOK |
| profileUrl | String | Yes | URL to social profile |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "userId": 1,
  "platform": "LINKEDIN",
  "profileUrl": "https://linkedin.com/in/johndoe",
  "isVerified": false,
  "linkedAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

---

### PUT /api/v1/tenants/social-profile/update

Update an existing social profile link.

**Method:** `PUT`  
**URL:** `/api/v1/tenants/social-profile/update`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "id": 1,
  "platform": "LINKEDIN",
  "profileUrl": "https://linkedin.com/in/johndoe-updated"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | Long | Yes | Social profile ID |
| platform | SocialPlatform | Yes | Platform to update |
| profileUrl | String | Yes | New profile URL |

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "userId": 1,
  "platform": "LINKEDIN",
  "profileUrl": "https://linkedin.com/in/johndoe-updated",
  "isVerified": false,
  "linkedAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### DELETE /api/v1/tenants/social-profile/delete

Delete a social profile link.

**Method:** `DELETE`  
**URL:** `/api/v1/tenants/social-profile/delete`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "id": 1
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | Long | Yes | Social profile ID to delete |

**Response Payload (200 OK):**

```json
{
  "message": "Social profile deleted successfully"
}
```

---

### GET /api/v1/tenants/social-profiles

Get all social profiles for current tenant.

**Method:** `GET`  
**URL:** `/api/v1/tenants/social-profiles`  
**Auth Required:** Yes (TENANT role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
[
  {
    "id": 1,
    "userId": 1,
    "platform": "LINKEDIN",
    "profileUrl": "https://linkedin.com/in/johndoe",
    "isVerified": true,
    "verifiedAt": "2026-03-25T11:00:00",
    "linkedAt": "2026-03-25T10:00:00",
    "updatedAt": "2026-03-25T11:00:00"
  },
  {
    "id": 2,
    "userId": 1,
    "platform": "TWITTER",
    "profileUrl": "https://twitter.com/johndoe",
    "isVerified": false,
    "linkedAt": "2026-03-25T10:00:00",
    "updatedAt": "2026-03-25T10:00:00"
  }
]
```

---

### POST /api/v1/tenants/apply-property

Apply for a property.

**Method:** `POST`  
**URL:** `/api/v1/tenants/apply-property`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "propertyId": 1,
  "coverLetter": "I am very interested in this property and would love to discuss further.",
  "moveInDate": "2026-04-01T00:00:00",
  "leaseDurationMonths": 12
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| propertyId | Long | Yes | Property ID to apply for |
| coverLetter | String | No | Cover letter to landlord |
| moveInDate | LocalDateTime | No | Desired move-in date |
| leaseDurationMonths | Integer | No | Desired lease duration (1-24) |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "propertyId": 1,
  "tenantId": 1,
  "status": "APPLIED",
  "coverLetter": "I am very interested in this property and would love to discuss further.",
  "moveInDate": "2026-04-01T00:00:00",
  "leaseDurationMonths": 12,
  "appliedAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

**Error Responses:**
- 400 Bad Request: Invalid input or already applied
- 401 Unauthorized: Not authenticated
- 403 Forbidden: Not a tenant role
- 404 Not Found: Property not found

---

### GET /api/v1/tenants/applications

Get all property applications for current tenant.

**Method:** `GET`  
**URL:** `/api/v1/tenants/applications`  
**Auth Required:** Yes (TENANT role)

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| status | String | No | Filter by status (APPLIED, REVIEWING, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN) |
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "propertyId": 1,
      "propertyTitle": "Modern Downtown Apartment",
      "landlordId": 2,
      "landlordName": "Jane Smith",
      "status": "APPLIED",
      "coverLetter": "I am very interested in this property...",
      "moveInDate": "2026-04-01T00:00:00",
      "leaseDurationMonths": 12,
      "appliedAt": "2026-03-25T10:00:00",
      "updatedAt": "2026-03-25T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### DELETE /api/v1/tenants/applications/{applicationId}/withdraw

Withdraw a property application.

**Method:** `DELETE`  
**URL:** `/api/v1/tenants/applications/{applicationId}/withdraw`  
**Auth Required:** Yes (TENANT role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "message": "Application withdrawn successfully"
}
```

---

### POST /api/v1/tenants/locations/preferred

Set tenant's preferred locations.

**Method:** `POST`  
**URL:** `/api/v1/tenants/locations/preferred`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "locationIds": [1, 2, 3]
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| locationIds | List<Long> | Yes | List of location IDs |

**Response Payload (200 OK):**

```json
{
  "message": "Preferred locations updated successfully",
  "locations": [
    { "id": 1, "name": "Downtown", "city": "New York", "state": "NY" },
    { "id": 2, "name": "Midtown", "city": "New York", "state": "NY" },
    { "id": 3, "name": "Brooklyn", "city": "New York", "state": "NY" }
  ]
}
```

---

### GET /api/v1/tenants/properties

Get properties matching tenant's preferred locations.

**Method:** `GET`  
**URL:** `/api/v1/tenants/properties`  
**Auth Required:** Yes (TENANT role)

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |
| propertyType | String | No | Filter by property type |
| minRent | Double | No | Minimum rent |
| maxRent | Double | No | Maximum rent |
| bedrooms | Integer | No | Number of bedrooms |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "title": "Modern Downtown Apartment",
      "description": "Beautiful 2BR apartment in the heart of downtown",
      "propertyType": "APARTMENT",
      "addressLine1": "123 Main Street",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "bedrooms": 2,
      "bathrooms": 1,
      "squareFeet": 950,
      "rentAmount": 2500.00,
      "depositAmount": 2500.00,
      "hasParking": true,
      "hasAc": true,
      "hasFurnished": false,
      "petFriendly": true,
      "images": ["https://storage.example.com/prop1.jpg"],
      "isAvailable": true,
      "availableFrom": "2026-04-01",
      "listingStatus": "ACTIVE",
      "landlordId": 2,
      "landlordName": "Jane Smith"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### POST /api/v1/tenants/swipe

Tenant swipes on a property (like/pass).

**Method:** `POST`  
**URL:** `/api/v1/tenants/swipe`  
**Auth Required:** Yes (TENANT role)

**Request Payload:**

```json
{
  "propertyId": 1,
  "landlordId": 2,
  "direction": "RIGHT"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| propertyId | Long | Yes | Property ID |
| landlordId | Long | Yes | Landlord user ID |
| direction | SwipeDirection | Yes | LEFT (pass) or RIGHT (like) |

**Response Payload (200 OK):**

```json
{
  "swipeId": 1,
  "propertyId": 1,
  "tenantId": 1,
  "direction": "RIGHT",
  "swipedAt": "2026-03-25T10:00:00",
  "isMatch": true,
  "matchId": 1
}
```

---

## Landlord

### POST /api/v1/landlords/profile/create

Create a new landlord profile.

**Method:** `POST`  
**URL:** `/api/v1/landlords/profile/create`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "companyName": "Doe Properties LLC",
  "phone": "+1234567890",
  "addressLine1": "456 Business Ave",
  "city": "New York",
  "state": "NY",
  "zipCode": "10002",
  "bio": "Professional property management company with 10+ years experience",
  "profileImageUrl": "https://storage.example.com/images/landlord1.jpg"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| companyName | String | Yes | Company or business name |
| phone | String | No | Contact phone |
| addressLine1 | String | No | Business address |
| city | String | No | City |
| state | String | No | State |
| zipCode | String | No | ZIP code |
| bio | String | No | Business bio |
| profileImageUrl | String | No | Profile image URL |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "userId": 1,
  "companyName": "Doe Properties LLC",
  "phone": "+1234567890",
  "addressLine1": "456 Business Ave",
  "city": "New York",
  "state": "NY",
  "zipCode": "10002",
  "bio": "Professional property management company with 10+ years experience",
  "profileImageUrl": "https://storage.example.com/images/landlord1.jpg",
  "isVerified": false,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

---

### PUT /api/v1/landlords/profile/update

Update an existing landlord profile.

**Method:** `PUT`  
**URL:** `/api/v1/landlords/profile/update`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "companyName": "Doe Properties LLC",
  "phone": "+1987654321",
  "addressLine1": "789 New Address",
  "city": "New York",
  "state": "NY",
  "zipCode": "10003",
  "bio": "Updated: Professional property management with premium listings",
  "profileImageUrl": "https://storage.example.com/images/landlord2.jpg"
}
```

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "userId": 1,
  "companyName": "Doe Properties LLC",
  "phone": "+1987654321",
  "addressLine1": "789 New Address",
  "city": "New York",
  "state": "NY",
  "zipCode": "10003",
  "bio": "Updated: Professional property management with premium listings",
  "profileImageUrl": "https://storage.example.com/images/landlord2.jpg",
  "isVerified": false,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### GET /api/v1/landlords/profile

Get current landlord's profile.

**Method:** `GET`  
**URL:** `/api/v1/landlords/profile`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "userId": 1,
  "companyName": "Doe Properties LLC",
  "phone": "+1987654321",
  "addressLine1": "789 New Address",
  "city": "New York",
  "state": "NY",
  "zipCode": "10003",
  "bio": "Updated: Professional property management with premium listings",
  "profileImageUrl": "https://storage.example.com/images/landlord2.jpg",
  "isVerified": false,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### POST /api/v1/landlords/properties

Create a new property listing.

**Method:** `POST`  
**URL:** `/api/v1/landlords/properties`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "title": "Modern Downtown Apartment",
  "description": "Beautiful 2BR apartment in the heart of downtown with stunning city views",
  "propertyType": "APARTMENT",
  "addressLine1": "123 Main Street",
  "addressLine2": "Apt 4B",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "bedrooms": 2,
  "bathrooms": 1,
  "squareFeet": 950,
  "rentAmount": 2500.00,
  "depositAmount": 2500.00,
  "amenities": ["Gym", "Pool", "Doorman", "Laundry"],
  "hasParking": true,
  "hasAc": true,
  "hasFurnished": false,
  "petFriendly": true,
  "images": [
    "https://storage.example.com/prop1.jpg",
    "https://storage.example.com/prop2.jpg"
  ],
  "virtualTourUrl": "https://tours.example.com/prop1",
  "isAvailable": true,
  "availableFrom": "2026-04-01",
  "listingStatus": "ACTIVE",
  "locationIds": [1, 2]
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| title | String | Yes | Property title |
| description | String | Yes | Property description |
| propertyType | PropertyType | Yes | APARTMENT, HOUSE, CONDO, TOWNHOUSE |
| addressLine1 | String | Yes | Street address |
| addressLine2 | String | No | Apartment/Suite |
| city | String | Yes | City |
| state | String | Yes | State |
| zipCode | String | Yes | ZIP code |
| latitude | Double | No | GPS latitude |
| longitude | Double | No | GPS longitude |
| bedrooms | Integer | Yes | Number of bedrooms |
| bathrooms | Double | Yes | Number of bathrooms |
| squareFeet | Integer | No | Square footage |
| rentAmount | Double | Yes | Monthly rent |
| depositAmount | Double | No | Security deposit |
| amenities | List<String> | No | List of amenities |
| hasParking | Boolean | No | Has parking |
| hasAc | Boolean | No | Has air conditioning |
| hasFurnished | Boolean | No | Is furnished |
| petFriendly | Boolean | No | Allows pets |
| images | List<String> | No | Image URLs |
| virtualTourUrl | String | No | Virtual tour URL |
| isAvailable | Boolean | No | Is available for rent |
| availableFrom | LocalDate | No | Available date |
| listingStatus | ListingStatus | No | ACTIVE, INACTIVE, RENTED |
| locationIds | List<Long> | No | Associated location IDs |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "title": "Modern Downtown Apartment",
  "description": "Beautiful 2BR apartment in the heart of downtown with stunning city views",
  "propertyType": "APARTMENT",
  "addressLine1": "123 Main Street",
  "addressLine2": "Apt 4B",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "bedrooms": 2,
  "bathrooms": 1,
  "squareFeet": 950,
  "rentAmount": 2500.00,
  "depositAmount": 2500.00,
  "amenities": ["Gym", "Pool", "Doorman", "Laundry"],
  "hasParking": true,
  "hasAc": true,
  "hasFurnished": false,
  "petFriendly": true,
  "images": ["https://storage.example.com/prop1.jpg", "https://storage.example.com/prop2.jpg"],
  "virtualTourUrl": "https://tours.example.com/prop1",
  "isAvailable": true,
  "availableFrom": "2026-04-01",
  "listingStatus": "ACTIVE",
  "landlordId": 1,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

---

### PUT /api/v1/landlords/properties/{propertyId}

Update an existing property listing.

**Method:** `PUT`  
**URL:** `/api/v1/landlords/properties/{propertyId}`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "title": "Modern Downtown Apartment - Updated",
  "description": "Updated description with more details",
  "propertyType": "APARTMENT",
  "addressLine1": "123 Main Street",
  "addressLine2": "Apt 5B",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "bedrooms": 2,
  "bathrooms": 2,
  "squareFeet": 1000,
  "rentAmount": 2800.00,
  "depositAmount": 2800.00,
  "amenities": ["Gym", "Pool", "Doorman", "Laundry", "Rooftop"],
  "hasParking": true,
  "hasAc": true,
  "hasFurnished": true,
  "petFriendly": true,
  "images": ["https://storage.example.com/prop1.jpg", "https://storage.example.com/prop2.jpg", "https://storage.example.com/prop3.jpg"],
  "virtualTourUrl": "https://tours.example.com/prop1",
  "isAvailable": true,
  "availableFrom": "2026-04-15",
  "listingStatus": "ACTIVE",
  "locationIds": [1, 2, 3]
}
```

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "title": "Modern Downtown Apartment - Updated",
  "description": "Updated description with more details",
  "propertyType": "APARTMENT",
  "addressLine1": "123 Main Street",
  "addressLine2": "Apt 5B",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "bedrooms": 2,
  "bathrooms": 2,
  "squareFeet": 1000,
  "rentAmount": 2800.00,
  "depositAmount": 2800.00,
  "amenities": ["Gym", "Pool", "Doorman", "Laundry", "Rooftop"],
  "hasParking": true,
  "hasAc": true,
  "hasFurnished": true,
  "petFriendly": true,
  "images": ["https://storage.example.com/prop1.jpg", "https://storage.example.com/prop2.jpg", "https://storage.example.com/prop3.jpg"],
  "virtualTourUrl": "https://tours.example.com/prop1",
  "isAvailable": true,
  "availableFrom": "2026-04-15",
  "listingStatus": "ACTIVE",
  "landlordId": 1,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### GET /api/v1/landlords/properties

Get all properties for current landlord.

**Method:** `GET`  
**URL:** `/api/v1/landlords/properties`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |
| status | String | No | Filter by listing status |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "title": "Modern Downtown Apartment",
      "description": "Beautiful 2BR apartment...",
      "propertyType": "APARTMENT",
      "addressLine1": "123 Main Street",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "bedrooms": 2,
      "bathrooms": 1,
      "squareFeet": 950,
      "rentAmount": 2500.00,
      "depositAmount": 2500.00,
      "hasParking": true,
      "hasAc": true,
      "hasFurnished": false,
      "petFriendly": true,
      "images": ["https://storage.example.com/prop1.jpg"],
      "isAvailable": true,
      "availableFrom": "2026-04-01",
      "listingStatus": "ACTIVE",
      "landlordId": 1,
      "createdAt": "2026-03-25T10:00:00",
      "updatedAt": "2026-03-25T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### DELETE /api/v1/landlords/properties/{propertyId}

Delete a property listing.

**Method:** `DELETE`  
**URL:** `/api/v1/landlords/properties/{propertyId}`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "message": "Property deleted successfully"
}
```

---

### POST /api/v1/landlords/preferences

Create landlord tenant preferences.

**Method:** `POST`  
**URL:** `/api/v1/landlords/preferences`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "propertyId": 1,
  "preferredGenders": ["MALE", "FEMALE"],
  "preferredMaritalStatuses": ["SINGLE", "MARRIED"],
  "preferredEmploymentTypes": ["EMPLOYED", "SELF_EMPLOYED"],
  "preferredIncomeRanges": ["MEDIUM", "HIGH"],
  "preferredEducationLevels": ["BACHELORS", "MASTERS"],
  "minRentalHistoryYears": 1,
  "maxAge": 55,
  "minAge": 21,
  "acceptEvictionHistory": false,
  "locationIds": [1, 2],
  "isActive": true
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| propertyId | Long | Yes | Associated property ID |
| preferredGenders | List<Gender> | No | Preferred genders |
| preferredMaritalStatuses | List<MaritalStatus> | No | Preferred marital statuses |
| preferredEmploymentTypes | List<EmploymentType> | No | Preferred employment types |
| preferredIncomeRanges | List<IncomeRange> | No | Preferred income ranges |
| preferredEducationLevels | List<EducationLevel> | No | Preferred education levels |
| minRentalHistoryYears | Integer | No | Minimum rental history |
| maxAge | Integer | No | Maximum tenant age |
| minAge | Integer | No | Minimum tenant age |
| acceptEvictionHistory | Boolean | No | Accept tenants with eviction history |
| locationIds | List<Long> | No | Preferred location IDs |
| isActive | Boolean | No | Is preference active |

**Response Payload (201 Created):**

```json
{
  "id": 1,
  "landlordId": 1,
  "propertyId": 1,
  "preferredGenders": ["MALE", "FEMALE"],
  "preferredMaritalStatuses": ["SINGLE", "MARRIED"],
  "preferredEmploymentTypes": ["EMPLOYED", "SELF_EMPLOYED"],
  "preferredIncomeRanges": ["MEDIUM", "HIGH"],
  "preferredEducationLevels": ["BACHELORS", "MASTERS"],
  "minRentalHistoryYears": 1,
  "maxAge": 55,
  "minAge": 21,
  "acceptEvictionHistory": false,
  "locationIds": [1, 2],
  "isActive": true,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

---

### PUT /api/v1/landlords/preferences/{preferenceId}

Update landlord tenant preferences.

**Method:** `PUT`  
**URL:** `/api/v1/landlords/preferences/{preferenceId}`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "propertyId": 1,
  "preferredGenders": ["MALE", "FEMALE", "OTHER"],
  "preferredMaritalStatuses": ["SINGLE", "MARRIED", "DIVORCED"],
  "preferredEmploymentTypes": ["EMPLOYED", "SELF_EMPLOYED"],
  "preferredIncomeRanges": ["LOW", "MEDIUM", "HIGH"],
  "preferredEducationLevels": ["HIGH_SCHOOL", "BACHELORS", "MASTERS"],
  "minRentalHistoryYears": 2,
  "maxAge": 60,
  "minAge": 18,
  "acceptEvictionHistory": true,
  "locationIds": [1, 2, 3],
  "isActive": true
}
```

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "landlordId": 1,
  "propertyId": 1,
  "preferredGenders": ["MALE", "FEMALE", "OTHER"],
  "preferredMaritalStatuses": ["SINGLE", "MARRIED", "DIVORCED"],
  "preferredEmploymentTypes": ["EMPLOYED", "SELF_EMPLOYED"],
  "preferredIncomeRanges": ["LOW", "MEDIUM", "HIGH"],
  "preferredEducationLevels": ["HIGH_SCHOOL", "BACHELORS", "MASTERS"],
  "minRentalHistoryYears": 2,
  "maxAge": 60,
  "minAge": 18,
  "acceptEvictionHistory": true,
  "locationIds": [1, 2, 3],
  "isActive": true,
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

### GET /api/v1/landlords/preferences

Get all preferences for current landlord.

**Method:** `GET`  
**URL:** `/api/v1/landlords/preferences`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
[
  {
    "id": 1,
    "landlordId": 1,
    "propertyId": 1,
    "propertyTitle": "Modern Downtown Apartment",
    "preferredGenders": ["MALE", "FEMALE", "OTHER"],
    "preferredMaritalStatuses": ["SINGLE", "MARRIED", "DIVORCED"],
    "preferredEmploymentTypes": ["EMPLOYED", "SELF_EMPLOYED"],
    "preferredIncomeRanges": ["LOW", "MEDIUM", "HIGH"],
    "preferredEducationLevels": ["HIGH_SCHOOL", "BACHELORS", "MASTERS"],
    "minRentalHistoryYears": 2,
    "maxAge": 60,
    "minAge": 18,
    "acceptEvictionHistory": true,
    "locationIds": [1, 2, 3],
    "isActive": true,
    "createdAt": "2026-03-25T10:00:00",
    "updatedAt": "2026-03-25T12:00:00"
  }
]
```

---

### GET /api/v1/swipe/queue

Get paginated swipe queue of tenants (filtered applicants).

**Method:** `GET`  
**URL:** `/api/v1/swipe/queue`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| propertyId | Long | No | Filter by specific property |
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Results per page (default: 20, max: 100) |

**Response Payload (200 OK):**

```json
{
  "candidates": [
    {
      "tenantId": 1,
      "tenantProfileId": 1,
      "firstName": "John",
      "lastName": "Doe",
      "age": 30,
      "gender": "MALE",
      "maritalStatus": "SINGLE",
      "employmentType": "EMPLOYED",
      "employerName": "Tech Corp",
      "jobTitle": "Software Engineer",
      "incomeRange": "HIGH",
      "incomeVerified": true,
      "educationLevel": "MASTERS",
      "rentalHistoryYears": 5,
      "hasEvictionHistory": false,
      "isVerified": true,
      "kycStatus": "APPROVED",
      "profileCompletenessScore": 95,
      "bio": "Experienced professional seeking premium housing",
      "profileImageUrl": "https://storage.example.com/profile1.jpg",
      "matchScore": 95,
      "propertyId": 1,
      "propertyTitle": "Modern Downtown Apartment",
      "socialProfiles": [
        {
          "platform": "LINKEDIN",
          "profileUrl": "https://linkedin.com/in/johndoe",
          "isVerified": true
        }
      ]
    }
  ],
  "pagination": {
    "currentPage": 1,
    "pageSize": 20,
    "totalElements": 50,
    "totalPages": 3,
    "hasNext": true,
    "hasPrevious": false
  }
}
```

---

### POST /api/v1/swipe

Landlord swipes on a tenant (accept/reject).

**Method:** `POST`  
**URL:** `/api/v1/swipe`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "tenantId": 1,
  "propertyId": 1,
  "direction": "RIGHT"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| tenantId | Long | Yes | Tenant user ID |
| propertyId | Long | Yes | Property ID |
| direction | SwipeDirection | Yes | RIGHT (accept) or LEFT (reject) |

**Response Payload (200 OK):**

```json
{
  "swipeId": 1,
  "landlordId": 1,
  "tenantId": 1,
  "propertyId": 1,
  "direction": "RIGHT",
  "swipedAt": "2026-03-25T10:00:00",
  "isMatch": true,
  "matchId": 1
}
```

---

### GET /api/v1/landlords/applications

Get all applications for landlord's properties.

**Method:** `GET`  
**URL:** `/api/v1/landlords/applications`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| propertyId | Long | No | Filter by property |
| status | String | No | Filter by status |
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "propertyId": 1,
      "propertyTitle": "Modern Downtown Apartment",
      "tenantId": 2,
      "tenantName": "Jane Doe",
      "tenantProfileImageUrl": "https://storage.example.com/profile2.jpg",
      "status": "APPLIED",
      "coverLetter": "I am very interested in this property...",
      "moveInDate": "2026-04-01T00:00:00",
      "leaseDurationMonths": 12,
      "appliedAt": "2026-03-25T10:00:00",
      "updatedAt": "2026-03-25T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### PUT /api/v1/landlords/applications/{applicationId}/status

Update application status.

**Method:** `PUT`  
**URL:** `/api/v1/landlords/applications/{applicationId}/status`  
**Auth Required:** Yes (LANDLORD role)

**Request Payload:**

```json
{
  "status": "SHORTLISTED"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| status | ApplicationStatus | Yes | REVIEWING, SHORTLISTED, ACCEPTED, REJECTED |

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "propertyId": 1,
  "propertyTitle": "Modern Downtown Apartment",
  "tenantId": 2,
  "tenantName": "Jane Doe",
  "status": "SHORTLISTED",
  "coverLetter": "I am very interested in this property...",
  "moveInDate": "2026-04-01T00:00:00",
  "leaseDurationMonths": 12,
  "appliedAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T12:00:00"
}
```

---

## Matching

### GET /api/v1/matches

Get all matches for current user.

**Method:** `GET`  
**URL:** `/api/v1/matches`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| status | String | No | Filter by status (ACTIVE, UNMATCHED) |
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "propertyId": 1,
      "propertyTitle": "Modern Downtown Apartment",
      "landlordId": 1,
      "landlordName": "John Smith",
      "landlordProfileImageUrl": "https://storage.example.com/landlord1.jpg",
      "tenantId": 2,
      "tenantName": "Jane Doe",
      "tenantProfileImageUrl": "https://storage.example.com/tenant1.jpg",
      "matchStatus": "ACTIVE",
      "matchedAt": "2026-03-25T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### GET /api/v1/matches/{matchId}

Get specific match details.

**Method:** `GET`  
**URL:** `/api/v1/matches/{matchId}`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "id": 1,
  "propertyId": 1,
  "propertyTitle": "Modern Downtown Apartment",
  "propertyImageUrl": "https://storage.example.com/prop1.jpg",
  "propertyAddress": "123 Main Street, New York, NY 10001",
  "rentAmount": 2500.00,
  "landlordId": 1,
  "landlordName": "John Smith",
  "landlordPhone": "+1234567890",
  "landlordEmail": "john@example.com",
  "landlordProfileImageUrl": "https://storage.example.com/landlord1.jpg",
  "tenantId": 2,
  "tenantName": "Jane Doe",
  "tenantPhone": "+0987654321",
  "tenantEmail": "jane@example.com",
  "tenantProfileImageUrl": "https://storage.example.com/tenant1.jpg",
  "matchStatus": "ACTIVE",
  "matchedAt": "2026-03-25T10:00:00"
}
```

---

### DELETE /api/v1/matches/{matchId}/unmatch

Unmatch with a user.

**Method:** `DELETE`  
**URL:** `/api/v1/matches/{matchId}/unmatch`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "message": "Successfully unmatched"
}
```

---

### POST /api/v1/chat/initiate

Initiate a conversation with a match.

**Method:** `POST`  
**URL:** `/api/v1/chat/initiate`  
**Auth Required:** Yes

**Request Payload:**

```json
{
  "matchId": 1,
  "initialMessage": "Hi! I'm interested in your property."
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| matchId | Long | Yes | Match ID |
| initialMessage | String | Yes | First message in conversation |

**Response Payload (201 Created):**

```json
{
  "conversationId": 1,
  "matchId": 1,
  "participants": [
    { "userId": 1, "userName": "John Smith" },
    { "userId": 2, "userName": "Jane Doe" }
  ],
  "lastMessage": {
    "id": 1,
    "senderId": 2,
    "content": "Hi! I'm interested in your property.",
    "sentAt": "2026-03-25T10:00:00",
    "isRead": false
  },
  "createdAt": "2026-03-25T10:00:00",
  "updatedAt": "2026-03-25T10:00:00"
}
```

---

### GET /api/v1/chat/conversations

Get all conversations for current user.

**Method:** `GET`  
**URL:** `/api/v1/chat/conversations`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 20) |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "conversationId": 1,
      "matchId": 1,
      "propertyTitle": "Modern Downtown Apartment",
      "otherUserId": 2,
      "otherUserName": "Jane Doe",
      "otherUserProfileImageUrl": "https://storage.example.com/tenant1.jpg",
      "lastMessage": {
        "id": 1,
        "senderId": 2,
        "content": "Hi! I'm interested in your property.",
        "sentAt": "2026-03-25T10:00:00",
        "isRead": false
      },
      "unreadCount": 1,
      "createdAt": "2026-03-25T10:00:00",
      "updatedAt": "2026-03-25T10:00:00"
    }
  ],
  "page": 1,
  "pageSize": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### GET /api/v1/chat/conversations/{conversationId}/messages

Get messages in a conversation.

**Method:** `GET`  
**URL:** `/api/v1/chat/conversations/{conversationId}/messages`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| page | Integer | No | Page number (default: 1) |
| pageSize | Integer | No | Page size (default: 50) |

**Response Payload (200 OK):**

```json
{
  "content": [
    {
      "id": 1,
      "conversationId": 1,
      "senderId": 2,
      "senderName": "Jane Doe",
      "content": "Hi! I'm interested in your property.",
      "messageType": "TEXT",
      "sentAt": "2026-03-25T10:00:00",
      "isRead": true
    },
    {
      "id": 2,
      "conversationId": 1,
      "senderId": 1,
      "senderName": "John Smith",
      "content": "Hello Jane! Thanks for your interest. Would you like to schedule a viewing?",
      "messageType": "TEXT",
      "sentAt": "2026-03-25T10:05:00",
      "isRead": true
    }
  ],
  "page": 1,
  "pageSize": 50,
  "totalElements": 2,
  "totalPages": 1
}
```

---

### POST /api/v1/chat/conversations/{conversationId}/messages

Send a message in a conversation.

**Method:** `POST`  
**URL:** `/api/v1/chat/conversations/{conversationId}/messages`  
**Auth Required:** Yes

**Request Payload:**

```json
{
  "content": "Yes, I'd love to schedule a viewing this weekend.",
  "messageType": "TEXT"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| content | String | Yes | Message content |
| messageType | String | No | TEXT, IMAGE, PROPERTY_LINK (default: TEXT) |

**Response Payload (201 Created):**

```json
{
  "id": 3,
  "conversationId": 1,
  "senderId": 2,
  "senderName": "Jane Doe",
  "content": "Yes, I'd love to schedule a viewing this weekend.",
  "messageType": "TEXT",
  "sentAt": "2026-03-25T10:10:00",
  "isRead": false
}
```

---

### PUT /api/v1/chat/conversations/{conversationId}/messages/read

Mark messages as read.

**Method:** `PUT`  
**URL:** `/api/v1/chat/conversations/{conversationId}/messages/read`  
**Auth Required:** Yes

**Request Payload:** Empty (no body required)

**Response Payload (200 OK):**

```json
{
  "message": "Messages marked as read"
}
```

---

## Common Data Types

### Enums

| Enum | Values |
|------|--------|
| UserRole | TENANT, LANDLORD |
| Gender | MALE, FEMALE, OTHER |
| MaritalStatus | SINGLE, MARRIED, DIVORCED, WIDOWED |
| EmploymentType | EMPLOYED, SELF_EMPLOYED, UNEMPLOYED |
| IncomeRange | LOW, MEDIUM, HIGH |
| EducationLevel | HIGH_SCHOOL, BACHELORS, MASTERS, DOCTORATE |
| PropertyType | APARTMENT, HOUSE, CONDO, TOWNHOUSE |
| ListingStatus | ACTIVE, INACTIVE, RENTED |
| SwipeDirection | LEFT, RIGHT |
| MatchStatus | ACTIVE, UNMATCHED |
| SocialPlatform | LINKEDIN, TWITTER, INSTAGRAM, FACEBOOK |
| ApplicationStatus | APPLIED, REVIEWING, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN |
| TenantProfile.KycStatus | PENDING, APPROVED, REJECTED |
| Message.MessageType | TEXT, IMAGE, PROPERTY_LINK |

### Pagination Response Format

All paginated endpoints return:

```json
{
  "content": [...],
  "page": 1,
  "pageSize": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

### Error Response Format

```json
{
  "error": "Error Type",
  "message": "Detailed error message",
  "timestamp": "2026-03-25T10:00:00"
}
```

### Standard HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Resource already exists |
| 500 | Internal Server Error - Server failure |

---

## Version History

| Version | Date | Description |
|---------|------|-------------|
| 1.0 | 2026-03-25 | Initial API design |

## Notes

- All timestamps are in ISO 8601 format (UTC)
- All monetary values are in USD
- Pagination is 1-indexed (page 1 is the first page)
- Maximum page size is 100
- Default page size is 20
- All endpoints return JSON responses
- JWT tokens expire after 24 hours (configurable)

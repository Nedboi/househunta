# Google OAuth2 and Data Seeding Implementation

## Overview
This document describes the implementation of Google OAuth2 authentication and data seeding for the HouseHunt application.

## Google OAuth2 Authentication

### 1. Dependencies Added
- Added `spring-boot-starter-oauth2-client` to `pom.xml`

### 2. User Entity Updates
Added the following fields to `User` entity:
- `authProvider` - Authentication provider (LOCAL or GOOGLE)
- `providerId` - Google user ID
- `oauthAccessToken` - Google OAuth2 access token
- `oauthRefreshToken` - Google OAuth2 refresh token

### 3. Configuration
Added Google OAuth2 configuration to `application.properties`:
```properties
spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
spring.security.oauth2.client.registration.google.scope=profile,email
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/google
```

**Environment Variables Required:**
- `GOOGLE_CLIENT_ID` - Your Google OAuth2 client ID
- `GOOGLE_CLIENT_SECRET` - Your Google OAuth2 client secret

### 4. Security Configuration
Updated `SecurityConfig` to support OAuth2 login:
- Added OAuth2 login endpoint configuration
- Configured custom OAuth2 user service
- Added OAuth2 authentication success handler

### 5. OAuth2 Flow
1. User clicks "Sign in with Google"
2. User is redirected to Google for authentication
3. Google redirects back with authorization code
4. Spring Security exchanges code for access token
5. `CustomOAuth2UserService` processes user info
6. `GoogleOAuth2Service` creates/updates user in database
7. JWT token is generated and returned to frontend

**Endpoints:**
- `/oauth2/authorization/google` - Initiate Google OAuth2 login
- `/login/oauth2/code/google` - OAuth2 callback endpoint

## Data Seeding

### Overview
The `DataSeeder` class seeds the database with:
- 30 Lagos locations (areas)
- 20 landlords
- 100 properties (5 per landlord)

### Seeded Data Details

**Locations:**
Ikeja, Lekki, Victoria Island, Ikoyi, Yaba, Surulere, Gbagada, Maryland, Ojodu, Magodo, Apapa, Festac Town, Mushin, Agege, Ikorodu, Epe, Badagry, Ajah, Sangotedo, Chevron Drive, VGC, Ilupeju, Oshodi, Isolo, Amuwo Odofin, Satellite Town, Ketu, Ojota, Allen Avenue, Wuse

**Landlords:**
- Email format: `landlord1@househunt.ng` to `landlord20@househunt.ng`
- Password: `password123` (for all landlords)
- Phone: Random Nigerian phone numbers
- KYC Status: Mixed (APPROVED for every 3rd landlord, PENDING for others)

**Properties:**
- Property Types: APARTMENT, HOUSE, CONDO, TOWNHOUSE, STUDIO
- Bedrooms: 1-5
- Bathrooms: 1-4
- Rent: ₦500,000 - ₦3,000,000
- Deposit: 10% of rent
- Amenities: Random selection from 10 options
- Images: Unsplash placeholder URLs
- All properties are ACTIVE and available

### How to Run Seeding
The seeder runs automatically on application startup if the database is empty. It checks if properties exist before seeding to prevent duplicates.

```bash
mvn spring-boot:run
```

## Testing

### Test Google OAuth2
1. Set environment variables:
   ```bash
   export GOOGLE_CLIENT_ID=your-client-id
   export GOOGLE_CLIENT_SECRET=your-client-secret
   ```

2. Navigate to: `http://localhost:8080/oauth2/authorization/google`

3. Complete Google authentication

4. You should receive a JWT token in the response

### Test Seeded Data
1. Start the application
2. Login as a landlord:
   - Email: `landlord1@househunt.ng`
   - Password: `password123`
3. Check properties via API:
   ```bash
   curl -H "Authorization: Bearer <token>" http://localhost:8080/api/v1/properties
   ```

## Files Created/Modified

### Created
- `src/main/java/com/househunt/service/GoogleOAuth2Service.java`
- `src/main/java/com/househunt/security/CustomOAuth2UserService.java`
- `src/main/java/com/househunt/security/OAuth2AuthenticationSuccessHandler.java`
- `src/main/java/com/househunt/config/DataSeeder.java`

### Modified
- `pom.xml` - Added OAuth2 client dependency
- `src/main/java/com/househunt/model/entity/User.java` - Added OAuth fields
- `src/main/java/com/househunt/security/SecurityConfig.java` - Added OAuth2 configuration
- `src/main/resources/application.properties` - Added Google OAuth2 properties

## Security Considerations

1. **Environment Variables**: Google OAuth2 credentials must be set via environment variables
2. **Token Storage**: OAuth2 access and refresh tokens are stored in the User entity
3. **Password**: Seeded landlords use a simple password - change in production
4. **HTTPS**: Google OAuth2 requires HTTPS in production

## Next Steps

1. Configure Google OAuth2 credentials in Google Cloud Console
2. Add frontend integration for Google Sign-In button
3. Implement token refresh logic for expired OAuth2 tokens
4. Add unit tests for OAuth2 flow
5. Add more comprehensive seed data if needed

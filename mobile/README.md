# HouseHunta Mobile App

React Native mobile application for the HouseHunta rental matching platform. Connects landlords and tenants through swipe-based property discovery.

## Prerequisites

- Node.js >= 18
- React Native CLI or Expo CLI
- Android Studio (for Android builds)
- Xcode (for iOS builds, macOS only)

## Setup

```bash
cd mobile
npm install
npx react-native run-android  # or: npx react-native run-ios
```

## Project Structure

```
mobile/
├── App.tsx                    # Root component
├── index.js                   # App registration
├── app.json                   # App configuration
├── package.json               # Dependencies
├── tsconfig.json              # TypeScript config
├── metro.config.js            # Metro bundler config
├── babel.config.js            # Babel config
├── src/
│   ├── api/
│   │   └── client.ts          # Shared API client (axios + all endpoints)
│   ├── contexts/
│   │   └── AuthContext.tsx    # Auth context with token persistence
│   ├── components/
│   │   ├── TabBarIcon.tsx     # Tab navigation icons
│   │   └── PropertyCard.tsx   # Reusable property card
│   ├── hooks/                 # Custom hooks
│   ├── navigation/
│   │   ├── AppNavigator.tsx   # Root stack navigator
│   │   ├── TenantTabs.tsx     # Tenant bottom tabs
│   │   └── LandlordTabs.tsx   # Landlord bottom tabs
│   ├── screens/
│   │   ├── AuthScreen.tsx     # Login/Register
│   │   ├── auth/
│   │   │   └── SelectRoleScreen.tsx
│   │   ├── tenant/
│   │   │   ├── BrowseScreen.tsx
│   │   │   ├── SwipeScreen.tsx
│   │   │   ├── ChatListScreen.tsx
│   │   │   ├── MatchesScreen.tsx
│   │   │   └── ProfileScreen.tsx
│   │   └── landlord/
│   │       ├── DashboardScreen.tsx
│   │       ├── PropertiesScreen.tsx
│   │       ├── MatchesScreen.tsx
│   │       └── ProfileScreen.tsx
│   └── types/
│       └── index.ts           # Shared TypeScript interfaces
└── assets/
    ├── icon.png               # App icon
    └── splash.png             # Splash screen
```

## API Endpoints

The mobile app shares the same REST API as the web PWA. All endpoints are under `/api/v1/`:

- **Auth**: `/auth/register`, `/auth/login`, `/auth/me`, `/auth/logout`, `/auth/refresh`
- **Properties**: `/properties`, `/properties/{id}`, `/properties/{id}/apply`
- **Swipe**: `/swipe/queue`, `/swipe/action`, `/swipe/matches`
- **Locations**: `/locations`, `/locations/search`
- **Settings**: `/settings/profile`, `/settings/preferences`
- **Appointments**: `/appointments`

## Configuration

API URL is configured per environment in `app.json`:
- Development: `http://localhost:8080/api/v1` (or `http://10.0.2.2:8080/api/v1` for Android emulator)
- Production: `https://househunta-api.com.ng/api/v1`

## Building for Production

```bash
# Android
cd mobile && npx react-native build-android --mode=release

# iOS
cd mobile && npx react-native build-ios --mode=Release
```

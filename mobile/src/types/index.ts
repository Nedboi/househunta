export type UserRole = 'TENANT' | 'LANDLORD' | 'AGENT' | 'ADMIN';

export interface User {
  id: number;
  name: string;
  email: string;
  role: UserRole;
  profileCompleted?: boolean;
  landlordProfile?: LandlordProfile;
  tenantProfile?: TenantProfile;
  createdAt: string;
  updatedAt: string;
}

export interface LandlordProfile {
  id: number;
  user: User;
  companyName?: string;
  bio?: string;
  verified: boolean;
  verifiedAt?: string;
  licenseUrl?: string;
  preferredLocations: Location[];
}

export interface TenantProfile {
  id: number;
  user: User;
  preferredLocations: Location[];
  budgetMin?: number;
  budgetMax?: number;
  preferredPropertyTypes: string[];
  minBedrooms?: number;
  minBathrooms?: number;
}

export interface Property {
  id: number;
  title: string;
  description: string;
  price: number;
  location: Location;
  landlord: LandlordProfile;
  bedrooms: number;
  bathrooms: number;
  squareMeters: number;
  propertyType: string;
  imageUrl: string;
  imageUrls: string[];
  amenities: Amenity[];
  features: PropertyFeatures;
  rating: number;
  available: boolean;
  featured: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface PropertyFeatures {
  verified: boolean;
  featured: boolean;
  new: boolean;
}

export interface Location {
  id: number;
  name: string;
  parentId: number | null;
  children?: Location[];
  properties?: number;
}

export interface Amenity {
  id: number;
  name: string;
  icon: string;
}

export interface Conversation {
  id: number;
  otherUser: User;
  lastMessage?: Message;
  unreadCount: number;
  updatedAt: string;
}

export interface Message {
  id: number;
  conversationId: number;
  senderId: number;
  content: string;
  createdAt: string;
  read: boolean;
}

export interface SwipeMatch {
  id: number;
  tenantId: number;
  propertyId: number;
  matchDate: string;
  status: string;
  propertyTitle?: string;
  tenantName?: string;
}

export interface PropertyAlert {
  id: number;
  title: string;
  message: string;
  read: boolean;
  createdAt: string;
  propertyId?: number;
}

export interface Appointment {
  id: number;
  matchId: number;
  tenantId: number;
  agentId?: number;
  propertyId: number;
  scheduledAt: string;
  status: string;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface AuthResponse {
  token: string;
  refreshToken?: string;
  role: UserRole;
  userId: number;
  message?: string;
}

export type RootStackParamList = {
  Auth: undefined;
  Main: undefined;
  SelectRole: undefined;
};

export type MainTabParamList = {
  Browse: undefined;
  Swipes: undefined;
  Chats: undefined;
  Matches: undefined;
  Report: undefined;
  Profile: undefined;
};

export type LandlordTabParamList = {
  Dashboard: undefined;
  Properties: undefined;
  Matches: undefined;
  Profile: undefined;
};

export interface ApiResponse<T> {
  data: T;
  message?: string;
  status: number;
}

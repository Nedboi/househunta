import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage';

const PRODUCTION_API = 'https://househunta-api.com.ng/api/v1';
const DEVELOPMENT_API = 'http://10.0.2.2:8080/api/v1';
const LOCAL_DEV_API = 'http://localhost:8080/api/v1';

export const API_CONFIG = {
  prod: PRODUCTION_API,
  dev: __DEV__ ? (typeof window !== 'undefined' && window.location?.hostname === 'localhost' ? LOCAL_DEV_API : DEVELOPMENT_API) : DEVELOPMENT_API,
  baseUrl: __DEV__ ? DEVELOPMENT_API : PRODUCTION_API,
};

class ApiClient {
  private client: AxiosInstance;
  private baseURL: string;

  constructor() {
    this.baseURL = API_CONFIG.baseUrl;
    this.client = axios.create({
      baseURL: this.baseURL,
      timeout: 15000,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    this.client.interceptors.request.use(
      async (config: AxiosRequestConfig) => {
        const token = await AsyncStorage.getItem('token');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    this.client.interceptors.response.use(
      (response: AxiosResponse) => response,
      async (error) => {
        if (error.response?.status === 401) {
          await AsyncStorage.removeItem('token');
          await AsyncStorage.removeItem('userRole');
          await AsyncStorage.removeItem('userId');
        }
        return Promise.reject(error);
      }
    );
  }

  private extractData = (response: AxiosResponse) => {
    const data = response.data;
    if (data && Object.prototype.hasOwnProperty.call(data, 'data')) {
      return data.data;
    }
    return data;
  };

  async get<T>(path: string, config?: AxiosRequestConfig): Promise<T> {
    const res = await this.client.get(path, config);
    return this.extractData(res);
  }

  async post<T>(path: string, body?: any, config?: AxiosRequestConfig): Promise<T> {
    const res = await this.client.post(path, body, config);
    return this.extractData(res);
  }

  async put<T>(path: string, body?: any, config?: AxiosRequestConfig): Promise<T> {
    const res = await this.client.put(path, body, config);
    return this.extractData(res);
  }

  async delete<T>(path: string, config?: AxiosRequestConfig): Promise<T> {
    const res = await this.client.delete(path, config);
    return this.extractData(res);
  }

  getRawClient() {
    return this.client;
  }
}

export const apiClient = new ApiClient();

export const AuthAPI = {
  login: (email: string, password: string) =>
    apiClient.post('/auth/login', { email, password }),
  register: (data: { name: string; email: string; password: string; role: string }) =>
    apiClient.post('/auth/register', data),
  logout: () => apiClient.post('/auth/logout'),
  getCurrentUser: () => apiClient.get('/auth/me'),
  refresh: (refreshToken: string) =>
    apiClient.post('/auth/refresh', { refreshToken }),
};

export const PropertyAPI = {
  getAll: (page = 0, size = 20) =>
    apiClient.get(`/properties?page=${page}&size=${size}`),
  getById: (id: number) => apiClient.get(`/properties/${id}`),
  getByLocation: (request: any) => apiClient.post('/properties/locations', request),
  create: (data: any) => apiClient.post('/properties', data),
  update: (id: number, data: any) => apiClient.put(`/properties/${id}`, data),
  delete: (id: number) => apiClient.delete(`/properties/${id}`),
  apply: (propertyId: number, data: any) =>
    apiClient.post(`/properties/${propertyId}/apply`, data),
  getApplications: (propertyId: number) =>
    apiClient.get(`/properties/${propertyId}/applications`),
};

export const SwipeAPI = {
  getQueue: (page = 1, pageSize = 20, propertyId?: number) =>
    apiClient.get(`/swipe/queue?page=${page}&pageSize=${pageSize}${propertyId ? `&propertyId=${propertyId}` : ''}`),
  swipe: (tenantId: number, propertyId: number, direction: 'RIGHT' | 'LEFT' | 'UP', reason?: string) =>
    apiClient.post(`/swipe/action?tenantId=${tenantId}&propertyId=${propertyId}&direction=${direction}${reason ? `&reason=${encodeURIComponent(reason)}` : ''}`),
  getMatches: () => apiClient.get('/swipe/matches'),
  getMatchCount: (propertyId?: number) =>
    apiClient.get(`/swipe/queue/count${propertyId ? `?propertyId=${propertyId}` : ''}`),
  triggerReFilter: () => apiClient.post('/swipe/refilter'),
  clearCache: () => apiClient.delete('/swipe/cache'),
  unmatch: (tenantId: number, propertyId: number) =>
    apiClient.delete(`/swipe/match?tenantId=${tenantId}&propertyId=${propertyId}`),
};

export const LocationAPI = {
  getAll: () => apiClient.get('/locations'),
  search: (query: string) => apiClient.get(`/locations/search?q=${query}`),
  getRoot: () => apiClient.get('/locations/root'),
  getChildren: (parentId: number) => apiClient.get(`/locations/${parentId}/children`),
  getPreferred: () => apiClient.get('/locations/tenant/preferred'),
  setPreferred: (locations: number[]) =>
    apiClient.post('/locations/tenant/preferred', { locations }),
  getProperties: (locationId: number) =>
    apiClient.get(`/locations/tenant/properties?locationId=${locationId}`),
};

export const SettingsAPI = {
  getProfile: () => apiClient.get('/settings/profile'),
  updateProfile: (data: any) => apiClient.put('/settings/profile', data),
  getTenantProfile: () => apiClient.get('/settings/tenant-profile'),
  updateTenantProfile: (data: any) => apiClient.put('/settings/tenant-profile', data),
  getLandlordProfile: () => apiClient.get('/settings/landlord-profile'),
  updateLandlordProfile: (data: any) => apiClient.put('/settings/landlord-profile', data),
  getPreferences: () => apiClient.get('/settings/preferences'),
  updatePreferences: (data: any) => apiClient.put('/settings/preferences', data),
  getSocialProfiles: () => apiClient.get('/settings/social-profiles'),
  linkSocialProfile: (platform: string, profileUrl: string) =>
    apiClient.post('/settings/social-profiles', { platform, profileUrl }),
  unlinkSocialProfile: (platform: string) =>
    apiClient.delete(`/settings/social-profiles/${platform}`),
  getWhatsAppPreferences: () => apiClient.get('/settings/whatsapp'),
  updateWhatsAppPreferences: (data: any) => apiClient.put('/settings/whatsapp', data),
};

export const PropertyAlertAPI = {
  getAll: () => apiClient.get('/property-alerts'),
  getUnreadCount: () => apiClient.get('/property-alerts/unread/count'),
  getUnread: () => apiClient.get('/property-alerts/unread'),
  markAsRead: (alertId: number) => apiClient.put(`/property-alerts/${alertId}/read`),
  markAllAsRead: () => apiClient.put('/property-alerts/read-all'),
  getProperty: (alertId: number) => apiClient.get(`/property-alerts/${alertId}/property`),
};

export const NotificationAPI = {
  getAll: () => apiClient.get('/notifications'),
  getUnreadCount: () => apiClient.get('/notifications/unread/count'),
  markAllAsRead: () => apiClient.put('/notifications/read-all'),
  markAsRead: (id: number) => apiClient.put(`/notifications/${id}/read`),
};

export const AppointmentAPI = {
  book: (data: any) => apiClient.post('/appointments', data),
  confirm: (id: number) => apiClient.put(`/appointments/${id}/confirm`),
  cancel: (id: number) => apiClient.put(`/appointments/${id}/cancel`),
  reschedule: (id: number, newDate: string) =>
    apiClient.put(`/appointments/${id}/reschedule`, { newDate }),
  complete: (id: number) => apiClient.put(`/appointments/${id}/complete`),
  getById: (id: number) => apiClient.get(`/appointments/${id}`),
  getByTenant: (tenantId: number) => apiClient.get(`/appointments/tenant/${tenantId}`),
  getByAgent: (agentId: number) => apiClient.get(`/appointments/agent/${agentId}`),
  getUpcoming: (tenantId: number) => apiClient.get(`/appointments/tenant/${tenantId}/upcoming`),
  getByMatch: (matchId: number) => apiClient.get(`/appointments/match/${matchId}`),
  getAgentAvailability: (agentId: number) =>
    apiClient.get(`/appointments/agent/${agentId}/availability`),
  getAvailableSlots: (agentId: number, date: string) =>
    apiClient.get(`/appointments/agent/${agentId}/available-slots?date=${date}`),
};

export const ReportAPI = {
  reportUser: (userId: number, request: { reason: string; details: string }) =>
    apiClient.post(`/reports/users/${userId}`, request),
  reportProperty: (propertyId: number, request: { reason: string; details: string }) =>
    apiClient.post(`/reports/properties/${propertyId}`, request),
  getMyReports: (page?: number, size?: number) =>
    apiClient.get(`/reports/my?page=${page || 0}&size=${size || 20}`),
  getReasons: () => apiClient.get('/reports/reasons'),
};

// HouseHunta - API Service and Utilities

// In production (househunta.com.ng), API is proxied via cPanel's reverse proxy
// The backend is at /api/v1 through the Apache reverse proxy
// In development, it connects directly to localhost:8080
// API Base URL Configuration
// ========================================
// cPanel Setup: When you create a Java App in cPanel with
// "Application URL" set to "househunta.com.ng/api", cPanel's
// Apache reverse proxy forwards /api/* to the Java backend.
// So the frontend at / calls /api/v1/* which reaches the backend.
//
// Development: Direct connection to localhost:8080
// ========================================
const API_BASE_URL = (() => {
    const hostname = window.location.hostname;
    // Production domain - use relative path through cPanel reverse proxy
    if (hostname === 'househunta.com.ng' || hostname === 'www.househunta.com.ng') {
        // cPanel proxy forwards /api/* to the Java backend automatically
        return '/api/v1';
    }
    // Local development - direct connection
    return `${window.location.protocol}//${hostname}:8080/api/v1`;
})();

// ========================================
// A/B Testing Support
// ========================================

const ABTest = {
    // Get user's assigned variant for an experiment
    getVariant: async (experimentId) => {
        // Check localStorage first for cached assignment
        const cachedVariant = localStorage.getItem(`ab_${experimentId}`);
        if (cachedVariant) return cachedVariant;

        // Fetch from server
        try {
            const response = await fetch(`${API_BASE_URL}/abtest/variant/${experimentId}`, {
                headers: getAuthHeaders()
            });
            if (response.ok) {
                const data = await response.json();
                localStorage.setItem(`ab_${experimentId}`, data.variant);
                return data.variant;
            }
        } catch (e) {
            console.warn('Failed to fetch A/B variant:', e);
        }

        // Default to control if server unavailable
        return 'control';
    },

    // Track an event for A/B testing
    track: async (experimentId, eventName, metadata = {}) => {
        try {
            await fetch(`${API_BASE_URL}/abtest/track`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    experimentId,
                    eventName,
                    metadata,
                    timestamp: new Date().toISOString()
                })
            });
        } catch (e) {
            console.warn('Failed to track A/B event:', e);
        }
    }
};

// ========================================
// Loading State Management
// ========================================

const LoadingManager = {
    // Store for loading states
    states: new Map(),

    // Show loading with custom message
    show: (key, message = 'Loading...') => {
        LoadingManager.states.set(key, true);
        LoadingManager.updateUI();
    },

    // Hide loading
    hide: (key) => {
        LoadingManager.states.delete(key);
        LoadingManager.updateUI();
    },

    // Check if anything is loading
    isLoading: () => LoadingManager.states.size > 0,

    // Update UI based on loading state
    updateUI: () => {
        const isLoading = LoadingManager.isLoading();

        // Show/hide global loading overlay
        let overlay = document.getElementById('global-loading-overlay');
        if (!overlay && isLoading) {
            overlay = document.createElement('div');
            overlay.id = 'global-loading-overlay';
            overlay.className = 'loading-overlay';
            overlay.innerHTML = `
                <div class="loading-spinner"></div>
                <p class="loading-message">Loading...</p>
            `;
            document.body.appendChild(overlay);
        } else if (overlay && !isLoading) {
            overlay.remove();
        }

        // Update all elements with data-loading attribute
        document.querySelectorAll('[data-loading]').forEach(el => {
            if (isLoading) {
                el.classList.add('loading');
                el.setAttribute('disabled', 'disabled');
            } else {
                el.classList.remove('loading');
                el.removeAttribute('disabled');
            }
        });

        // Update skeleton loaders
        document.querySelectorAll('.skeleton-loader').forEach(el => {
            el.classList.toggle('skeleton-loading', isLoading);
        });
    },

    // Wrap an async function with loading state
    wrap: async (key, asyncFn) => {
        LoadingManager.show(key);
        try {
            return await asyncFn();
        } finally {
            LoadingManager.hide(key);
        }
    }
};

// ========================================
// Offline Support
// ========================================

const OfflineManager = {
    // Check if online
    isOnline: () => navigator.onLine,

    // Show offline indicator
    showOfflineIndicator: () => {
        let indicator = document.getElementById('offline-indicator');
        if (!indicator) {
            indicator = document.createElement('div');
            indicator.id = 'offline-indicator';
            indicator.className = 'offline-indicator';
            indicator.innerHTML = `
                <span class="offline-icon">📡</span>
                <span class="offline-text">You're offline. Some features may be unavailable.</span>
            `;
            document.body.appendChild(indicator);
        }
        indicator.classList.add('visible');
    },

    // Hide offline indicator
    hideOfflineIndicator: () => {
        const indicator = document.getElementById('offline-indicator');
        if (indicator) {
            indicator.classList.remove('visible');
        }
    },

    // Initialize offline detection
    init: () => {
        window.addEventListener('online', OfflineManager.hideOfflineIndicator);
        window.addEventListener('offline', OfflineManager.showOfflineIndicator);

        if (!navigator.onLine) {
            OfflineManager.showOfflineIndicator();
        }
    },

    // Queue requests for when back online
    requestQueue: [],

    // Add request to queue
    queueRequest: (request) => {
        OfflineManager.requestQueue.push({
            ...request,
            timestamp: Date.now()
        });
        localStorage.setItem('offline_queue', JSON.stringify(OfflineManager.requestQueue));
    },

    // Process queued requests when back online
    processQueue: async () => {
        const queue = JSON.parse(localStorage.getItem('offline_queue') || '[]');

        for (const request of queue) {
            try {
                await fetch(request.url, request.options);
            } catch (e) {
                console.warn('Failed to process queued request:', e);
            }
        }

        localStorage.removeItem('offline_queue');
        OfflineManager.requestQueue = [];
    },

    // Wrap fetch with offline support
    fetch: async (url, options = {}) => {
        if (!navigator.onLine) {
            // Queue the request for later
            OfflineManager.queueRequest({ url, options });
            throw new Error('OFFLINE - Request queued');
        }

        try {
            const response = await fetch(url, options);

            // Handle server offline (5xx errors)
            if (!response.ok && navigator.onLine) {
                throw new Error(`HTTP ${response.status}`);
            }

            return response;
        } catch (error) {
            if (!navigator.onLine) {
                OfflineManager.queueRequest({ url, options });
                throw new Error('OFFLINE - Request queued');
            }
            throw error;
        }
    }
};

// Initialize offline detection
OfflineManager.init();

// ========================================
// Auth API
// ========================================

const AuthAPI = {
    register: async (userData) => {
        LoadingManager.show('auth-register');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(userData)
            });
            return response.json();
        } finally {
            LoadingManager.hide('auth-register');
        }
    },

    login: async (credentials) => {
        LoadingManager.show('auth-login');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(credentials)
            });
            const data = await response.json();
            if (data.token) {
                setAuthToken(data.token);
            }
            return data;
        } finally {
            LoadingManager.hide('auth-login');
        }
    },

    getCurrentUser: async () => {
        LoadingManager.show('auth-me');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/auth/me`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('auth-me');
        }
    }
};

// ========================================
// Property API
// ========================================

const PropertyAPI = {
    getAll: async (page = 0, size = 20) => {
        LoadingManager.show('property-list');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties?page=${page}&size=${size}`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('property-list');
        }
    },

    getById: async (id) => {
        LoadingManager.show(`property-${id}`);
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/${id}`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide(`property-${id}`);
        }
    },

    create: async (propertyData) => {
        LoadingManager.show('property-create');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(propertyData)
            });
            return response.json();
        } finally {
            LoadingManager.hide('property-create');
        }
    },

    update: async (id, propertyData) => {
        LoadingManager.show(`property-update-${id}`);
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/${id}`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(propertyData)
            });
            return response.json();
        } finally {
            LoadingManager.hide(`property-update-${id}`);
        }
    },

    delete: async (id) => {
        LoadingManager.show(`property-delete-${id}`);
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/${id}`, {
                method: 'DELETE',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide(`property-delete-${id}`);
        }
    },

    // Location-based filtering
    getByLocation: async (request) => {
        LoadingManager.show('property-location');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/locations`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(request)
            });
            return response.json();
        } finally {
            LoadingManager.hide('property-location');
        }
    },

    // Apply to property
    apply: async (propertyId, applicationData) => {
        LoadingManager.show(`property-apply-${propertyId}`);
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/${propertyId}/apply`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(applicationData)
            });
            return response.json();
        } finally {
            LoadingManager.hide(`property-apply-${propertyId}`);
        }
    },

    getApplications: async (propertyId) => {
        LoadingManager.show(`property-applications-${propertyId}`);
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/properties/${propertyId}/applications`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide(`property-applications-${propertyId}`);
        }
    }
};

// ========================================
// Swipe API
// ========================================

const SwipeAPI = {
    /**
     * Get swipe queue for landlord
     * @param {number} page - page number (1-based)
     * @param {number} pageSize - results per page
     * @param {number} propertyId - optional property ID to filter by
     */
    getQueue: async (page = 1, pageSize = 20, propertyId = null) => {
        LoadingManager.show('swipe-queue');
        try {
            let url = `${API_BASE_URL}/swipe/queue?page=${page}&pageSize=${pageSize}`;
            if (propertyId) {
                url += `&propertyId=${propertyId}`;
            }
            const response = await OfflineManager.fetch(url, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-queue');
        }
    },

    /**
     * Record a swipe action
     * @param {number} tenantId - tenant user ID
     * @param {number} propertyId - property ID
     * @param {string} direction - 'RIGHT' for like, 'LEFT' for pass, 'UP' for super-like
     * @param {string} reason - optional reason
     */
    swipe: async (tenantId, propertyId, direction, reason = null) => {
        LoadingManager.show('swipe-action');
        try {
            let url = `${API_BASE_URL}/swipe/action?tenantId=${tenantId}&propertyId=${propertyId}&direction=${direction}`;
            if (reason) {
                url += `&reason=${encodeURIComponent(reason)}`;
            }
            const response = await OfflineManager.fetch(url, {
                method: 'POST',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-action');
        }
    },

    /**
     * Get all matches for current user
     */
    getMatches: async () => {
        LoadingManager.show('swipe-matches');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/swipe/matches`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-matches');
        }
    },

    /**
     * Get count of matching tenants
     * @param {number} propertyId - optional property ID
     */
    getMatchCount: async (propertyId = null) => {
        let url = `${API_BASE_URL}/swipe/queue/count`;
        if (propertyId) {
            url += `?propertyId=${propertyId}`;
        }
        const response = await OfflineManager.fetch(url, {
            headers: getAuthHeaders()
        });
        return response.json();
    },

    /**
     * Trigger re-filter when preferences change
     */
    triggerReFilter: async () => {
        LoadingManager.show('swipe-refilter');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/swipe/refilter`, {
                method: 'POST',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-refilter');
        }
    },

    /**
     * Clear cache
     */
    clearCache: async () => {
        LoadingManager.show('swipe-cache');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/swipe/cache`, {
                method: 'DELETE',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-cache');
        }
    },

    /**
     * Unmatch a previous match
     * @param {number} tenantId - tenant user ID
     * @param {number} propertyId - property ID
     */
    unmatch: async (tenantId, propertyId) => {
        LoadingManager.show('swipe-unmatch');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/swipe/match?tenantId=${tenantId}&propertyId=${propertyId}`, {
                method: 'DELETE',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('swipe-unmatch');
        }
    }
};

// ========================================
// Location API
// ========================================

const LocationAPI = {
    getAll: async () => {
        LoadingManager.show('location-list');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/locations`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('location-list');
        }
    },

    getLocations: async () => {
        LoadingManager.show('location-list');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/locations`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('location-list');
        }
    },

    searchLocations: async (query) => {
        LoadingManager.show('location-search');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/locations/search?q=${query}`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('location-search');
        }
    },

    setPreferredLocations: async (locations) => {
        LoadingManager.show('location-set');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/locations/preferred`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify({ locations })
            });
            return response.json();
        } finally {
            LoadingManager.hide('location-set');
        }
    }
};

// ========================================
// User Settings API
// ========================================

const UserSettingsAPI = {
    getProfile: async () => {
        LoadingManager.show('settings-profile');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/profile`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('settings-profile');
        }
    },

    updateProfile: async (profileData) => {
        LoadingManager.show('settings-profile-update');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/profile`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(profileData)
            });
            return response.json();
        } finally {
            LoadingManager.hide('settings-profile-update');
        }
    },

    // Tenant profile
    getTenantProfile: async () => {
        LoadingManager.show('tenant-profile');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/tenant-profile`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('tenant-profile');
        }
    },

    updateTenantProfile: async (profileData) => {
        LoadingManager.show('tenant-profile-update');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/tenant-profile`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(profileData)
            });
            return response.json();
        } finally {
            LoadingManager.hide('tenant-profile-update');
        }
    },

    // Landlord profile
    getLandlordProfile: async () => {
        LoadingManager.show('landlord-profile');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/landlord-profile`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('landlord-profile');
        }
    },

    updateLandlordProfile: async (profileData) => {
        LoadingManager.show('landlord-profile-update');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/landlord-profile`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(profileData)
            });
            return response.json();
        } finally {
            LoadingManager.hide('landlord-profile-update');
        }
    },

    // Landlord preferences
    getPreferences: async () => {
        LoadingManager.show('preferences-get');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/preferences`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('preferences-get');
        }
    },

    updatePreferences: async (preferences) => {
        LoadingManager.show('preferences-update');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/preferences`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(preferences)
            });
            return response.json();
        } finally {
            LoadingManager.hide('preferences-update');
        }
    },

    // Social profiles
    getSocialProfiles: async () => {
        LoadingManager.show('social-profiles');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/social-profiles`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('social-profiles');
        }
    },

    linkSocialProfile: async (platform, profileUrl) => {
        LoadingManager.show('social-link');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/social-profiles`, {
                method: 'POST',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify({ platform, profileUrl })
            });
            return response.json();
        } finally {
            LoadingManager.hide('social-link');
        }
    },

    unlinkSocialProfile: async (platform) => {
        LoadingManager.show('social-unlink');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/social-profiles/${platform}`, {
                method: 'DELETE',
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('social-unlink');
        }
    },

    // WhatsApp preferences
    getWhatsAppPreferences: async () => {
        LoadingManager.show('whatsapp-get');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/whatsapp`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('whatsapp-get');
        }
    },

    updateWhatsAppPreferences: async (preferences) => {
        LoadingManager.show('whatsapp-update');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/settings/whatsapp`, {
                method: 'PUT',
                headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
                body: JSON.stringify(preferences)
            });
            return response.json();
        } finally {
            LoadingManager.hide('whatsapp-update');
        }
    }
};

// ========================================
// Property Alert API
// ========================================

const PropertyAlertAPI = {
    getAll: async () => {
        LoadingManager.show('property-alerts-list');
        try {
            const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts`, {
                headers: getAuthHeaders()
            });
            return response.json();
        } finally {
            LoadingManager.hide('property-alerts-list');
        }
    },

    getUnreadCount: async () => {
        const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts/unread/count`, {
            headers: getAuthHeaders()
        });
        return response.json();
    },

    getUnread: async () => {
        const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts/unread`, {
            headers: getAuthHeaders()
        });
        return response.json();
    },

    markAsRead: async (alertId) => {
        const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts/${alertId}/read`, {
            method: 'PUT',
            headers: getAuthHeaders()
        });
        return response.json();
    },

    markAllAsRead: async () => {
        const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts/read-all`, {
            method: 'PUT',
            headers: getAuthHeaders()
        });
        return response.json();
    },

    getProperty: async (alertId) => {
        const response = await OfflineManager.fetch(`${API_BASE_URL}/property-alerts/${alertId}/property`, {
            headers: getAuthHeaders()
        });
        return response.json();
    }
};

// ========================================
// Helper Functions
// ========================================

function getAuthHeaders() {
    const token = localStorage.getItem('token');
    return token ? { 'Authorization': `Bearer ${token}` } : {};
}

function setAuthToken(token) {
    localStorage.setItem('token', token);
}

function removeAuthToken() {
    localStorage.removeItem('token');
}

function isLoggedIn() {
    return !!localStorage.getItem('token');
}

function getUserRole() {
    return localStorage.getItem('userRole');
}

function getCurrentUserId() {
    return localStorage.getItem('userId');
}

function getApiData(payload, fallback = null) {
    if (payload && Object.prototype.hasOwnProperty.call(payload, 'data')) {
        return payload.data;
    }
    return payload ?? fallback;
}

// ========================================
// UI Utilities
// ========================================

const UI = {
    showLoading: (elementId, message = 'Loading...') => {
        const element = document.getElementById(elementId);
        if (element) {
            element.innerHTML = `<div class="loading"><div class="loading-spinner"></div><p>${message}</p></div>`;
            element.classList.add('loading-active');
        }
    },

    hideLoading: (elementId) => {
        const element = document.getElementById(elementId);
        if (element) {
            const loading = element.querySelector('.loading');
            if (loading) loading.remove();
            element.classList.remove('loading-active');
        }
    },

    showError: (message, elementId = null) => {
        if (elementId) {
            const element = document.getElementById(elementId);
            if (element) {
                element.innerHTML = `<div class="error-message">${message}</div>`;
                return;
            }
        }
        // Default: show as toast notification
        UI.showToast(message, 'error');
    },

    showSuccess: (message) => {
        UI.showToast(message, 'success');
    },

    showToast: (message, type = 'info') => {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `
            <span class="toast-icon">${type === 'success' ? '\u2713' : type === 'error' ? '\u2717' : '\u2139'}</span>
            <span class="toast-message">${message}</span>
        `;
        document.body.appendChild(toast);

        // Trigger animation
        setTimeout(() => toast.classList.add('show'), 10);

        // Remove after delay
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    },

    navigate: (url) => {
        window.location.href = url;
    },

    // Modal
    showModal: (modalId) => {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.add('active');
            document.body.classList.add('modal-open');
        }
    },

    hideModal: (modalId) => {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.remove('active');
            document.body.classList.remove('modal-open');
        }
    },

    // Skeleton loader helper
    showSkeleton: (elementId, lines = 3) => {
        const element = document.getElementById(elementId);
        if (element) {
            let skeletonHtml = '<div class="skeleton-loader">';
            for (let i = 0; i < lines; i++) {
                skeletonHtml += '<div class="skeleton-line"></div>';
            }
            skeletonHtml += '</div>';
            element.innerHTML = skeletonHtml;
        }
    },

    // Format utilities
    formatPrice: (price) => {
        return new Intl.NumberFormat('en-NG', {
            style: 'currency',
            currency: 'NGN',
            minimumFractionDigits: 0,
            maximumFractionDigits: 0
        }).format(price);
    },

    formatDate: (dateString) => {
        return new Date(dateString).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    },

    formatRelativeTime: (dateString) => {
        const date = new Date(dateString);
        const now = new Date();
        const diff = now - date;

        const minutes = Math.floor(diff / 60000);
        const hours = Math.floor(diff / 3600000);
        const days = Math.floor(diff / 86400000);

        if (minutes < 1) return 'Just now';
        if (minutes < 60) return `${minutes}m ago`;
        if (hours < 24) return `${hours}h ago`;
        if (days < 7) return `${days}d ago`;
        return UI.formatDate(dateString);
    },

    // Avatar initials
    getInitials: (name) => {
        if (!name) return '?';
        const parts = name.split(' ');
        if (parts.length >= 2) {
            return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
        }
        return name.substring(0, 2).toUpperCase();
    }
};

// ========================================
// Tenant Property Alert Center
// ========================================

const PropertyAlertCenter = {
    initialized: false,
    alerts: [],
    unreadCount: 0,
    pollHandle: null,

    init: async () => {
        if (PropertyAlertCenter.initialized || !PropertyAlertCenter.shouldInit()) {
            return;
        }

        PropertyAlertCenter.initialized = true;
        PropertyAlertCenter.injectStyles();
        PropertyAlertCenter.injectMarkup();
        PropertyAlertCenter.attachEvents();
        await PropertyAlertCenter.loadAlerts();
        PropertyAlertCenter.startPolling();
    },

    shouldInit: () => {
        const role = getUserRole();
        return role === 'TENANT' || role === 'USER';
    },

    injectStyles: () => {
        if (document.getElementById('alert-center-styles')) return;
        const style = document.createElement('style');
        style.id = 'alert-center-styles';
        style.textContent = `
            .alert-center-toggle {
                position: fixed;
                bottom: 20px;
                right: 20px;
                z-index: 9999;
                width: 56px;
                height: 56px;
                border-radius: 50%;
                background: var(--indigo, #6366f1);
                color: white;
                border: none;
                font-size: 24px;
                cursor: pointer;
                box-shadow: 0 4px 15px rgba(99, 102, 241, 0.4);
                transition: transform 0.2s, box-shadow 0.2s;
            }
            .alert-center-toggle:hover {
                transform: scale(1.1);
                box-shadow: 0 6px 20px rgba(99, 102, 241, 0.6);
            }
            .alert-center-toggle .badge {
                position: absolute;
                top: -5px;
                right: -5px;
                background: #ef4444;
                color: white;
                border-radius: 50%;
                padding: 2px 6px;
                font-size: 11px;
                min-width: 18px;
                text-align: center;
            }
            .alert-center-panel {
                position: fixed;
                top: 0;
                right: -400px;
                width: 380px;
                max-width: 100vw;
                height: 100vh;
                background: white;
                box-shadow: -4px 0 20px rgba(0,0,0,0.15);
                z-index: 10000;
                transition: right 0.3s ease;
                display: flex;
                flex-direction: column;
            }
            .alert-center-panel.open {
                right: 0;
            }
        `;
        document.head.appendChild(style);
    },

    injectMarkup: () => {
        if (document.getElementById('alert-center-toggle')) return;

        const toggle = document.createElement('button');
        toggle.id = 'alert-center-toggle';
        toggle.className = 'alert-center-toggle';
        toggle.innerHTML = '<span class="badge" id="alert-center-badge">0</span><i class="fas fa-bell"></i>';
        document.body.appendChild(toggle);

        const panel = document.createElement('div');
        panel.id = 'alert-center-panel';
        panel.className = 'alert-center-panel';
        panel.innerHTML = `
            <div class="alert-center-header">
                <h3>Property Alerts</h3>
                <button onclick="PropertyAlertCenter.toggle()">&times;</button>
            </div>
            <div class="alert-center-body" id="alert-center-body">
                <div class="loading-spinner"></div>
            </div>
        `;
        document.body.appendChild(panel);

        const overlay = document.createElement('div');
        overlay.id = 'alert-center-overlay';
        overlay.style.cssText = 'position:fixed;top:0;left:0;width:100%;height:100%;background:rgba(0,0,0,0.5);z-index:9999;display:none;';
        document.body.appendChild(overlay);
    },

    attachEvents: () => {
        document.getElementById('alert-center-toggle').onclick = () => PropertyAlertCenter.toggle();
    },

    toggle: () => {
        const panel = document.getElementById('alert-center-panel');
        const overlay = document.getElementById('alert-center-overlay');
        const isOpen = panel.classList.toggle('open');
        overlay.style.display = isOpen ? 'block' : 'none';
    },

    loadAlerts: async () => {
        try {
            const response = await fetch(`${API_BASE_URL}/property-alerts/unread`, {
                headers: getAuthHeaders()
            });
            if (response.ok) {
                PropertyAlertCenter.alerts = await response.json();
                PropertyAlertCenter.renderAlerts();
                PropertyAlertCenter.updateBadge();
            }
        } catch (e) {
            console.warn('Failed to load alerts:', e);
        }
    },

    renderAlerts: () => {
        const body = document.getElementById('alert-center-body');
        if (!body) return;

        if (PropertyAlertCenter.alerts.length === 0) {
            body.innerHTML = '<div class="alert-center-empty"><i class="fas fa-check-circle"></i><p>No new property alerts</p></div>';
            return;
        }

        body.innerHTML = PropertyAlertCenter.alerts.map(alert => `
            <div class="alert-item" data-id="${alert.id}">
                <div class="alert-item-icon">
                    <i class="fas fa-home"></i>
                </div>
                <div class="alert-item-content">
                    <p class="alert-item-title">New property match</p>
                    <p class="alert-item-description">${alert.message || 'A new property matches your preferences'}</p>
                    <span class="alert-item-time">${UI.formatRelativeTime(alert.createdAt)}</span>
                </div>
                <button class="alert-item-dismiss" onclick="PropertyAlertCenter.dismiss(${alert.id})">&times;</button>
            </div>
        `).join('');
    },

    updateBadge: () => {
        const badge = document.getElementById('alert-center-badge');
        if (badge) {
            badge.textContent = PropertyAlertCenter.alerts.length;
            badge.style.display = PropertyAlertCenter.alerts.length > 0 ? 'block' : 'none';
        }
    },

    dismiss: async (alertId) => {
        try {
            await fetch(`${API_BASE_URL}/property-alerts/${alertId}/read`, {
                method: 'PUT',
                headers: getAuthHeaders()
            });
            PropertyAlertCenter.alerts = PropertyAlertCenter.alerts.filter(a => a.id !== alertId);
            PropertyAlertCenter.renderAlerts();
            PropertyAlertCenter.updateBadge();
        } catch (e) {
            console.warn('Failed to dismiss alert:', e);
        }
    },

    startPolling: () => {
        PropertyAlertCenter.pollHandle = setInterval(() => {
            PropertyAlertCenter.loadAlerts();
        }, 60000); // Poll every minute
    },

    stopPolling: () => {
        if (PropertyAlertCenter.pollHandle) {
            clearInterval(PropertyAlertCenter.pollHandle);
            PropertyAlertCenter.pollHandle = null;
        }
    }
};

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    PropertyAlertCenter.init();
});

// ========================================
// WebSocket Notification Handler
// ========================================

const WebSocketNotifications = {
    socket: null,
    reconnectAttempts: 0,
    maxReconnectAttempts: 5,
    reconnectDelay: 3000,

    connect: () => {
        if (WebSocketNotifications.socket && WebSocketNotifications.socket.readyState === WebSocket.OPEN) {
            return;
        }

        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const hostname = window.location.hostname;
        // In production (househunta.com.ng), WebSocket is proxied via cPanel
        // We use the same host with /ws path through the reverse proxy
        // In development, connect directly to port 8080
        let wsUrl;
        if (hostname === 'househunta.com.ng' || hostname === 'www.househunta.com.ng') {
            wsUrl = `${protocol}//${hostname}/ws/notifications`;
        } else {
            wsUrl = `${protocol}//${hostname}:8080/ws/notifications`;
        }

        try {
            WebSocketNotifications.socket = new WebSocket(wsUrl);

            WebSocketNotifications.socket.onopen = () => {
                console.log('WebSocket connected');
                WebSocketNotifications.reconnectAttempts = 0;
            };

            WebSocketNotifications.socket.onmessage = (event) => {
                try {
                    const data = JSON.parse(event.data);
                    WebSocketNotifications.handleMessage(data);
                } catch (e) {
                    console.warn('Failed to parse WebSocket message:', e);
                }
            };

            WebSocketNotifications.socket.onclose = () => {
                console.log('WebSocket disconnected');
                WebSocketNotifications.tryReconnect();
            };

            WebSocketNotifications.socket.onerror = (error) => {
                console.error('WebSocket error:', error);
            };
        } catch (e) {
            console.warn('Failed to create WebSocket:', e);
            WebSocketNotifications.tryReconnect();
        }
    },

    handleMessage: (data) => {
        switch (data.type) {
            case 'NEW_MATCH':
                UI.showToast('New match found! Check your matches.', 'success');
                PropertyAlertCenter.loadAlerts();
                break;
            case 'NEW_MESSAGE':
                UI.showToast('New message received', 'info');
                break;
            case 'MATCH_EXPIRED':
                UI.showToast('A match has expired', 'warning');
                break;
            case 'APPLICATION_UPDATE':
                UI.showToast('Your application status has been updated', 'info');
                break;
            default:
                console.log('Unknown notification type:', data.type);
        }
    },

    tryReconnect: () => {
        if (WebSocketNotifications.reconnectAttempts >= WebSocketNotifications.maxReconnectAttempts) {
            console.log('Max reconnect attempts reached');
            return;
        }

        WebSocketNotifications.reconnectAttempts++;
        console.log(`Reconnecting in ${WebSocketNotifications.reconnectDelay}ms (attempt ${WebSocketNotifications.reconnectAttempts})`);

        setTimeout(() => {
            WebSocketNotifications.connect();
        }, WebSocketNotifications.reconnectDelay);
    },

    disconnect: () => {
        if (WebSocketNotifications.socket) {
            WebSocketNotifications.socket.close();
            WebSocketNotifications.socket = null;
        }
    }
};

// Initialize WebSocket on page load if logged in
document.addEventListener('DOMContentLoaded', () => {
    if (isLoggedIn()) {
        setTimeout(() => WebSocketNotifications.connect(), 2000);
    }
});
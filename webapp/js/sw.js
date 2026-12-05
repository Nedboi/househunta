// HouseHunta Service Worker
// Provides offline support through caching

const CACHE_NAME = 'househunt-v2';
const STATIC_ASSETS = [
    '/',
    '/index.html',
    '/css/styles.css',
    '/js/api.js',
    // Tenant pages
    '/tenant/index.html',
    '/tenant/swipe.html',
    '/tenant/matches.html',
    '/tenant/chat.html',
    // Landlord pages
    '/landlord/index.html',
    '/landlord/dashboard.html',
    '/landlord/swipe.html',
    '/landlord/matches.html',
    '/landlord/chat.html',
    '/landlord/properties.html',
    '/landlord/preferences.html'
];

const OFFLINE_PAGES = {
    '/tenant/swipe.html': '/tenant/index.html',
    '/landlord/swipe.html': '/landlord/index.html'
};

// Install event - cache static assets
self.addEventListener('install', (event) => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => {
                console.log('Caching static assets');
                return cache.addAll(STATIC_ASSETS);
            })
            .then(() => self.skipWaiting())
    );
});

// Activate event - clean up old caches
self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys().then((cacheNames) => {
            return Promise.all(
                cacheNames
                    .filter((name) => name !== CACHE_NAME)
                    .map((name) => caches.delete(name))
            );
        }).then(() => self.clients.claim())
    );
});

// Fetch event - serve from cache, fallback to network
self.addEventListener('fetch', (event) => {
    const { request } = event;
    const url = new URL(request.url);

    // Skip non-GET requests
    if (request.method !== 'GET') {
        return;
    }

    // Handle API calls with offline support
    if (url.pathname.startsWith('/api/')) {
        event.respondWith(
            fetch(request)
                .then((response) => {
                    // Clone and cache successful API responses
                    if (response.ok) {
                        const responseClone = response.clone();
                        caches.open(CACHE_NAME).then((cache) => {
                            // Cache API responses with a shorter TTL
                            cache.put(request, responseClone);
                        });
                    }
                    return response;
                })
                .catch(() => {
                    // Try to return cached API response
                    return caches.match(request)
                        .then((cachedResponse) => {
                            if (cachedResponse) {
                                return cachedResponse;
                            }
                            // Return offline error for API calls
                            return new Response(
                                JSON.stringify({ error: 'OFFLINE', message: 'You are offline. Using cached data.' }),
                                {
                                    status: 503,
                                    headers: { 'Content-Type': 'application/json' }
                                }
                            );
                        });
                })
        );
        return;
    }

    // For static assets, try cache first, then network
    event.respondWith(
        caches.match(request)
            .then((cachedResponse) => {
                if (cachedResponse) {
                    // Return cached version, but update cache in background
                    fetch(request).then((response) => {
                        if (response.ok) {
                            caches.open(CACHE_NAME).then((cache) => {
                                cache.put(request, response);
                            });
                        }
                    });
                    return cachedResponse;
                }

                // Not in cache, fetch from network
                return fetch(request).then((response) => {
                    // Cache successful responses
                    if (response.ok) {
                        const responseClone = response.clone();
                        caches.open(CACHE_NAME).then((cache) => {
                            cache.put(request, responseClone);
                        });
                    }
                    return response;
                }).catch(() => {
                    // For HTML pages, try to show offline page
                    if (request.headers.get('accept')?.includes('text/html')) {
                        const offlinePage = OFFLINE_PAGES[url.pathname];
                        if (offlinePage) {
                            return caches.match(offlinePage);
                        }
                        // Fallback to index
                        return caches.match('/index.html');
                    }
                    // For other assets, return error
                    return new Response('Offline', { status: 503 });
                });
            })
    );
});

// Handle messages from the main app
self.addEventListener('message', (event) => {
    if (event.data.type === 'SKIP_WAITING') {
        self.skipWaiting();
    }
    if (event.data.type === 'CACHE_URLS') {
        // Dynamic caching - cache additional URLs
        const urls = event.data.urls || [];
        caches.open(CACHE_NAME).then((cache) => {
            cache.addAll(urls).then(() => {
                console.log('Additional URLs cached');
            });
        });
    }
});

// Background sync for offline actions
self.addEventListener('sync', (event) => {
    if (event.tag === 'sync-swipes') {
        event.waitUntil(
            // This would sync any queued swipe actions when back online
            console.log('Background sync triggered')
        );
    }
});

const CACHE_NAME = 'househunta-pwa-v1';
const ASSETS_CACHE = 'househunta-assets-v1';
const API_CACHE = 'househunta-api-v1';
const STATIC_ASSETS = [
    '/pwa/',
    '/pwa/index.html',
    '/pwa/manifest.json',
    '/pwa/css/app.css',
    '/pwa/js/app.js',
    '/pwa/icons/icon-192.png',
    '/pwa/icons/icon-512.png'
];

const OFFLINE_FALLBACK = '/pwa/index.html';

self.addEventListener('install', (event) => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => cache.addAll(STATIC_ASSETS))
            .then(() => self.skipWaiting())
    );
});

self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys().then((cacheNames) => {
            return Promise.all(
                cacheNames
                    .filter((name) => name !== CACHE_NAME && name !== ASSETS_CACHE && name !== API_CACHE)
                    .map((name) => caches.delete(name))
            );
        }).then(() => self.clients.claim())
    );
});

self.addEventListener('fetch', (event) => {
    const { request } = event;
    const url = new URL(request.url);

    if (request.method !== 'GET') return;

    // API calls - stale-while-revalidate
    if (url.pathname.startsWith('/api/v1/')) {
        event.respondWith(
            caches.open(API_CACHE).then((cache) => {
                return fetch(request)
                    .then((response) => {
                        cache.put(request, response.clone());
                        return response;
                    })
                    .catch(() => {
                        return cache.match(request).then((cached) => {
                            if (cached) return cached;
                            return new Response(
                                JSON.stringify({ error: 'OFFLINE', message: 'You are offline. Using cached data.' }),
                                { status: 503, headers: { 'Content-Type': 'application/json' } }
                            );
                        });
                    });
            })
        );
        return;
    }

    // Static assets - cache first, network fallback
    event.respondWith(
        caches.match(request).then((cached) => {
            if (cached) {
                fetch(request).then((response) => {
                    if (response.ok) {
                        caches.open(CACHE_NAME).then((cache) => cache.put(request, response));
                    }
                });
                return cached;
            }
            return fetch(request).catch(() => {
                if (request.headers.get('accept')?.includes('text/html')) {
                    return caches.match(OFFLINE_FALLBACK);
                }
                return new Response('Offline', { status: 503 });
            });
        })
    );
});

self.addEventListener('message', (event) => {
    if (event.data?.type === 'SKIP_WAITING') {
        self.skipWaiting();
    }
    if (event.data?.type === 'CACHE_URLS') {
        caches.open(CACHE_NAME).then((cache) => cache.addAll(event.data.urls || []));
    }
});

self.addEventListener('sync', (event) => {
    if (event.tag === 'sync-swipes') {
        event.waitUntil(console.log('Background sync: swipes'));
    }
});

self.addEventListener('push', (event) => {
    const data = event.data?.json() || {};
    const options = {
        body: data.body || 'You have a new notification',
        icon: '/pwa/icons/icon-192.png',
        badge: '/pwa/icons/icon-192.png',
        data: { url: data.url || '/' },
        tag: data.tag || 'househunta-notification',
        renotify: true
    };
    event.waitUntil(self.registration.showNotification(data.title || 'HouseHunta', options));
});

self.addEventListener('notificationclick', (event) => {
    event.notification.close();
    const url = event.notification.data?.url || '/';
    event.waitUntil(clients.openWindow(url));
});

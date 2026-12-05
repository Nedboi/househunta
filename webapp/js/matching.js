// HouseHunta - Swipe-to-Match API client + UI helpers
// Self-contained: reuses API_BASE_URL / getAuthHeaders from api.js when present.
(function () {
    'use strict';

    var BASE = (typeof API_BASE_URL !== 'undefined')
        ? API_BASE_URL
        : (location.hostname.indexOf('househunta') !== -1
            ? '/api/v1'
            : location.protocol + '//' + location.hostname + ':8080/api/v1');

    function token() {
        return localStorage.getItem('token') || sessionStorage.getItem('token');
    }

    function authHeaders(json) {
        var h = {};
        var t = token();
        if (t) h['Authorization'] = 'Bearer ' + t;
        if (json) h['Content-Type'] = 'application/json';
        return h;
    }

    function qs(params) {
        if (!params) return '';
        var parts = [];
        Object.keys(params).forEach(function (k) {
            var v = params[k];
            if (v !== undefined && v !== null && v !== '') {
                parts.push(encodeURIComponent(k) + '=' + encodeURIComponent(v));
            }
        });
        return parts.length ? '?' + parts.join('&') : '';
    }

    async function req(method, path, body) {
        var opts = { method: method, headers: authHeaders(!!body) };
        if (body) opts.body = JSON.stringify(body);
        var res = await fetch(BASE + path, opts);
        var data = await res.json().catch(function () { return {}; });
        if (!res.ok) {
            var msg = data && data.message ? data.message : ('Request failed (' + res.status + ')');
            var err = new Error(msg);
            err.status = res.status;
            throw err;
        }
        return data; // ApiResponse envelope
    }

    window.MatchingAPI = {
        discover: function (filters) { return req('GET', '/properties/discover' + qs(filters)); },
        filterOptions: function () { return req('GET', '/properties/discover/filters'); },
        like: function (id) { return req('POST', '/properties/' + id + '/like'); },
        skip: function (id) { return req('POST', '/properties/' + id + '/skip'); },
        undo: function (id) { return req('POST', '/properties/' + id + '/undo'); },
        swipe: function (id, direction) { return req('POST', '/properties/' + id + '/swipe' + qs({ direction: direction })); },

        criteria: function (id) { return req('GET', '/owner/properties/' + id + '/matching-criteria'); },
        saveCriteria: function (id, dto) { return req('PUT', '/owner/properties/' + id + '/matching-criteria', dto); },
        myProperties: function () { return req('GET', '/properties/landlord' + qs({ page: 0, size: 100 })); },

        matches: function () { return req('GET', '/renter/matches'); },
        likes: function () { return req('GET', '/renter/likes'); },
        notifications: function () { return req('GET', '/renter/notifications'); },
        markRead: function () { return req('POST', '/renter/notifications/read'); },

        matchedTenants: function () { return req('GET', '/owner/matched-tenants'); },
        accept: function (id) { return req('POST', '/matches/' + id + '/accept'); },
        decline: function (id) { return req('POST', '/matches/' + id + '/decline'); },

        profile: function () { return req('GET', '/renter/profile'); },
        updateProfile: function (dto) { return req('PUT', '/renter/profile', dto); }
    };

    window.MatchingUI = {
        money: function (n) {
            if (n === null || n === undefined) return '';
            return '₦' + Number(n).toLocaleString('en-NG');
        },
        date: function (s) {
            if (!s) return '';
            try { return new Date(s).toLocaleDateString('en-NG', { day: 'numeric', month: 'short', year: 'numeric' }); }
            catch (e) { return s; }
        },
        toast: function (msg, type) {
            var c = document.getElementById('toast-container');
            if (!c) { c = document.createElement('div'); c.id = 'toast-container'; document.body.appendChild(c); }
            var el = document.createElement('div');
            el.className = 'toast ' + (type || 'info');
            el.textContent = msg;
            c.appendChild(el);
            setTimeout(function () { el.classList.add('show'); }, 10);
            setTimeout(function () { el.classList.remove('show'); setTimeout(function () { el.remove(); }, 300); }, 3200);
        },
        firstImage: function (p) {
            if (p.images && p.images.length) return p.images[0];
            return p.primaryImageUrl || '';
        },
        requireAuth: function () {
            if (!token()) { location.href = '../index.html'; return false; }
            return true;
        }
    };
})();
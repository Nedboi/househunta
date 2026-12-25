// Group viewing / pool viewing frontend logic.
// Expects globals from api.js: API_BASE_URL, getAuthHeaders, isLoggedIn.

(function () {
    'use strict';

    function getApiBase() {
        return (typeof API_BASE_URL !== 'undefined') ? API_BASE_URL : '/api/v1';
    }

    function authHeaders() {
        if (typeof getAuthHeaders === 'function') {
            return getAuthHeaders();
        }
        const token = localStorage.getItem('token') || sessionStorage.getItem('token');
        return token ? { 'Authorization': 'Bearer ' + token } : {};
    }

    function unwrap(payload) {
        if (payload && Object.prototype.hasOwnProperty.call(payload, 'data')) {
            return payload.data;
        }
        return payload;
    }

    function formatViewDate(dateStr) {
        if (!dateStr) return '';
        const date = new Date(dateStr.length === 10 ? dateStr + 'T00:00:00' : dateStr);
        if (isNaN(date.getTime())) return dateStr;
        return date.toLocaleDateString('en-US', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
    }

    function formatViewTime(timeStr) {
        if (!timeStr) return '';
        const parts = timeStr.split(':');
        const h = parseInt(parts[0], 10) || 0;
        const m = (parts[1] || '0').slice(0, 2);
        const ampm = h >= 12 ? 'PM' : 'AM';
        const h12 = h % 12 === 0 ? 12 : h % 12;
        return h12 + ':' + m + ' ' + ampm;
    }

    function sessionStatusLabel(status) {
        switch (status) {
            case 'OPEN': return 'Open';
            case 'FULL': return 'Full';
            case 'IN_PROGRESS': return 'In progress';
            case 'COMPLETED': return 'Completed';
            case 'CANCELLED': return 'Cancelled';
            default: return status || '';
        }
    }

    function sessionIsJoinable(s) {
        if (!s) return false;
        if (s.status === 'CANCELLED') return false;
        if (s.status === 'FULL') return false;
        if (s.status === 'COMPLETED') return false;
        const end = s.endTime ? (s.scheduledDate ? s.scheduledDate + 'T' + s.endTime : null) : null;
        if (!end) return true;
        return new Date(end) > new Date();
    }

    async function apiFetch(path, options) {
        const res = await fetch(getApiBase() + path, options || {});
        if (!res.ok) {
            let message = 'Request failed (' + res.status + ')';
            try {
                const payload = await res.json();
                if (payload && payload.message) message = payload.message;
            } catch (e) { /* ignore */ }
            throw new Error(message);
        }
        return res.json();
    }

    async function fetchSubscriptionStatus() {
        const payload = await apiFetch('/subscription/status', { headers: authHeaders() });
        return unwrap(payload) || {};
    }

    async function ensureActiveSubscription() {
        // Payment gate: joining a viewing requires an active subscription.
        // If missing, run the Flutterwave payment flow first (initialize ->
        // verify -> subscribe with the tx ref).
        let status = await fetchSubscriptionStatus();
        if (status && status.hasSubscription) return status;

        const pkgsPayload = await apiFetch('/payment/packages', { headers: authHeaders() });
        const packages = unwrap(pkgsPayload) || [];
        if (!packages || packages.length === 0) {
            throw new Error('No subscription packages available');
        }
        const pkg = packages.find(function (p) { return p.isDefault; }) || packages[0];

        const initPayload = await apiFetch('/payment/initialize?packageId=' + encodeURIComponent(pkg.id), {
            method: 'POST',
            headers: authHeaders()
        });
        const initResult = unwrap(initPayload) || {};
        const txRef = initResult.txRef || initResult.paymentReference || null;
        if (!txRef) {
            throw new Error('Payment initialization failed: no transaction reference');
        }

        const verifyPayload = await apiFetch('/payment/verify?txRef=' + encodeURIComponent(txRef), {
            method: 'POST',
            headers: authHeaders()
        });
        unwrap(verifyPayload);

        const subPayload = await apiFetch('/subscription/subscribe?planType=' + encodeURIComponent(pkg.planType) + '&paymentReference=' + encodeURIComponent(txRef), {
            method: 'POST',
            headers: authHeaders()
        });
        const subResult = unwrap(subPayload) || {};
        if (!subResult || subResult.status !== 'ACTIVE') {
            throw new Error('Subscription activation failed');
        }
        return { hasSubscription: true };
    }

    async function loadPropertyUpcomingViewings(propertyId) {
        const container = document.getElementById('upcomingViewingsList');
        if (!container || !propertyId) return;
        try {
            const payload = await apiFetch('/viewing-sessions/property/' + propertyId, {
                headers: authHeaders()
            });
            const sessions = unwrap(payload) || [];
            renderViewingSessions(sessions, container);
        } catch (e) {
            console.log('Unable to load viewing sessions:', e);
        }
    }

    function renderViewingSessions(sessions, container) {
        if (!container) return;
        if (!sessions || sessions.length === 0) {
            container.innerHTML = '<div class="empty-state"><i class="fas fa-calendar-times"></i><h3>No upcoming viewings</h3><p>No scheduled viewing sessions are available for this property.</p></div>';
            return;
        }
        container.innerHTML = sessions.map((s, idx) => viewingSessionCard(s, idx + 1)).join('');
    }

    function viewingSessionCard(s, index) {
        const joinable = sessionIsJoinable(s);
        const joinButton = joinable
            ? `<button class="btn btn-primary" onclick="joinViewingSession(${s.id})"><i class="fas fa-users"></i> Join group viewing</button>`
            : `<button class="btn btn-secondary" disabled><i class="fas fa-lock"></i> ${s.status === 'FULL' ? 'Viewing fully booked' : (s.status === 'CANCELLED' ? 'Viewing session cancelled' : 'Not available')}</button>`;
        return `
            <div class="viewing-card">
                <div class="viewing-card-header">
                    <span class="viewing-card-title">${escapeHtml(s.propertyTitle || 'Property')}</span>
                    <span class="viewing-session-status ${escapeHtml(s.status || '')}">${sessionStatusLabel(s.status)}</span>
                </div>
                <div class="viewing-date">${escapeHtml(formatViewDate(s.scheduledDate))}</div>
                <div class="viewing-time">${escapeHtml(formatViewTime(s.startTime))} &ndash; ${escapeHtml(formatViewTime(s.endTime))}</div>
                <div class="viewing-meta">Agent: ${escapeHtml(s.agentName || 'Unknown agent')}</div>
                <div class="viewing-meta">${escapeHtml(s.propertyAddress || s.meetingLocation || '')}</div>
                <div class="viewing-meta">${escapeHtml((s.registeredCount || 0) + ' people attending')}</div>
                <div class="viewing-meta">${escapeHtml(((s.availableSpaces !== null && s.availableSpaces !== undefined && s.availableSpaces >= 0) ? s.availableSpaces + ' spaces remaining.' : 'No capacity limit.'))}</div>
                <div class="viewing-card-actions">${joinButton}</div>
            </div>
        `;
    }

    function escapeHtml(text) {
        if (text === null || text === undefined) return '';
        return String(text).replace(/[&<>"']/g, function (c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;' }[c];
        });
    }

    async function joinViewingSession(sessionId) {
        if (typeof isLoggedIn !== 'function' || !isLoggedIn()) {
            window.location.href = '../index.html';
            return;
        }
        try {
            await ensureActiveSubscription();
            const payload = await apiFetch('/viewing-sessions/' + sessionId + '/join', {
                method: 'POST',
                headers: authHeaders()
            });
            const registration = unwrap(payload);
            showBookingConfirmation(registration, sessionId);
            // reload the list so counters update
            const propertyId = registration && registration.propertyId ? registration.propertyId : null;
            if (propertyId) {
                loadPropertyUpcomingViewings(propertyId);
            }
        } catch (e) {
            alert(e.message || 'Failed to join the viewing session.');
        }
    }

    function showBookingConfirmation(registration, sessionId) {
        const modal = document.createElement('div');
        modal.className = 'modal-overlay active';
        modal.innerHTML = `
            <div class="modal" style="max-width: 500px;">
                <h2 style="font-size: 1.5rem; font-weight: 700; color: #1f2937; margin-bottom: 0.5rem;">Booking confirmed</h2>
                <p style="color: #4b5563;">You're booked! You've successfully joined the property viewing scheduled for ${escapeHtml(formatViewDate(registration.scheduledDate))} at ${escapeHtml(formatViewTime(registration.startTime))}.</p>
                <div class="viewing-card-actions">
                    <button class="btn btn-primary" onclick="viewBookingDetails(${registration.id})">View booking details</button>
                    <button class="btn btn-outline" onclick="cancelParticipation(${sessionId})">Cancel participation</button>
                    <button class="btn btn-secondary" onclick="hideBookingModal()">View other available sessions</button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
    }

    function hideBookingModal() {
        const modal = document.querySelector('.modal-overlay.active');
        if (modal) modal.remove();
    }

    function viewBookingDetails(bookingId) {
        hideBookingModal();
        window.location.href = 'appointments.html'; // My Viewings contains the booking details
    }

    async function cancelParticipation(sessionId) {
        if (!confirm('Are you sure you want to cancel your participation in this viewing session?')) {
            return;
        }
        try {
            await apiFetch('/viewing-sessions/' + sessionId + '/leave', {
                method: 'DELETE',
                headers: authHeaders()
            });
            alert('Your participation has been cancelled.');
            const propertyId = null;
            // reload the list
            const section = document.getElementById('upcomingViewingsList');
            if (section) {
                const urlParams = new URLSearchParams(window.location.search);
                if (urlParams.get('id')) {
                    loadPropertyUpcomingViewings(urlParams.get('id'));
                }
            }
        } catch (e) {
            alert(e.message || 'Failed to cancel participation.');
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        const urlParams = new URLSearchParams(window.location.search);
        const propertyId = urlParams.get('id');
        if (propertyId && document.getElementById('upcomingViewingsList')) {
            loadPropertyUpcomingViewings(propertyId);
        }
    });
})();

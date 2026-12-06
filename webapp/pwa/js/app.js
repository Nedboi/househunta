class HouseHuntaPWA {
    constructor() {
        this.apiBase = this.resolveApiBase();
        this.token = localStorage.getItem('token') || null;
        this.init();
    }

    resolveApiBase() {
        const hostname = window.location.hostname;
        if (hostname === 'househunta.com.ng' || hostname === 'www.househunta.com.ng') {
            return '/api/v1';
        }
        if (hostname === 'localhost' || hostname === '127.0.0.1') {
            return `${window.location.protocol}//${hostname}:8080/api/v1`;
        }
        return '/api/v1';
    }

    init() {
        this.hideLoading();
        this.setupAuth();
        this.setupInstallPrompt();
        this.bindEvents();
    }

    hideLoading() {
        const el = document.getElementById('loading-screen');
        if (el) el.style.display = 'none';
    }

    getAuthHeaders() {
        return this.token ? { 'Authorization': `Bearer ${this.token}` } : {};
    }

    setAuthToken(token, role = null, userId = null) {
        this.token = token;
        localStorage.setItem('token', token);
        if (role) localStorage.setItem('userRole', role);
        if (userId) localStorage.setItem('userId', userId);
    }

    removeAuthToken() {
        this.token = null;
        localStorage.removeItem('token');
        localStorage.removeItem('userRole');
        localStorage.removeItem('userId');
    }

    isLoggedIn() {
        return !!this.token;
    }

    async request(path, options = {}) {
        const url = `${this.apiBase}${path}`;
        const opts = {
            headers: {
                'Content-Type': 'application/json',
                ...this.getAuthHeaders(),
                ...options.headers
            },
            ...options
        };

        try {
            const response = await fetch(url, opts);
            const data = await response.json().catch(() => ({}));

            if (response.status === 401) {
                this.removeAuthToken();
                this.showToast('Session expired. Please log in again.', 'error');
                setTimeout(() => window.location.href = '/pwa/', 1500);
                return { error: true, message: 'Unauthorized' };
            }

            if (!response.ok) {
                throw new Error(data.message || `HTTP ${response.status}`);
            }

            return data;
        } catch (err) {
            if (!navigator.onLine) {
                this.showToast('You are offline. Some data may be cached.', 'info');
            }
            throw err;
        }
    }

    setupAuth() {
        const token = localStorage.getItem('token');
        if (token) this.token = token;
        this.renderAuthState();
    }

    renderAuthState() {
        const container = document.getElementById('app-navigation');
        if (!container) return;

        const isAuth = this.isLoggedIn();
        const role = localStorage.getItem('userRole');

        container.innerHTML = `
            <nav class="navbar">
                <a href="/pwa/" class="nav-logo">
                    <div class="nav-logo-icon"><i class="fas fa-home"></i></div>
                    <span>House<em>Hunt</em></span>
                </a>
                <div class="nav-actions">
                    ${isAuth
                        ? `<button class="btn btn-ghost btn-sm" onclick="HouseHunta.logout()">
                             <i class="fas fa-sign-out-alt"></i> Logout
                           </button>`
                        : `<button class="btn btn-ghost btn-sm" onclick="HouseHunta.openAuth('login')">
                             <i class="fas fa-sign-in-alt"></i> Login
                           </button>`
                    }
                </div>
            </nav>
        `;

        const footer = document.getElementById('app-footer-nav');
        if (!footer) return;

        footer.innerHTML = this.renderFooterNav(role);
    }

    renderFooterNav(role) {
        const path = window.location.pathname;
        const isTenant = role === 'TENANT';
        const isLandlord = role === 'LANDLORD';
        const items = isTenant
            ? [{icon:'fa-compass', label:'Discover', href:'/pwa/pages/discover.html'},
               {icon:'fa-heart', label:'Matches', href:'/pwa/pages/my-matches.html'},
               {icon:'fa-comments', label:'Chats', href:'/pwa/pages/chat.html'},
               {icon:'fa-user', label:'Profile', href:'/pwa/pages/profile.html'}]
            : isLandlord
                ? [{icon:'fa-tachometer', label:'Dashboard', href:'/pwa/pages/dashboard.html'},
                   {icon:'fa-building', label:'Properties', href:'/pwa/pages/properties.html'},
                   {icon:'fa-sliders-h', label:'Preferences', href:'/pwa/pages/matching-preferences.html'},
                   {icon:'fa-user-check', label:'Tenants', href:'/pwa/pages/matched-tenants.html'}]
                : [{icon:'fa-home', label:'Home', href:'/pwa/'},
                   {icon:'fa-compass', label:'Browse', href:'/pwa/pages/browse.html'},
                   {icon:'fa-sign-in-alt', label:'Login', action:'login'}];
        return `<nav class="footer-nav" aria-label="Primary">${items.map(i => {
            const active = i.href && (path === i.href || (i.href !== '/pwa/' && path.endsWith(i.href.replace('/pwa', ''))));
            const cls = 'nav-item' + (active ? ' active' : '');
            const inner = `<i class="fas fa-${i.icon}"></i><span>${i.label}</span>`;
            if (i.action === 'login') {
                return `<button type="button" class="${cls}" onclick="HouseHunta.openAuth('login')">${inner}</button>`;
            }
            return `<a href="${i.href}" class="${cls}"${active ? ' aria-current="page"' : ''}>${inner}</a>`;
        }).join('')}</nav>`;
    }

    openAuth(tab = 'login') {
        const modal = document.createElement('div');
        modal.className = 'auth-modal-overlay';
        modal.innerHTML = this.renderAuthModal(tab);
        document.body.appendChild(modal);
        document.body.style.overflow = 'hidden';
    }

    closeAuth(modal) {
        modal.remove();
        document.body.style.overflow = '';
    }

    renderAuthModal(tab) {
        return `
            <div class="modal-backdrop" onclick="HouseHunta.closeAuth(event.target)">
                <div class="auth-modal" onclick="event.stopPropagation()">
                    <button class="modal-close" onclick="HouseHunta.closeAuth(this.closest('.auth-modal'))">
                        <i class="fas fa-times"></i>
                    </button>
                    <div class="auth-header">
                        <div class="auth-logo"><i class="fas fa-home"></i></div>
                        <h2 id="auth-title">${tab === 'login' ? 'Welcome Back' : 'Join HouseHunta'}</h2>
                        <p id="auth-subtitle">${tab === 'login' ? 'Login to continue' : 'Create your account'}</p>
                    </div>
                    <div class="auth-tabs">
                        <button class="auth-tab ${tab === 'login' ? 'active' : ''}" onclick="HouseHunta.switchAuthTab('login')">Login</button>
                        <button class="auth-tab ${tab === 'register' ? 'active' : ''}" onclick="HouseHunta.switchAuthTab('register')">Register</button>
                    </div>
                    <div class="auth-body">
                        ${tab === 'login' ? this.renderLoginForm() : this.renderRegisterForm()}
                    </div>
                </div>
            </div>
        `;
    }

    switchAuthTab(tab) {
        const modal = document.querySelector('.auth-modal');
        if (!modal) return;
        modal.innerHTML = this.renderAuthModal(tab);
    }

    renderLoginForm() {
        return `
            <button class="btn btn-google btn-full" onclick="HouseHunta.handleGoogleAuth()">
                <i class="fab fa-google" style="color:#4285f4"></i> Continue with Google
            </button>
            <div class="auth-divider">or login with email</div>
            <form id="loginForm" onsubmit="HouseHunta.handleLogin(event)">
                <input type="email" name="email" placeholder="Email" required class="auth-input">
                <input type="password" name="password" placeholder="Password" required class="auth-input">
                <button type="submit" class="btn btn-primary btn-full">Login</button>
            </form>
        `;
    }

    renderRegisterForm() {
        return `
            <button class="btn btn-google btn-full" onclick="HouseHunta.handleGoogleAuth()">
                <i class="fab fa-google" style="color:#4285f4"></i> Sign up with Google
            </button>
            <div class="auth-divider">or register with email</div>
            <form id="registerForm" onsubmit="HouseHunta.handleRegister(event)">
                <input type="text" name="name" placeholder="Full Name" required class="auth-input">
                <input type="email" name="email" placeholder="Email" required class="auth-input">
                <input type="password" name="password" placeholder="Password" required class="auth-input">
                <select name="role" class="auth-input" required>
                    <option value="">Select your role</option>
                    <option value="TENANT">Tenant - I'm looking for a property</option>
                    <option value="LANDLORD">Landlord - I have properties to list</option>
                </select>
                <button type="submit" class="btn btn-primary btn-full">Create Account</button>
            </form>
        `;
    }

    handleGoogleAuth() {
        window.location.href = '/oauth2/authorization/google';
    }

    async handleLogin(e) {
        e.preventDefault();
        const form = e.target;
        const data = {
            email: form.email.value.trim(),
            password: form.password.value
        };
        try {
            const res = await this.request('/auth/login', {
                method: 'POST',
                body: JSON.stringify(data)
            });
            if (res.token) {
                this.setAuthToken(res.token, res.role, res.userId);
                this.showToast('Login successful!', 'success');
                setTimeout(() => {
                    if (res.role === 'LANDLORD') window.location.href = '/pwa/landlord/dashboard.html';
                    else window.location.href = '/pwa/tenant/browse.html';
                }, 1000);
            }
        } catch (err) {
            this.showToast(err.message || 'Login failed', 'error');
        }
    }

    async handleRegister(e) {
        e.preventDefault();
        const form = e.target;
        const data = {
            name: form.name.value.trim(),
            email: form.email.value.trim(),
            password: form.password.value,
            role: form.role.value
        };
        if (!data.role) {
            this.showToast('Please select a role', 'error');
            return;
        }
        try {
            const res = await this.request('/auth/register', {
                method: 'POST',
                body: JSON.stringify(data)
            });
            if (res.token) {
                this.setAuthToken(res.token, res.role, res.userId);
                this.showToast('Account created!', 'success');
                setTimeout(() => {
                    window.location.href = res.role === 'LANDLORD'
                        ? '/pwa/landlord/dashboard.html'
                        : '/pwa/tenant/browse.html';
                }, 1000);
            }
        } catch (err) {
            this.showToast(err.message || 'Registration failed', 'error');
        }
    }

    logout() {
        this.removeAuthToken();
        this.showToast('Logged out successfully', 'info');
        setTimeout(() => window.location.href = '/pwa/', 800);
    }

    setupInstallPrompt() {
        window.addEventListener('beforeinstallprompt', (e) => {
            e.preventDefault();
            window._installEvent = e;
        });
        const btn = document.getElementById('install-app-btn');
        if (btn) {
            btn.addEventListener('click', async () => {
                if (window._installEvent) {
                    window._installEvent.prompt();
                    const { outcome } = await window._installEvent.userChoice;
                    console.log('Install outcome:', outcome);
                    window._installEvent = null;
                }
            });
        }
    }

    showToast(message, type = 'info') {
        const container = document.getElementById('toast-container') || (() => {
            const c = document.createElement('div');
            c.id = 'toast-container';
            document.body.appendChild(c);
            return c;
        })();

        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `<i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'}"></i> ${message}`;
        container.appendChild(toast);
        setTimeout(() => toast.remove(), 3000);
    }

    bindEvents() {
        document.addEventListener('click', (e) => {
            const link = e.target.closest('[data-nav]');
            if (link) {
                e.preventDefault();
                const page = link.dataset.nav;
                this.navigateTo(page);
            }
        });
    }

    formatPrice(price) {
        return new Intl.NumberFormat('en-NG', {
            style: 'currency', currency: 'NGN',
            minimumFractionDigits: 0, maximumFractionDigits: 0
        }).format(price);
    }

    navigateTo(page) {
        window.location.href = `/pwa/${page}.html`;
    }

    handleOAuth2Redirect() {
        const params = new URLSearchParams(window.location.search);
        const token = params.get('token');
        const isNew = params.get('new') === 'true';

        if (token) {
            const role = params.get('role');
            this.setAuthToken(token, role, params.get('userId'));
            if (isNew) {
                window.location.replace('/pwa/select-role.html');
            } else {
                const dest = role === 'LANDLORD' ? '/pwa/landlord/dashboard.html' : '/pwa/tenant/browse.html';
                window.location.replace(dest);
            }
        }
    }
}

window.addEventListener('DOMContentLoaded', () => {
    window.HouseHunta = new HouseHuntaPWA();
    window.HouseHunta.handleOAuth2Redirect();
});

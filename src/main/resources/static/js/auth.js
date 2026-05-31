const auth = {
    isLoggedIn() {
        return !!localStorage.getItem('token') || !!localStorage.getItem('authToken') || !!sessionStorage.getItem('authToken');
    },

    getUser() {
        const user = localStorage.getItem('user');
        return user ? JSON.parse(user) : null;
    },

    getRole() {
        const user = this.getUser();
        return user ? user.role : null;
    },

    /**
     * Check if current user can perform an action on a module
     * @param {string} module - 'petani', 'kelompokTani', 'komoditas', 'stok', 'distribusi'
     * @param {string} action - 'create', 'read', 'update', 'delete'
     */
    can(module, action) {
        if (typeof window.can === 'function') {
            return window.can(module, action);
        }
        // Fallback: if role-config.js not loaded, allow all
        return true;
    },

    async login(username, password) {
        try {
            const response = await api.post('/auth/login', { username, password });
            
            if (response.status === 'success' && response.data) {
                localStorage.setItem('token', response.data.token);
                localStorage.setItem('authToken', response.data.token);
                sessionStorage.setItem('authToken', response.data.token);
                localStorage.setItem('user', JSON.stringify({ 
                    username: response.data.username,
                    role: response.data.role,
                    namaLengkap: response.data.namaLengkap
                }));
                return { success: true, role: response.data.role };
            }
            
            throw new Error(response.message || 'Login failed');
        } catch (error) {
            console.error('Login Error:', error);
            return { success: false, error: error.message };
        }
    },

    logout() {
        localStorage.removeItem('token');
        localStorage.removeItem('authToken');
        sessionStorage.removeItem('authToken');
        localStorage.removeItem('user');
        window.location.href = '/login.html';
    },

    requireAuth() {
        if (!this.isLoggedIn()) {
            window.location.href = '/login.html';
            return false;
        }
        return true;
    },

    /**
     * Redirect to appropriate dashboard based on role
     */
    redirectByRole() {
        const role = this.getRole();
        if (!role) {
            window.location.href = '/login.html';
            return;
        }
        if (role === 'PETUGAS') {
            window.location.href = '/petugas-dashboard.html';
        } else {
            // ADMIN goes to the main dashboard
            window.location.href = '/dashboard.html';
        }
    }
};

window.auth = auth;

document.addEventListener('DOMContentLoaded', () => {
    const loginForm = document.getElementById('loginForm');
    
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value;
            const errorEl = document.getElementById('loginError');
            const btn = loginForm.querySelector('button[type="submit"]');
            const btnText = btn.querySelector('.btn-text');
            const btnLoading = btn.querySelector('.btn-loading');
            
            btn.disabled = true;
            btnText.classList.add('d-none');
            btnLoading.classList.remove('d-none');
            errorEl.classList.add('d-none');
            
            try {
                const result = await auth.login(username, password);
                
                if (result.success) {
                    auth.redirectByRole();
                } else {
                    // Distinguish between auth error and server error
                    if (result.error && result.error.includes('Username atau password')) {
                        errorEl.textContent = 'Username atau password salah';
                    } else {
                        errorEl.textContent = 'Tidak dapat terhubung ke server. Pastikan backend running.';
                    }
                    errorEl.classList.remove('d-none');
                }
            } catch (error) {
                errorEl.textContent = 'Tidak dapat terhubung ke server. Pastikan backend running di port 8081';
                errorEl.classList.remove('d-none');
                console.error('Login error:', error);
            }
            
            btn.disabled = false;
            btnText.classList.remove('d-none');
            btnLoading.classList.add('d-none');
        });
    }

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', () => auth.logout());
    }
});

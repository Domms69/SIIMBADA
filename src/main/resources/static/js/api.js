const API_BASE_URL = '/api/v1';

const api = {
    async request(endpoint, options = {}) {
        const token = localStorage.getItem('token') || localStorage.getItem('authToken') || sessionStorage.getItem('authToken') || '';
        
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                ...(token && { 'Authorization': `Bearer ${token}` }),
                ...options.headers
            },
            ...options
        };

        try {
            const response = await fetch(`${API_BASE_URL}${endpoint}`, defaultOptions);
            
            let data;
            try {
                data = await response.json();
            } catch (e) {
                data = { message: 'Invalid response' };
            }
            
            // Handle 401 Unauthorized - token expired or missing
            if (response.status === 401) {
                localStorage.removeItem('token');
                localStorage.removeItem('authToken');
                sessionStorage.removeItem('authToken');
                localStorage.removeItem('user');
                window.location.href = '/login.html';
                throw new Error('Sesi berakhir. Silakan login kembali.');
            }
            
            // Handle 403 Forbidden - insufficient permissions
            if (response.status === 403) {
                throw new Error('Anda tidak memiliki akses ke fitur ini.');
            }
            
            if (!response.ok) {
                throw new Error(data.message || `HTTP ${response.status}: Request failed`);
            }
            
            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },

    get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    },

    post(endpoint, body) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(body)
        });
    },

    put(endpoint, body) {
        return this.request(endpoint, {
            method: 'PUT',
            body: JSON.stringify(body)
        });
    },

    delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    },

    patch(endpoint, body = {}) {
        return this.request(endpoint, {
            method: 'PATCH',
            body: JSON.stringify(body)
        });
    }
};

window.api = api;

// Auth check - redirect to login if not authenticated
if (!auth.isLoggedIn()) {
    window.location.href = '/login.html';
    throw new Error('Unauthorized');
}

document.addEventListener('DOMContentLoaded', () => {
    const toggleBtn = document.getElementById('toggleBtn');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');
    
    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('show');
            overlay.classList.toggle('show');
        });
        
        overlay.addEventListener('click', () => {
            sidebar.classList.remove('show');
            overlay.classList.remove('show');
        });
    }

    // Display user info
    const user = auth.getUser();
    if (user) {
        const userDisplay = document.getElementById('userDisplay');
        if (userDisplay) {
            userDisplay.textContent = user.namaLengkap || user.username || 'User';
        }
        
        // Display role badge
        const roleBadge = document.getElementById('roleBadge');
        if (roleBadge && user.role) {
            roleBadge.textContent = user.role;
            if (user.role === 'ADMIN') roleBadge.className = 'badge bg-danger';
            else if (user.role === 'PETUGAS') roleBadge.className = 'badge bg-warning text-dark';

        }
    }

    // Render dynamic sidebar based on role
    renderSidebar();

    // Highlight active nav item
    const currentPage = window.location.pathname.split('/').pop();
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
        const href = item.getAttribute('href');
        if (href === currentPage || (currentPage === 'dashboard.html' && href === 'dashboard.html')) {
            item.classList.add('active');
        }
    });
});

/**
 * Render sidebar dynamically based on user role
 */
function renderSidebar() {
    const config = getRoleConfig();
    const nav = document.getElementById('sidebarNav');
    if (!config || !nav) return;

    let html = '';
    config.sidebar.forEach(item => {
        if (item.section) {
            html += `<div class="nav-section">${item.section}</div>`;
        } else {
            const isActive = window.location.pathname.endsWith(item.href) ? ' active' : '';
            html += `<a class="nav-item${isActive}" href="${item.href}">
                <i class="bi ${item.icon}"></i> ${item.label}
            </a>`;
        }
    });

    nav.innerHTML = html;
}

/**
 * Hide action buttons based on role permissions
 * Call this on page load for CRUD pages
 */
function applyPermissions() {
    // Create buttons
    if (!can('petani', 'create')) hideElement('#btnAddPetani, .btn-create-petani');
    if (!can('kelompokTani', 'create')) hideElement('#btnAddKelompok, .btn-create-kelompok');
    if (!can('komoditas', 'create')) hideElement('#btnAddKomoditas, .btn-create-komoditas');
    if (!can('stok', 'create')) hideElement('#btnAddStok, .btn-create-stok');
    if (!can('distribusi', 'create')) hideElement('#btnAddDistribusi, .btn-create-distribusi');

    // Edit buttons
    if (!can('petani', 'update')) hideAll('.btn-edit-petani');
    if (!can('kelompokTani', 'update')) hideAll('.btn-edit-kelompok');
    if (!can('komoditas', 'update')) hideAll('.btn-edit-komoditas');
    if (!can('stok', 'update')) hideAll('.btn-edit-stok');
    if (!can('distribusi', 'update')) hideAll('.btn-edit-distribusi');

    // Delete buttons
    if (!can('petani', 'delete')) hideAll('.btn-delete-petani');
    if (!can('kelompokTani', 'delete')) hideAll('.btn-delete-kelompok');
    if (!can('komoditas', 'delete')) hideAll('.btn-delete-komoditas');
    if (!can('stok', 'delete')) hideAll('.btn-delete-stok');
    if (!can('distribusi', 'delete')) hideAll('.btn-delete-distribusi');
}

function hideElement(selector) {
    document.querySelectorAll(selector).forEach(el => el.style.display = 'none');
}

function hideAll(selector) {
    hideElement(selector);
}

window.app = {
    showLoading(container) {
        container.innerHTML = `
            <div class="loading-spinner">
                <div class="spinner-border" role="status">
                    <span class="visually-hidden">Loading...</span>
                </div>
            </div>
        `;
    },

    showEmpty(container, message = 'Tidak ada data') {
        container.innerHTML = `
            <div class="empty-state">
                <i class="bi bi-inbox"></i>
                <p>${message}</p>
            </div>
        `;
    },

    showError(container, message = 'Terjadi kesalahan') {
        container.innerHTML = `
            <div class="alert alert-danger">${message}</div>
        `;
    },

    formatDate(dateStr) {
        if (!dateStr) return '-';
        const date = new Date(dateStr);
        return date.toLocaleDateString('id-ID', { day: 'numeric', month: 'short', year: 'numeric' });
    },

    formatNumber(num) {
        if (num === null || num === undefined) return '-';
        return new Intl.NumberFormat('id-ID').format(num);
    },

    applyPermissions
};

// Auto-apply permissions on pages that have CRUD operations
document.addEventListener('DOMContentLoaded', () => {
    if (typeof applyPermissions === 'function') {
        applyPermissions();
    }
});

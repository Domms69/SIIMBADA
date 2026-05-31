/**
 * Role Configuration - Menu, permissions, dan dashboard widgets per role
 * Digunakan untuk dynamic rendering sidebar dan dashboard content
 */
const ROLE_CONFIG = {
    ADMIN: {
        label: 'Administrator',
        sidebar: [
            { section: 'Dashboard' },
            { icon: 'bi-speedometer2', label: 'Dashboard', href: 'dashboard.html' },
            { section: 'Data Master' },
            { icon: 'bi-people', label: 'Petani', href: 'pages/petani.html' },
            { icon: 'bi-collection', label: 'Kelompok Tani', href: 'pages/kelompok-tani.html' },
            { icon: 'bi-box-seam', label: 'Komoditas', href: 'pages/komoditas.html' },
            { icon: 'bi-archive', label: 'Stok Pangan', href: 'pages/stok.html' },
            { icon: 'bi-truck', label: 'Distribusi', href: 'pages/distribusi.html' },
            { section: 'Manajemen' },
            { icon: 'bi-person-gear', label: 'Manajemen User', href: 'pages/users.html' }
        ],
        permissions: {
            petani: { create: true, read: true, update: true, delete: true },
            kelompokTani: { create: true, read: true, update: true, delete: true },
            komoditas: { create: true, read: true, update: true, delete: true },
            stok: { create: true, read: true, update: true, delete: true },
            distribusi: { create: true, read: true, update: true, delete: true }
        },
        dashboardWidgets: ['stats', 'charts', 'recent-activity', 'quick-actions']
    },
    PETUGAS: {
        label: 'Petugas Lapangan',
        sidebar: [
            { section: 'Dashboard' },
            { icon: 'bi-speedometer2', label: 'Dashboard', href: 'dashboard.html' },
            { section: 'Input Data' },
            { icon: 'bi-people', label: 'Petani', href: 'pages/petani.html' },
            { icon: 'bi-archive', label: 'Stok Pangan', href: 'pages/stok.html' },
            { section: 'Referensi' },
            { icon: 'bi-collection', label: 'Kelompok Tani', href: 'pages/kelompok-tani.html' },
            { icon: 'bi-box-seam', label: 'Komoditas', href: 'pages/komoditas.html' }
        ],
        permissions: {
            petani: { create: true, read: true, update: true, delete: false },
            kelompokTani: { create: false, read: true, update: false, delete: false },
            komoditas: { create: false, read: true, update: false, delete: false },
            stok: { create: true, read: true, update: true, delete: false },
            distribusi: { create: false, read: true, update: false, delete: false }
        },
        dashboardWidgets: ['stats', 'quick-input', 'recent-input']
    },

        dashboardWidgets: ['stats', 'alerts', 'charts']
    }
};

/**
 * Helper: Get role config for current user
 */
function getRoleConfig() {
    const user = auth.getUser();
    if (!user || !user.role) return null;
    return ROLE_CONFIG[user.role] || null;
}

/**
 * Helper: Check if current user has permission
 * @param {string} module - 'petani', 'kelompokTani', 'komoditas', 'stok', 'distribusi'
 * @param {string} action - 'create', 'read', 'update', 'delete'
 */
function can(module, action) {
    const config = getRoleConfig();
    if (!config || !config.permissions[module]) return false;
    return config.permissions[module][action] === true;
}

window.ROLE_CONFIG = ROLE_CONFIG;
window.getRoleConfig = getRoleConfig;
window.can = can;

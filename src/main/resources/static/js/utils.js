/**
 * SIMBADA PANGAN - Shared Utilities
 * Modal dialog, Toast notifications, API wrapper
 */

(function () {
    'use strict';

    var API_BASE = window.location.origin;

    function getAuthToken() {
        var token = sessionStorage.getItem('authToken') || localStorage.getItem('authToken') || localStorage.getItem('token') || '';
        return token;
    }

    function getAuthHeaders() {
        var token = getAuthToken();
        var headers = { 'Content-Type': 'application/json', 'Accept': 'application/json' };
        if (token) { headers['Authorization'] = 'Bearer ' + token; }
        return headers;
    }

    window.apiCall = async function (endpoint, options) {
        options = options || {};
        var url = endpoint.startsWith('http') ? endpoint : API_BASE + endpoint;
        var config = { method: options.method || 'GET', headers: Object.assign({}, getAuthHeaders(), options.headers || {}) };
        if (options.body && typeof options.body === 'object') { config.body = JSON.stringify(options.body); }
        try {
            var response = await fetch(url, config);
            var data = await response.json();
            if (!response.ok) { throw new Error(data.message || 'Request failed'); }
            return data;
        } catch (error) { console.error('API Error:', error); throw error; }
    };

    window.showToast = function (message, type) {
        type = type || 'success';
        var container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.style.cssText = 'position:fixed;top:20px;right:20px;z-index:100000;display:flex;flex-direction:column;gap:10px;';
            document.body.appendChild(container);
        }
        var toast = document.createElement('div');
        var colors = { success: { bg: '#16a34a', icon: '\u2713' }, error: { bg: '#dc2626', icon: '\u2717' }, warning: { bg: '#f59e0b', icon: '\u26A0' }, info: { bg: '#3b82f6', icon: '\u2139' } };
        var color = colors[type] || colors.info;
        toast.style.cssText = 'background:' + color.bg + ';color:white;padding:14px 20px;border-radius:8px;font-size:14px;font-family:Inter,sans-serif;box-shadow:0 4px 12px rgba(0,0,0,0.15);min-width:280px;max-width:400px;display:flex;align-items:center;gap:10px;animation:slideIn 0.3s ease;';
        toast.innerHTML = '<span style=\"font-size:18px;font-weight:bold;\">' + color.icon + '</span><span>' + message + '</span>';
        container.appendChild(toast);
        setTimeout(function () { toast.style.opacity = '0'; toast.style.transition = 'opacity 0.3s ease'; setTimeout(function () { if (toast.parentNode) toast.parentNode.removeChild(toast); }, 300); }, 3000);
    };

    window.showConfirmModal = function (title, message, onConfirm) {
        var existing = document.getElementById('confirm-modal-overlay');
        if (existing) existing.remove();
        var overlay = document.createElement('div');
        overlay.id = 'confirm-modal-overlay';
        overlay.style.cssText = 'position:fixed;top:0;left:0;width:100%;height:100%;background:rgba(0,0,0,0.5);z-index:99999;display:flex;align-items:center;justify-content:center;animation:fadeIn 0.2s ease;';
        var modal = document.createElement('div');
        modal.style.cssText = 'background:white;border-radius:12px;padding:32px;max-width:420px;width:90%;box-shadow:0 20px 60px rgba(0,0,0,0.3);animation:scaleIn 0.2s ease;';
        modal.innerHTML = '<div style=\"display:flex;align-items:center;gap:12px;margin-bottom:16px;\"><div style=\"width:40px;height:40px;border-radius:50%;background:#fef2f2;display:flex;align-items:center;justify-content:center;\"><svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"#dc2626\" stroke-width=\"2\"><path d=\"M3 6h18M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2\"/></svg></div><h3 style=\"margin:0;font-size:18px;font-weight:600;color:#1e293b;font-family:Inter,sans-serif;\">' + title + '</h3></div><p style=\"margin:0 0 24px;color:#64748b;font-size:14px;line-height:1.6;font-family:Inter,sans-serif;\">' + message + '</p><div style=\"display:flex;gap:12px;justify-content:flex-end;\"><button id=\"confirm-modal-cancel\" style=\"padding:10px 20px;border:1px solid #e2e8f0;border-radius:8px;background:white;color:#64748b;font-size:14px;font-weight:500;cursor:pointer;font-family:Inter,sans-serif;\">Batal</button><button id=\"confirm-modal-ok\" style=\"padding:10px 20px;border:none;border-radius:8px;background:#dc2626;color:white;font-size:14px;font-weight:500;cursor:pointer;font-family:Inter,sans-serif;\">Hapus</button></div>';
        overlay.appendChild(modal);
        document.body.appendChild(overlay);
        if (!document.getElementById('modal-anim-styles')) { var s = document.createElement('style'); s.id = 'modal-anim-styles'; s.textContent = '@keyframes fadeIn{from{opacity:0}to{opacity:1}}@keyframes scaleIn{from{transform:scale(0.9);opacity:0}to{transform:scale(1);opacity:1}}@keyframes slideIn{from{transform:translateX(100%);opacity:0}to{transform:translateX(0);opacity:1}}'; document.head.appendChild(s); }
        var cancelBtn = document.getElementById('confirm-modal-cancel');
        var okBtn = document.getElementById('confirm-modal-ok');
        function closeModal() { if (overlay.parentNode) overlay.parentNode.removeChild(overlay); }
        cancelBtn.addEventListener('click', closeModal);
        okBtn.addEventListener('click', function () { closeModal(); if (onConfirm) onConfirm(); });
        overlay.addEventListener('click', function (e) { if (e.target === overlay) closeModal(); });
        document.addEventListener('keydown', function handler(e) { if (e.key === 'Escape') { closeModal(); document.removeEventListener('keydown', handler); } });
    };

    window.setButtonLoading = function (btn, loading) {
        if (loading) { btn.disabled = true; btn.dataset.originalText = btn.innerHTML; btn.innerHTML = 'Memproses...'; } else { btn.disabled = false; btn.innerHTML = btn.dataset.originalText || btn.innerHTML; }
    };

    window.navigateTo = function (url) { window.location.href = url; };


    // --- DARK MODE LOGIC ---
    function initDarkMode() {
        var isDark = localStorage.getItem('darkMode') === 'true';
        
        // Inject Dark Mode CSS dynamically
        if (!document.getElementById('dark-mode-styles')) {
            var style = document.createElement('style');
            style.id = 'dark-mode-styles';
            style.textContent = `
                
                body.dark-theme, body.dark-theme .main-wrapper { background-color: #0f172a !important; color: #f8fafc !important; }
                body.dark-theme .topbar { background-color: #1e293b !important; border-color: #334155 !important; }
                body.dark-theme .content-area { background-color: #0f172a !important; }
                
                body.dark-theme .profile-header-card, body.dark-theme .settings-card, 
                body.dark-theme .table-card, body.dark-theme .chart-card, 
                body.dark-theme .qr-card, body.dark-theme .stat-box, 
                body.dark-theme .kpi-card, body.dark-theme .summary-section,
                body.dark-theme .stat-card, body.dark-theme .map-container,
                body.dark-theme .form-container, body.dark-theme .login-card,
                body.dark-theme .timeline-node, body.dark-theme .group-card, 
                body.dark-theme .komoditas-table-card, body.dark-theme .total-box, 
                body.dark-theme .komoditas-summary-card, body.dark-theme .table-footer,
                body.dark-theme .stok-card, body.dark-theme .chart-container,
                body.dark-theme .pagination-info, body.dark-theme .summary-list {
                    background-color: #1e293b !important;
                    border-color: #334155 !important;
                    color: #f8fafc !important;
                }

                body.dark-theme h1, body.dark-theme h2, body.dark-theme h3, 
                body.dark-theme h4, body.dark-theme p, body.dark-theme span, 
                body.dark-theme label, body.dark-theme th, body.dark-theme td,
                body.dark-theme .user-name, body.dark-theme .sc-title,
                body.dark-theme .ph-name-row h3, body.dark-theme .breadcrumb .current,
                body.dark-theme .nav-item, body.dark-theme .qr-title,
                body.dark-theme .stat-value, body.dark-theme .page-title,
                body.dark-theme .total-box-value, body.dark-theme .stok-value,
                body.dark-theme .kpi-val, body.dark-theme .kpi-title,
                body.dark-theme .data-table td, body.dark-theme .data-table th,
                body.dark-theme .stok-table td, body.dark-theme .stok-table th {
                    color: #f8fafc !important;
                }
                
                body.dark-theme .data-table tr, body.dark-theme .stok-table tr {
                    border-color: #334155 !important;
                }

                body.dark-theme .sidebar-brand h1, body.dark-theme .sidebar-brand p, 
                body.dark-theme .sidebar-info-box span, body.dark-theme .sidebar-info-box strong,
                body.dark-theme .nav-item, body.dark-theme .nav-item.active {
                    color: white !important;
                }

                body.dark-theme .breadcrumb a, body.dark-theme .text-muted, 
                body.dark-theme .user-role, body.dark-theme .sc-sub, 
                body.dark-theme .ph-meta, body.dark-theme .qr-sub,
                body.dark-theme .stat-label, body.dark-theme .kpi-sub,
                body.dark-theme .total-box-sub, body.dark-theme .group-meta,
                body.dark-theme .table-footer span {
                    color: #94a3b8 !important;
                }

                body.dark-theme input, body.dark-theme select, body.dark-theme .form-select, 
                body.dark-theme .filter-select, body.dark-theme .date-picker-simulate, 
                body.dark-theme .date-picker, body.dark-theme .search-bar, body.dark-theme .search-bar input,
                body.dark-theme .rows-per-page, body.dark-theme .ft-select, body.dark-theme .ac-select,
                body.dark-theme .tab-btn, body.dark-theme .search-box input {
                    background-color: #0f172a !important;
                    color: #f8fafc !important;
                    border-color: #334155 !important;
                }
                
                body.dark-theme .data-table tr:hover { background-color: #334155 !important; }
                
                body.dark-theme .tab-btn.active {
                    background-color: #108e45 !important;
                    color: white !important;
                    border-color: #108e45 !important;
                }

                body.dark-theme .btn-outline-green {
                    background-color: transparent !important;
                    color: #108e45 !important;
                    border-color: #108e45 !important;
                }

                body.dark-theme .btn-outline-green:hover {
                    background-color: #064e27 !important;
                }

                body.dark-theme .btn-primary {
                    background-color: #108e45 !important;
                    color: white !important;
                }
                
                body.dark-theme .btn-icon, body.dark-theme .page-item {
                    background-color: #0f172a !important;
                    border-color: #334155 !important;
                    color: #cbd5e1 !important;
                }
                
                body.dark-theme .page-item.active {
                    background-color: #108e45 !important;
                    color: white !important;
                }
                
                body.dark-theme .pref-item { border-color: #334155 !important; }
                body.dark-theme .card-divider { border-color: #334155 !important; }
                
                body.dark-theme .alert-info-box {
                    background-color: #1e3a8a !important;
                    border-color: #1e40af !important;
                }
                body.dark-theme .alert-info-box .ai-title, body.dark-theme .alert-info-box .ai-sub {
                    color: #bfdbfe !important;
                }
                body.dark-theme .alert-info-box svg { color: #93c5fd !important; }
                
                body.dark-theme .qr-card:hover, body.dark-theme .group-card:hover {

                    border-color: #475569 !important;
                }
            `;
            document.head.appendChild(style);
        }

        if (isDark) {
            document.body.classList.add('dark-theme');
        } else {
            document.body.classList.remove('dark-theme');
        }

        // Attach listener to Dark Mode toggle if we are on pengaturan.html
        window.addEventListener('DOMContentLoaded', function() {
            var prefTitles = document.querySelectorAll('.pref-title');
            prefTitles.forEach(function(title) {
                if (title.textContent.trim() === 'Dark Mode') {
                    var toggleInput = title.parentElement.nextElementSibling.querySelector('input[type="checkbox"]');
                    if (toggleInput) {
                        toggleInput.checked = isDark;
                        toggleInput.addEventListener('change', function() {
                            localStorage.setItem('darkMode', this.checked);
                            if (this.checked) {
                                document.body.classList.add('dark-theme');
                            } else {
                                document.body.classList.remove('dark-theme');
                            }
                        });
                    }
                }
            });
        });
    }

    initDarkMode();
    // -------------------------



    // --- MULTI-LANGUAGE LOGIC ---
    function initLanguage() {
        var currentLang = localStorage.getItem('lang') || 'id';
        
        var enDict = {
            "Dashboard": "Dashboard",
            "Petani": "Farmers",
            "Kelompok Tani": "Farmer Groups",
            "Komoditas": "Commodities",
            "Stok Pangan": "Food Stock",
            "Distribusi": "Distribution",
            "Pengguna": "Users",
            "Laporan": "Reports",
            "Pengaturan": "Settings",
            "Bantuan": "Help",
            "Sistem Informasi Manajemen": "Management Information System",
            "Basis Data Pangan": "Food Database",
            "Profil & Pengaturan": "Profile & Settings",
            "Kelola informasi profil dan pengaturan akun Anda": "Manage your profile information and account settings",
            "Informasi Pribadi": "Personal Information",
            "Perbarui informasi pribadi Anda": "Update your personal information",
            "Nama Lengkap": "Full Name",
            "No. HP": "Phone Number",
            "Simpan Perubahan": "Save Changes",
            "Keamanan": "Security",
            "Ubah password akun Anda secara berkala": "Change your account password regularly",
            "Preferensi": "Preferences",
            "Atur preferensi tampilan dan notifikasi": "Configure display and notification preferences",
            "Notifikasi Email": "Email Notifications",
            "Terima notifikasi melalui email": "Receive notifications via email",
            "Notifikasi Stok Menipis": "Low Stock Notifications",
            "Dapatkan notifikasi stok < 500 ton": "Get notified when stock is < 500 tons",
            "Aktifkan tema gelap": "Enable dark theme",
            "Bahasa": "Language",
            "Ubah Foto": "Change Photo",
            "Bergabung sejak 10 Januari 2024": "Joined since January 10, 2024",
            "Laporan & Analisis Ketahanan Pangan": "Food Security Reports & Analytics",
            "Analisis data pangan untuk mendukung pengambilan keputusan": "Food data analysis to support decision making",
            "Laporan Stok Bulanan": "Monthly Stock Report",
            "Ringkasan stok pangan per bulan": "Monthly food stock summary",
            "Manajemen Distribusi Pangan": "Food Distribution Management",
            "Kelola dan pantau distribusi pangan secara real-time": "Manage and monitor food distribution in real-time",
            "Semua": "All",
            "Proses": "Processing",
            "Selesai": "Completed",
            "Batal": "Cancelled",
            "Buat Distribusi": "Create Distribution",
            "Tanggal": "Date",
            "Jumlah": "Amount",
            "Jenis": "Type",
            "Tujuan": "Destination",
            "Status": "Status",
            "Aksi": "Action",
            "Jual": "Sell",
            "Hibah": "Grant",
            "Detail": "Detail",
            "Batalkan": "Cancel",
            "Memuat data distribusi...": "Loading distribution data...",
            "Distribusi per Bulan": "Distribution per Month",
            "Monitoring Stok Pangan": "Food Stock Monitoring",
            "Update Stok": "Update Stock",
            "Total Stok Nasional": "Total National Stock",
            "Total seluruh komoditas": "Total of all commodities",
            "Stok Menipis (< 500 ton)": "Low Stock (< 500 tons)",
            "Perlu perhatian segera": "Needs immediate attention",
            "Gudang Aktif": "Active Warehouses",
            "Tersebar di 12 Provinsi": "Spread across 12 Provinces",
            "Lokasi Gudang": "Warehouse Location",
            "Tanggal Update": "Update Date",
            "Memuat data stok...": "Loading stock data...",
            "Cari": "Search",
            "Admin Utama": "Main Admin"
        };

        if (currentLang === 'en') {
            const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
            let node;
            const textNodes = [];
            while(node = walker.nextNode()) { textNodes.push(node); }
            
            textNodes.forEach(function(n) {
                var text = n.nodeValue.trim();
                if (text && enDict[text]) {
                    n.nodeValue = n.nodeValue.replace(text, enDict[text]);
                }
            });

            // Translate placeholders
            document.querySelectorAll('input[placeholder]').forEach(function(input) {
                if (enDict[input.placeholder]) {
                    input.placeholder = enDict[input.placeholder];
                }
            });
            
            // Translate Select Options if they perfectly match
            document.querySelectorAll('option').forEach(function(opt) {
                var text = opt.textContent.trim();
                if (enDict[text]) {
                    opt.textContent = enDict[text];
                }
            });
        }

        // Attach listener to Language dropdown if we are on pengaturan.html
        window.addEventListener('DOMContentLoaded', function() {
            var prefTitles = document.querySelectorAll('.pref-title');
            prefTitles.forEach(function(title) {
                if (title.textContent.trim() === 'Bahasa' || title.textContent.trim() === 'Language') {
                    var select = title.parentElement.querySelector('select');
                    if (select) {
                        select.value = currentLang === 'en' ? 'English' : 'Indonesia';
                        select.addEventListener('change', function() {
                            localStorage.setItem('lang', this.value === 'English' ? 'en' : 'id');
                            window.location.reload();
                        });
                    }
                }
            });
        });
    }

    initLanguage();
    // -------------------------

})();

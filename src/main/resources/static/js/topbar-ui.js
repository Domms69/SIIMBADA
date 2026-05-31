/**
 * SIMBADA PANGAN - Topbar UI
 * Global search modal, notification dropdown, user dropdown
 * Included on all pages that have the topbar
 */

(function () {
    'use strict';

    var API_BASE = window.location.origin;

    function getAuthToken() {
        return sessionStorage.getItem('authToken') || localStorage.getItem('authToken') || localStorage.getItem('token') || '';
    }

    function getAuthHeaders() {
        var token = getAuthToken();
        var headers = { 'Content-Type': 'application/json', 'Accept': 'application/json' };
        if (token) { headers['Authorization'] = 'Bearer ' + token; }
        return headers;
    }

    function getUserInfo() {
        try {
            var raw = sessionStorage.getItem('user') || localStorage.getItem('user');
            return raw ? JSON.parse(raw) : null;
        } catch (e) { return null; }
    }

    // ==========================================
    // NOTIFICATION DROPDOWN
    // ==========================================
    var notifDropdown = null;

    function toggleNotificationDropdown(btn) {
        if (notifDropdown && notifDropdown.parentNode) {
            notifDropdown.parentNode.removeChild(notifDropdown);
            notifDropdown = null;
            return;
        }
        closeAllDropdowns();
        loadNotifications(btn);
    }

    function loadNotifications(btn) {
        fetch(API_BASE + '/api/v1/notifications?limit=10', { headers: getAuthHeaders() })
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (resp) {
                var notifs = (resp && resp.data) ? resp.data : [];
                renderNotificationDropdown(btn, notifs);
            })
            .catch(function () {
                renderNotificationDropdown(btn, []);
            });
    }

    function renderNotificationDropdown(btn, notifs) {
        closeAllDropdowns();

        var panel = document.createElement('div');
        panel.id = 'simbada-notif-dropdown';
        panel.style.cssText = 'position:absolute;top:calc(100% + 8px);right:0;width:380px;max-height:480px;background:white;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,0.12);border:1px solid #e2e8f0;z-index:10000;overflow:hidden;display:flex;flex-direction:column;font-family:Inter,sans-serif;';

        // Header
        var header = document.createElement('div');
        header.style.cssText = 'padding:16px 20px;border-bottom:1px solid #e2e8f0;display:flex;justify-content:space-between;align-items:center;';
        header.innerHTML = '<h4 style="margin:0;font-size:1rem;font-weight:700;color:#1e293b;">Notifikasi</h4>' +
            '<span style="font-size:0.75rem;color:#64748b;">' + notifs.length + ' item</span>';
        panel.appendChild(header);

        // Body
        var body = document.createElement('div');
        body.style.cssText = 'flex:1;overflow-y:auto;';

        if (notifs.length === 0) {
            body.innerHTML = '<div style="padding:40px 20px;text-align:center;color:#94a3b8;font-size:0.9rem;">Tidak ada notifikasi</div>';
        } else {
            var html = '';
            for (var i = 0; i < notifs.length; i++) {
                var n = notifs[i];
                var icon = n.type === 'STOK_RENDAH' ? '\u26A0\uFE0F' : n.type === 'DISTRIBUSI_SELESAI' ? '\u2705' : '\uD83D\uDE9A';
                var bg = n.type === 'STOK_RENDAH' ? '#FFF7ED' : n.type === 'DISTRIBUSI_SELESAI' ? '#F0FDF4' : '#EFF6FF';
                html += '<a href="' + (n.link || '#') + '" class="simbada-notif-item" style="display:flex;gap:12px;padding:14px 20px;border-bottom:1px solid #f1f5f9;text-decoration:none;transition:background 0.15s;cursor:pointer;">' +
                    '<div style="width:36px;height:36px;border-radius:8px;background:' + bg + ';display:flex;align-items:center;justify-content:center;font-size:16px;flex-shrink:0;">' + icon + '</div>' +
                    '<div style="flex:1;min-width:0;">' +
                    '<div style="font-size:0.85rem;font-weight:600;color:#1e293b;margin-bottom:2px;">' + escapeHtml(n.title || '') + '</div>' +
                    '<div style="font-size:0.8rem;color:#64748b;line-height:1.4;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + escapeHtml(n.message || '') + '</div>' +
                    '<div style="font-size:0.7rem;color:#94a3b8;margin-top:4px;">' + escapeHtml(n.timestamp || '') + '</div>' +
                    '</div></a>';
            }
            body.innerHTML = html;
        }

        panel.appendChild(body);

        // Position
        var rect = btn.getBoundingClientRect();
        panel.style.position = 'fixed';
        panel.style.top = (rect.bottom + 8) + 'px';
        panel.style.right = (window.innerWidth - rect.right) + 'px';

        document.body.appendChild(panel);
        notifDropdown = panel;

        // Close on outside click
        setTimeout(function () {
            document.addEventListener('click', closeNotifOnOutside);
        }, 0);
    }

    function closeNotifOnOutside(e) {
        if (notifDropdown && !notifDropdown.contains(e.target) && !e.target.closest('#topbarNotifBtn')) {
            if (notifDropdown.parentNode) notifDropdown.parentNode.removeChild(notifDropdown);
            notifDropdown = null;
            document.removeEventListener('click', closeNotifOnOutside);
        }
    }

    // ==========================================
    // GLOBAL SEARCH MODAL
    // ==========================================
    var searchModal = null;
    var searchDebounceTimer = null;

    function openSearchModal() {
        if (searchModal && searchModal.parentNode) return;
        closeAllDropdowns();

        var overlay = document.createElement('div');
        overlay.id = 'simbada-search-overlay';
        overlay.style.cssText = 'position:fixed;top:0;left:0;width:100%;height:100%;background:rgba(0,0,0,0.4);z-index:10001;display:flex;align-items:flex-start;justify-content:center;padding-top:120px;animation:simbadaFadeIn 0.15s ease;';

        var modal = document.createElement('div');
        modal.id = 'simbada-search-modal';
        modal.style.cssText = 'background:white;border-radius:16px;width:560px;max-width:90vw;max-height:70vh;box-shadow:0 20px 60px rgba(0,0,0,0.2);overflow:hidden;display:flex;flex-direction:column;font-family:Inter,sans-serif;animation:simbadaSlideUp 0.2s ease;';

        // Search input
        var inputWrap = document.createElement('div');
        inputWrap.style.cssText = 'padding:16px 20px;border-bottom:1px solid #e2e8f0;display:flex;align-items:center;gap:12px;';
        inputWrap.innerHTML = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" stroke-width="2"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/></svg>' +
            '<input id="simbada-search-input" type="text" placeholder="Cari petani, komoditas, distribusi..." style="flex:1;border:none;outline:none;font-size:1rem;color:#1e293b;font-family:Inter,sans-serif;" autocomplete="off" />' +
            '<kbd style="padding:2px 8px;border:1px solid #e2e8f0;border-radius:4px;font-size:0.7rem;color:#94a3b8;background:#f8fafc;">ESC</kbd>';
        modal.appendChild(inputWrap);

        // Results
        var results = document.createElement('div');
        results.id = 'simbada-search-results';
        results.style.cssText = 'flex:1;overflow-y:auto;min-height:200px;';
        results.innerHTML = '<div style="padding:40px 20px;text-align:center;color:#94a3b8;font-size:0.9rem;">Ketik untuk mencari...</div>';
        modal.appendChild(results);

        overlay.appendChild(modal);
        document.body.appendChild(overlay);
        searchModal = overlay;

        // Focus input
        var input = document.getElementById('simbada-search-input');
        if (input) input.focus();

        // Event listeners
        input.addEventListener('input', function () {
            clearTimeout(searchDebounceTimer);
            var q = this.value.trim();
            if (q.length < 2) {
                results.innerHTML = '<div style="padding:40px 20px;text-align:center;color:#94a3b8;font-size:0.9rem;">Ketik minimal 2 karakter...</div>';
                return;
            }
            searchDebounceTimer = setTimeout(function () { performSearch(q); }, 300);
        });

        overlay.addEventListener('click', function (e) {
            if (e.target === overlay) closeSearchModal();
        });

        document.addEventListener('keydown', handleSearchKeydown);
    }

    function handleSearchKeydown(e) {
        if (e.key === 'Escape') closeSearchModal();
    }

    function closeSearchModal() {
        if (searchModal && searchModal.parentNode) searchModal.parentNode.removeChild(searchModal);
        searchModal = null;
        document.removeEventListener('keydown', handleSearchKeydown);
    }

    function performSearch(query) {
        var results = document.getElementById('simbada-search-results');
        if (!results) return;

        results.innerHTML = '<div style="padding:30px 20px;text-align:center;color:#94a3b8;"><span style="display:inline-block;width:20px;height:20px;border:2px solid #e2e8f0;border-top-color:#108e45;border-radius:50%;animation:spin 0.8s linear infinite;"></span> Mencari...</div>';

        fetch(API_BASE + '/api/v1/search?q=' + encodeURIComponent(query), { headers: getAuthHeaders() })
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (resp) {
                var data = (resp && resp.data) ? resp.data : { results: [], totalResults: 0 };
                renderSearchResults(results, data);
            })
            .catch(function () {
                results.innerHTML = '<div style="padding:30px 20px;text-align:center;color:#94a3b8;">Gagal memuat hasil pencarian</div>';
            });
    }

    function renderSearchResults(container, data) {
        var items = data.results || [];
        if (items.length === 0) {
            container.innerHTML = '<div style="padding:30px 20px;text-align:center;color:#94a3b8;">Tidak ditemukan hasil untuk "' + escapeHtml(data.query || '') + '"</div>';
            return;
        }

        // Group by type
        var groups = {};
        for (var i = 0; i < items.length; i++) {
            var item = items[i];
            if (!groups[item.type]) groups[item.type] = [];
            groups[item.type].push(item);
        }

        var typeLabels = {
            'petani': '\uD83D\uDC64 Petani',
            'komoditas': '\uD83C\uDF3E Komoditas',
            'kelompok-tani': '\uD83D\uDC65 Kelompok Tani',
            'distribusi': '\uD83D\uDE9A Distribusi',
            'stok': '\uD83D\uDCE6 Stok Pangan'
        };

        var html = '';
        var typeKeys = Object.keys(groups);
        for (var g = 0; g < typeKeys.length; g++) {
            var type = typeKeys[g];
            var typeItems = groups[type];
            html += '<div style="padding:8px 20px 4px;font-size:0.75rem;font-weight:600;color:#94a3b8;text-transform:uppercase;letter-spacing:0.5px;">' + (typeLabels[type] || type) + ' (' + typeItems.length + ')</div>';

            for (var j = 0; j < typeItems.length; j++) {
                var item = typeItems[j];
                html += '<a href="' + escapeHtml(item.link || '#') + '" class="simbada-search-result-item" style="display:flex;flex-direction:column;padding:12px 20px;border-bottom:1px solid #f1f5f9;text-decoration:none;transition:background 0.15s;cursor:pointer;">' +
                    '<div style="font-size:0.9rem;font-weight:600;color:#1e293b;">' + escapeHtml(item.title || '') + '</div>' +
                    '<div style="font-size:0.8rem;color:#64748b;margin-top:2px;">' + escapeHtml(item.subtitle || '') + '</div>' +
                    '</a>';
            }
        }

        html += '<div style="padding:10px 20px;text-align:center;font-size:0.75rem;color:#94a3b8;border-top:1px solid #e2e8f0;">Menampilkan ' + items.length + ' dari ' + data.totalResults + ' hasil</div>';
        container.innerHTML = html;
    }

    // ==========================================
    // USER DROPDOWN
    // ==========================================
    var userDropdown = null;

    function toggleUserDropdown(btn) {
        if (userDropdown && userDropdown.parentNode) {
            userDropdown.parentNode.removeChild(userDropdown);
            userDropdown = null;
            return;
        }
        closeAllDropdowns();

        var user = getUserInfo();
        var nama = (user && user.namaLengkap) ? user.namaLengkap : 'User';
        var role = (user && user.role) ? user.role : '';
        var username = (user && user.username) ? user.username : '';

        var panel = document.createElement('div');
        panel.id = 'simbada-user-dropdown';
        panel.style.cssText = 'position:fixed;top:0;right:0;width:260px;background:white;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,0.12);border:1px solid #e2e8f0;z-index:10000;overflow:hidden;font-family:Inter,sans-serif;';

        // Position
        var rect = btn.getBoundingClientRect();
        panel.style.top = (rect.bottom + 8) + 'px';
        panel.style.right = (window.innerWidth - rect.right) + 'px';

        // User info
        var info = document.createElement('div');
        info.style.cssText = 'padding:16px 20px;border-bottom:1px solid #e2e8f0;';
        info.innerHTML = '<div style="font-size:0.95rem;font-weight:700;color:#1e293b;">' + escapeHtml(nama) + '</div>' +
            '<div style="font-size:0.8rem;color:#64748b;">' + escapeHtml(username) + '</div>' +
            (role ? '<span style="display:inline-block;margin-top:6px;padding:2px 8px;border-radius:4px;font-size:0.7rem;font-weight:600;background:#dcfce7;color:#16a34a;">' + escapeHtml(role) + '</span>' : '');
        panel.appendChild(info);

        // Menu items
        var menu = document.createElement('div');
        menu.style.cssText = 'padding:8px 0;';

        var items = [
            { icon: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>', label: 'Profil Saya', action: function () { showToast('Halaman profil', 'info'); } },
            { icon: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"/><circle cx="12" cy="12" r="3"/></svg>', label: 'Pengaturan', action: function () { window.location.href = '/pages/pengaturan.html'; } },
            { icon: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#dc2626" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>', label: 'Keluar', action: doLogout, danger: true }
        ];

        for (var i = 0; i < items.length; i++) {
            (function (item) {
                var row = document.createElement('div');
                row.style.cssText = 'display:flex;align-items:center;gap:10px;padding:10px 20px;cursor:pointer;transition:background 0.15s;color:' + (item.danger ? '#dc2626' : '#475569') + ';font-size:0.9rem;';
                row.innerHTML = item.icon + '<span>' + item.label + '</span>';
                row.addEventListener('mouseenter', function () { this.style.background = '#f8fafc'; });
                row.addEventListener('mouseleave', function () { this.style.background = 'transparent'; });
                row.addEventListener('click', function () {
                    closeAllDropdowns();
                    item.action();
                });
                menu.appendChild(row);
            })(items[i]);
        }

        panel.appendChild(menu);
        document.body.appendChild(panel);
        userDropdown = panel;

        setTimeout(function () {
            document.addEventListener('click', closeUserOnOutside);
        }, 0);
    }

    function closeUserOnOutside(e) {
        if (userDropdown && !userDropdown.contains(e.target) && !e.target.closest('#topbarUserBtn')) {
            if (userDropdown.parentNode) userDropdown.parentNode.removeChild(userDropdown);
            userDropdown = null;
            document.removeEventListener('click', closeUserOnOutside);
        }
    }

    function doLogout() {
        sessionStorage.removeItem('authToken');
        sessionStorage.removeItem('user');
        localStorage.removeItem('authToken');
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = '/login.html';
    }

    // ==========================================
    // NOTIFICATION BADGE UPDATE
    // ==========================================
    function updateNotificationBadge() {
        fetch(API_BASE + '/api/v1/notifications/count', { headers: getAuthHeaders() })
            .then(function (r) { return r.ok ? r.json() : null; })
            .then(function (resp) {
                var count = (resp && resp.data) ? resp.data : 0;
                var badges = document.querySelectorAll('#notifBadge, .notification-badge');
                for (var i = 0; i < badges.length; i++) {
                    if (count > 0) {
                        badges[i].textContent = count > 99 ? '99+' : count;
                        badges[i].style.display = 'flex';
                    } else {
                        badges[i].style.display = 'none';
                    }
                }
            })
            .catch(function () {
                // Keep static badge if API fails
            });
    }

    // ==========================================
    // USER INFO UPDATE
    // ==========================================
    function updateUserInfo() {
        var user = getUserInfo();
        if (!user) return;

        var namaEls = document.querySelectorAll('.user-name');
        for (var i = 0; i < namaEls.length; i++) {
            namaEls[i].textContent = user.namaLengkap || user.username || 'User';
        }

        var roleEls = document.querySelectorAll('.user-role');
        for (var j = 0; j < roleEls.length; j++) {
            roleEls[j].textContent = user.role || '';
        }
    }

    // ==========================================
    // CLOSE ALL DROPDOWNS
    // ==========================================
    function closeAllDropdowns() {
        if (notifDropdown && notifDropdown.parentNode) {
            notifDropdown.parentNode.removeChild(notifDropdown);
            notifDropdown = null;
        }
        if (userDropdown && userDropdown.parentNode) {
            userDropdown.parentNode.removeChild(userDropdown);
            userDropdown = null;
        }
    }

    // ==========================================
    // HELPERS
    // ==========================================
    function escapeHtml(str) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(str));
        return div.innerHTML;
    }

    // ==========================================
    // AUTO-INIT ON DOMContentLoaded
    // ==========================================
    function init() {
        // Update user info
        updateUserInfo();

        // Update notification badge
        updateNotificationBadge();

        // Attach search button click
        var searchBtns = document.querySelectorAll('#topbarSearchBtn, .topbar-icon[title="Cari"], .topbar-icon[data-action="search"]');
        for (var i = 0; i < searchBtns.length; i++) {
            searchBtns[i].style.cursor = 'pointer';
            searchBtns[i].addEventListener('click', function (e) {
                e.preventDefault();
                e.stopPropagation();
                openSearchModal();
            });
        }

        // Attach notification button click
        var notifBtns = document.querySelectorAll('#topbarNotifBtn, .topbar-icon[title="Notifikasi"], .topbar-icon[data-action="notification"]');
        for (var j = 0; j < notifBtns.length; j++) {
            notifBtns[j].style.cursor = 'pointer';
            (function (btn) {
                btn.addEventListener('click', function (e) {
                    e.preventDefault();
                    e.stopPropagation();
                    toggleNotificationDropdown(btn);
                });
            })(notifBtns[j]);
        }

        // Attach user profile click
        var userBtns = document.querySelectorAll('#topbarUserBtn, .user-profile');
        for (var k = 0; k < userBtns.length; k++) {
            userBtns[k].style.cursor = 'pointer';
            (function (btn) {
                btn.addEventListener('click', function (e) {
                    e.preventDefault();
                    e.stopPropagation();
                    toggleUserDropdown(btn);
                });
            })(userBtns[k]);
        }
    }

    // Add animations
    if (!document.getElementById('simbada-topbar-anim')) {
        var style = document.createElement('style');
        style.id = 'simbada-topbar-anim';
        style.textContent = '@keyframes simbadaFadeIn{from{opacity:0}to{opacity:1}}@keyframes simbadaSlideUp{from{opacity:0;transform:translateY(-10px)}to{opacity:1;transform:translateY(0)}}@keyframes spin{to{transform:rotate(360deg)}}' +
            '.simbada-notif-item:hover{background:#f8fafc !important}' +
            '.simbada-search-result-item:hover{background:#f0fdf4 !important}';
        document.head.appendChild(style);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

    // Expose for manual use
    window.SimbadaTopbar = {
        openSearch: openSearchModal,
        closeAll: closeAllDropdowns,
        updateBadge: updateNotificationBadge,
        logout: doLogout
    };

})();

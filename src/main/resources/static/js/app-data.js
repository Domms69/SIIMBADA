/**
 * SIMBADA PANGAN - App Data Layer
 * Fetch data from REST API and render tables dynamically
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

    // ==========================================
    // Fetch Data from API
    // ==========================================
    window.fetchData = async function (endpoint) {
        var url = endpoint.startsWith('http') ? endpoint : API_BASE + endpoint;
        try {
            var response = await fetch(url, { headers: getAuthHeaders() });
            if (!response.ok) {
                if (response.status === 401 || response.status === 403) {
                    console.warn('Auth required for', endpoint);
                    return [];
                }
                throw new Error('HTTP ' + response.status);
            }
            var data = await response.json();
            return data.data || [];
        } catch (error) {
            console.error('Fetch error for', endpoint, ':', error);
            return [];
        }
    };

    // ==========================================
    // Format Helpers
    // ==========================================
    window.formatNumber = function (num) {
        if (num === null || num === undefined) return '0';
        return Number(num).toLocaleString('id-ID');
    };

    window.formatDate = function (dateStr) {
        if (!dateStr) return '-';
        try {
            var d = new Date(dateStr);
            var months = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
            return d.getDate() + ' ' + months[d.getMonth()] + ' ' + d.getFullYear();
        } catch (e) { return dateStr; }
    };

    window.formatCurrency = function (num) {
        if (!num) return 'Rp 0';
        return 'Rp ' + Number(num).toLocaleString('id-ID');
    };

    // ==========================================
    // Status Badge HTML
    // ==========================================
    window.getStatusBadge = function (status) {
        var map = {
            'AKTIF': 'status-aktif',
            'NONAKTIF': 'status-nonaktif',
            'SELESAI': 'status-selesai',
            'PROSES': 'status-proses',
            'BATAL': 'status-batal'
        };
        var cls = map[status] || '';
        return '<span class="status-badge">' + (status || '-') + '</span>';
    };

    window.getJenisBadge = function (jenis) {
        var map = { 'BANTUAN': 'blue', 'JUAL': 'green', 'HIBAH': 'purple' };
        var color = map[jenis] || 'gray';
        return '<span class="pill-jenis" style="background:var(--' + color + ', #' + (color === 'blue' ? '3b82f6' : color === 'green' ? '22c55e' : 'a855f7') + ');color:white;padding:2px 8px;border-radius:4px;font-size:12px;">' + (jenis || '-') + '</span>';
    };

    // ==========================================
    // Render Table
    // ==========================================
    window.renderTable = function (tbodySelector, rows, renderRowFn) {
        var tbody = document.querySelector(tbodySelector);
        if (!tbody) { console.warn('Table body not found:', tbodySelector); return; }

        if (!rows || rows.length === 0) {
            var colCount = tbody.closest('table').querySelector('thead th').length || 1;
            tbody.innerHTML = '<tr><td colspan="' + colCount + '" style="text-align:center;padding:40px;color:#94a3b8;">Tidak ada data</td></tr>';
            window.updatePaginationUI(tbodySelector, 0);
            return;
        }

        var html = '';
        for (var i = 0; i < rows.length; i++) {
            html += renderRowFn(rows[i], i);
        }
        tbody.innerHTML = html;

        window.updatePaginationUI(tbodySelector, rows.length);

        // Re-init lucide icons if available
        if (window.lucide) { lucide.createIcons(); }
    };

    // ==========================================
    // Loading / Empty States
    // ==========================================
    window.showTableLoading = function (tbodySelector) {
        var tbody = document.querySelector(tbodySelector);
        if (!tbody) return;
        var colCount = tbody.closest('table').querySelector('thead th').length || 1;
        tbody.innerHTML = '<tr><td colspan="' + colCount + '" style="text-align:center;padding:40px;color:#94a3b8;"><span style="display:inline-block;width:24px;height:24px;border:3px solid #e2e8f0;border-top-color:#16a34a;border-radius:50%;animation:spin 0.8s linear infinite;"></span><br>Memuat data...</td></tr>';
    };

    // ==========================================
    // Search / Filter Helper
    // ==========================================
    window.filterTable = function (searchSelector, tableSelector) {
        var searchInput = document.querySelector(searchSelector);
        if (!searchInput) return;
        searchInput.addEventListener('input', function () {
            var query = this.value.toLowerCase();
            var rows = document.querySelectorAll(tableSelector + ' tbody tr');
            for (var i = 0; i < rows.length; i++) {
                var text = rows[i].textContent.toLowerCase();
                rows[i].style.display = text.includes(query) ? '' : 'none';
            }
        });
    };

    // ==========================================
    // Tab / Pill Filter Helper
    // ==========================================
    window.setupTabFilter = function (tabSelector, tableSelector, getFilterValue) {
        var tabs = document.querySelectorAll(tabSelector);
        for (var i = 0; i < tabs.length; i++) {
            (function (tab) {
                tab.addEventListener('click', function () {
                    document.querySelectorAll(tabSelector).forEach(function (t) { t.classList.remove('active'); });
                    tab.classList.add('active');
                    var filter = tab.textContent.trim().toLowerCase();
                    var rows = document.querySelectorAll(tableSelector + ' tbody tr');
                    for (var j = 0; j < rows.length; j++) {
                        var val = getFilterValue(rows[j]).toLowerCase();
                        rows[j].style.display = (filter === 'semua' || filter === 'all' || val.includes(filter)) ? '' : 'none';
                    }
                });
            })(tabs[i]);
        }
    };

    // ==========================================
    // Pagination UI Helper
    // ==========================================
    window.updatePaginationUI = function(tableSelector, totalItems, itemsPerPage) {
        itemsPerPage = itemsPerPage || 10;
        var table = document.querySelector(tableSelector);
        if (!table) return;
        var card = table.closest('.table-card, .komoditas-table-card, .stok-card, .card');
        if (!card) return;
        var footer = card.querySelector('.table-footer, .pagination-footer');
        if (!footer) return;
        
        var showingText = footer.querySelector('.showing-text');
        var pagination = footer.querySelector('.pagination');
        
        var totalPages = Math.ceil(totalItems / itemsPerPage) || 1;
        var end = Math.min(itemsPerPage, totalItems);
        var start = totalItems > 0 ? 1 : 0;
        
        if (showingText) {
            // Check if English language is active
            var lang = localStorage.getItem('lang') || 'id';
            if (lang === 'en') {
                showingText.textContent = 'Showing ' + start + ' - ' + end + ' of ' + totalItems;
            } else {
                showingText.textContent = 'Menampilkan ' + start + ' - ' + end + ' dari ' + totalItems;
            }
        }
        
        if (pagination) {
            var html = '<div class="page-item nav-arrow disabled" style="opacity:0.5;cursor:not-allowed;"><i data-lucide="chevron-left"></i></div>';
            for (var i = 1; i <= totalPages; i++) {
                var active = i === 1 ? 'active' : '';
                html += '<div class="page-item ' + active + '" data-page="' + i + '">' + i + '</div>';
            }
            html += '<div class="page-item nav-arrow ' + (totalPages <= 1 ? 'disabled' : '') + '" style="' + (totalPages <= 1 ? 'opacity:0.5;cursor:not-allowed;' : '') + '"><i data-lucide="chevron-right"></i></div>';
            pagination.innerHTML = html;
            if (window.lucide) lucide.createIcons();

            // Bind click events for real pagination
            var pageBtns = pagination.querySelectorAll('.page-item[data-page]');
            pageBtns.forEach(function(btn) {
                btn.addEventListener('click', function() {
                    var pageNum = parseInt(this.getAttribute('data-page'));
                    if (!pageNum) return;
                    
                    pageBtns.forEach(function(b) { b.classList.remove('active'); });
                    this.classList.add('active');

                    var tbody = table.querySelector('tbody');
                    if (tbody) {
                        var rows = tbody.querySelectorAll('tr');
                        // Exclude loading/empty rows
                        if (rows.length === 1 && rows[0].querySelector('td[colspan]')) return;

                        var startIndex = (pageNum - 1) * itemsPerPage;
                        var endIndex = startIndex + itemsPerPage;

                        for (var r = 0; r < rows.length; r++) {
                            // If row is hidden by filter (e.g. style.display='none' manually set by other scripts), 
                            // we would ideally need a separate class, but since all scripts just use display, 
                            // we just apply pagination to all rows.
                            if (r >= startIndex && r < endIndex) {
                                rows[r].style.display = '';
                            } else {
                                rows[r].style.display = 'none';
                            }
                        }

                        // Update showing text
                        var actStart = totalItems === 0 ? 0 : startIndex + 1;
                        var actEnd = Math.min(endIndex, totalItems);
                        if (showingText) {
                            var lang = localStorage.getItem('lang') || 'id';
                            if (lang === 'en') {
                                showingText.textContent = 'Showing ' + actStart + ' - ' + actEnd + ' of ' + totalItems;
                            } else {
                                showingText.textContent = 'Menampilkan ' + actStart + ' - ' + actEnd + ' dari ' + totalItems;
                            }
                        }
                    }
                });
            });
            
            // Trigger page 1 initially
            var firstPageBtn = pagination.querySelector('.page-item[data-page="1"]');
            if (firstPageBtn) firstPageBtn.click();
        }
    };

    // Add spin animation if not exists
    if (!document.getElementById('app-data-spin')) {
        var s = document.createElement('style');
        s.id = 'app-data-spin';
        s.textContent = '@keyframes spin{to{transform:rotate(360deg)}}';
        document.head.appendChild(s);
    }

    console.info('app-data.js loaded');
})();

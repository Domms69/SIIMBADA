import re

filepath = 'src/main/resources/static/js/utils.js'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

dark_mode_script = """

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
                body.dark-theme .timeline-node {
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
                body.dark-theme .stat-value, body.dark-theme .page-title {
                    color: #f8fafc !important;
                }

                body.dark-theme .sidebar-brand h1, body.dark-theme .sidebar-brand p, 
                body.dark-theme .sidebar-info-box span, body.dark-theme .sidebar-info-box strong,
                body.dark-theme .nav-item, body.dark-theme .nav-item.active {
                    color: white !important;
                }

                body.dark-theme .breadcrumb a, body.dark-theme .text-muted, 
                body.dark-theme .user-role, body.dark-theme .sc-sub, 
                body.dark-theme .ph-meta, body.dark-theme .qr-sub,
                body.dark-theme .stat-label, body.dark-theme .kpi-sub {
                    color: #94a3b8 !important;
                }

                body.dark-theme input, body.dark-theme select, body.dark-theme .form-select, 
                body.dark-theme .filter-select, body.dark-theme .date-picker-simulate, 
                body.dark-theme .date-picker, body.dark-theme .search-bar, body.dark-theme .search-bar input,
                body.dark-theme .rows-per-page, body.dark-theme .ft-select, body.dark-theme .ac-select,
                body.dark-theme .tab-btn {
                    background-color: #0f172a !important;
                    color: #f8fafc !important;
                    border-color: #334155 !important;
                }
                
                body.dark-theme .tab-btn.active {
                    background-color: #108e45 !important;
                    color: white !important;
                    border-color: #108e45 !important;
                }

                body.dark-theme .stok-table th, body.dark-theme .stok-table td,
                body.dark-theme .timeline-table th, body.dark-theme .timeline-table td,
                body.dark-theme .top-table th, body.dark-theme .top-table td,
                body.dark-theme .table th, body.dark-theme .table td {
                    border-color: #334155 !important;
                    background-color: #1e293b !important;
                    color: #f8fafc !important;
                }
                
                body.dark-theme .timeline-table::before {
                    background: #334155 !important;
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
                
                body.dark-theme .pref-item {
                    border-color: #334155 !important;
                }
                
                body.dark-theme .alert-info-box {
                    background-color: #1e3a8a !important;
                    border-color: #1e40af !important;
                }
                body.dark-theme .alert-info-box .ai-title, body.dark-theme .alert-info-box .ai-sub {
                    color: #bfdbfe !important;
                }
                body.dark-theme .alert-info-box svg { color: #93c5fd !important; }
                
                body.dark-theme .qr-card:hover {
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
"""

if "function initDarkMode()" not in content:
    content = content.replace("})();", dark_mode_script + "\n})();")
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
    print("Dark Mode logic injected into utils.js")
else:
    print("Dark Mode logic already exists in utils.js")

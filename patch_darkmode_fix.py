import re
import os

# 1. Update utils.js to add more CSS classes
filepath = 'src/main/resources/static/js/utils.js'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# I will replace the CSS block with an extended one
old_css_start = "body.dark-theme, body.dark-theme .main-wrapper"
old_css_end = "body.dark-theme .qr-card:hover {"
if old_css_start in content:
    new_css = """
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
"""
    
    # regex replace
    content = re.sub(r'body\.dark-theme, body\.dark-theme \.main-wrapper.*?body\.dark-theme \.qr-card:hover \{', new_css, content, flags=re.DOTALL)
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)


# 2. Add utils.js to dashboard.html if not there
dash_path = 'src/main/resources/static/dashboard.html'
with open(dash_path, 'r', encoding='utf-8') as f:
    dash_content = f.read()

if 'utils.js' not in dash_content:
    dash_content = dash_content.replace('</body>', '    <script src="js/utils.js"></script>\n</body>')
    with open(dash_path, 'w', encoding='utf-8') as f:
        f.write(dash_content)
        
print("Fixed Dark Mode CSS and added utils.js to dashboard.html")

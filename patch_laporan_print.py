import re

filepath = 'src/main/resources/static/pages/laporan.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add @media print to styles
print_css = """
        /* --- PRINT STYLES --- */
        @media print {
            body { background: white !important; color: black !important; }
            .sidebar, .topbar, .quick-reports-grid, .filter-toolbar, .analytics-sidebar, .page-header, #toast-container {
                display: none !important;
            }
            .dashboard-layout, .main-wrapper, .content-area, .analytics-layout {
                display: block !important;
                height: auto !important;
                width: 100% !important;
                padding: 0 !important;
                margin: 0 !important;
                overflow: visible !important;
            }
            .analytics-card {
                box-shadow: none !important;
                border: 1px solid #ccc !important;
                page-break-inside: avoid !important;
                margin-bottom: 20px !important;
            }
            .chart-container-main, .chart-container-doughnut {
                page-break-inside: avoid !important;
            }
            #printHeader {
                display: block !important;
                text-align: center;
                margin-bottom: 30px;
                border-bottom: 2px solid #108e45;
                padding-bottom: 20px;
            }
            #printHeader h1 { font-size: 24px; color: #1e293b; margin-bottom: 5px; }
            #printHeader p { font-size: 14px; color: #64748b; margin-bottom: 10px; }
            #printHeader .print-meta { font-size: 12px; color: #94a3b8; }
        }
"""
if "/* --- PRINT STYLES --- */" not in content:
    content = content.replace('</style>', print_css + '\n    </style>')

# 2. Add #printHeader HTML
print_html = """
                <!-- Print Header (Hidden on Screen) -->
                <div id="printHeader" style="display: none;">
                    <h1 id="printTitle">Laporan & Analisis Ketahanan Pangan</h1>
                    <p id="printSub">Analisis data pangan untuk mendukung pengambilan keputusan</p>
                    <div class="print-meta">Dicetak pada: <span id="printDate"></span></div>
                </div>
"""
if 'id="printHeader"' not in content:
    content = content.replace('<!-- Page Header -->', print_html + '\n                <!-- Page Header -->')

# 3. Update generateReport function
js_new = """
        function generateReport(btn) {
            var card = btn.closest('.qr-card');
            var title = card ? card.querySelector('.qr-title').textContent.trim() : 'Laporan';
            var sub = card ? card.querySelector('.qr-sub').textContent.trim() : '';
            
            setButtonLoading(btn, true);
            setTimeout(function() {
                setButtonLoading(btn, false);
                showToast(title + ' siap untuk diunduh', 'success');
                
                var printTitle = document.getElementById('printTitle');
                var printSub = document.getElementById('printSub');
                var printDate = document.getElementById('printDate');
                
                if(printTitle) printTitle.textContent = title;
                if(printSub) printSub.textContent = sub;
                if(printDate) {
                    var now = new Date();
                    var months = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
                    printDate.textContent = now.getDate() + ' ' + months[now.getMonth()] + ' ' + now.getFullYear() + ', ' + String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0') + ' WIB';
                }
                
                setTimeout(function() {
                    window.print();
                }, 500);
            }, 1500);
        }
"""

content = re.sub(r'function generateReport\(btn\) \{.*?\n        \}', js_new.strip(), content, flags=re.DOTALL)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Print layout added successfully to laporan.html")

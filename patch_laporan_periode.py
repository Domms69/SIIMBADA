import re

filepath = 'src/main/resources/static/pages/laporan.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Update the Select HTML
content = content.replace(
    '<select class="ft-select">',
    '<select class="ft-select" id="periodeSelect" onchange="changePeriode(this.value)">'
)
content = content.replace(
    '<option>Periode: 6 Bulan</option>\n                                    <option>Periode: 1 Tahun</option>',
    '<option value="6">Periode: 6 Bulan</option>\n                                    <option value="12">Periode: 1 Tahun</option>'
)

# 2. Update the Title HTML
content = content.replace(
    '<div class="ac-title">Tren Stok Pangan 6 Bulan Terakhir',
    '<div class="ac-title" id="trendChartTitle">Tren Stok Pangan 6 Bulan Terakhir'
)

# 3. Add more mock data for 12 months
old_mock = """
                    { namaKomoditas: 'Beras Premium', jumlahStok: 6250, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-10-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 6000, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-11-01T00:00:00' },
"""
new_mock = """
                    { namaKomoditas: 'Beras Premium', jumlahStok: 4500, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-04-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 4800, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-05-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 5100, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-06-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 4900, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-07-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 5300, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-08-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 5700, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-09-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 6250, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-10-01T00:00:00' },
                    { namaKomoditas: 'Beras Premium', jumlahStok: 6000, lokasiGudang: 'Gudang A', tanggalUpdate: '2025-11-01T00:00:00' },
"""
if "2025-04-01T00:00:00" not in content:
    content = content.replace(old_mock, new_mock)


# 4. Modify buildTrendData to respect limit
js_old_trend = """
            // Build trend data from stok entries grouped by date
            function buildTrendData(stokData) {
"""
js_new_trend = """
            // Build trend data from stok entries grouped by date
            window.buildTrendData = function(stokData, limit) {
                limit = limit || 6;
"""
content = content.replace(js_old_trend, js_new_trend)

js_old_return = """
                var labels = Object.keys(dateMap);
                var data = Object.values(dateMap).map(function(v) { return Math.round(v / 1000 * 10) / 10; });
                return { labels: labels, data: data };
            }
"""
js_new_return = """
                var allLabels = Object.keys(dateMap);
                var allData = Object.values(dateMap).map(function(v) { return Math.round(v / 1000 * 10) / 10; });
                
                // Keep only the last `limit` months
                var labels = allLabels.slice(-limit);
                var data = allData.slice(-limit);
                return { labels: labels, data: data };
            }
"""
if "var allLabels =" not in content:
    content = content.replace(js_old_return, js_new_return)


# 5. Modify renderLineChart to store instance
content = content.replace(
    'new Chart(ctx, {',
    'if(window.trendChartInstance) window.trendChartInstance.destroy();\n            window.trendChartInstance = new Chart(ctx, {'
)


# 6. Add changePeriode logic
change_periode_script = """
        // ----------------------------------------
        // Filter Periode
        // ----------------------------------------
        window.changePeriode = function(months) {
            months = parseInt(months);
            // Update Title
            var titleEl = document.getElementById('trendChartTitle');
            if (titleEl) {
                var text = months === 12 ? '1 Tahun' : months + ' Bulan';
                titleEl.innerHTML = 'Tren Stok Pangan ' + text + ' Terakhir <span class="text-muted">(Ton)</span>';
            }
            // Update Chart
            if (window._laporanData && window._laporanData.stok && window.buildTrendData) {
                var trend = window.buildTrendData(window._laporanData.stok, months);
                var ctxLine = document.getElementById('trendChart').getContext('2d');
                var gradientLine = ctxLine.createLinearGradient(0, 0, 0, 250);
                gradientLine.addColorStop(0, 'rgba(22, 163, 74, 0.2)');
                gradientLine.addColorStop(1, 'rgba(22, 163, 74, 0)');
                renderLineChart(ctxLine, gradientLine, trend.labels, trend.data);
            }
        };
"""
if "window.changePeriode" not in content:
    content = content.replace('// Chart 2: Doughnut Chart', change_periode_script + '\n        // Chart 2: Doughnut Chart')

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Periode filter implemented successfully")

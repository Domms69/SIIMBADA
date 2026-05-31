import re

filepath = 'src/main/resources/static/pages/laporan.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace HTML button onclicks
content = content.replace(
    '<div class="export-btn export-pdf" onclick="window.print()">',
    '<div class="export-btn export-pdf" onclick="exportToPDF()">'
)
content = content.replace(
    '<div class="export-btn export-excel" onclick="showToast(\'Laporan Excel berhasil diekspor\', \'success\')">',
    '<div class="export-btn export-excel" onclick="exportToExcel()">'
)
content = content.replace(
    '<div class="export-btn export-csv" onclick="showToast(\'Laporan CSV berhasil diekspor\', \'success\')">',
    '<div class="export-btn export-csv" onclick="exportToCSV()">'
)

# Inject JS export functions
js_exports = """
        function downloadCSV(csv, filename) {
            var csvFile;
            var downloadLink;
            csvFile = new Blob([csv], {type: "text/csv"});
            downloadLink = document.createElement("a");
            downloadLink.download = filename;
            downloadLink.href = window.URL.createObjectURL(csvFile);
            downloadLink.style.display = "none";
            document.body.appendChild(downloadLink);
            downloadLink.click();
        }

        window.exportToCSV = function() {
            showToast('Memproses Laporan CSV...', 'info');
            setTimeout(function() {
                var data = window._laporanData ? window._laporanData.stok : [];
                var csv = 'Nama Komoditas,Jumlah Stok,Lokasi Gudang,Tanggal Update\\n';
                if(data && data.length > 0) {
                    for(var i=0; i<data.length; i++) {
                        var s = data[i];
                        var tgl = s.tanggalUpdate ? s.tanggalUpdate.split('T')[0] : '';
                        csv += '"' + (s.namaKomoditas||'') + '",' + (s.jumlahStok||0) + ',"' + (s.lokasiGudang||'') + '","' + tgl + '"\\n';
                    }
                } else {
                    csv += 'Belum ada data,0,,\\n';
                }
                downloadCSV(csv, 'Laporan_Stok_Pangan.csv');
                showToast('Laporan CSV berhasil diunduh!', 'success');
            }, 800);
        }
        
        window.exportToExcel = function() {
            showToast('Memproses File Excel...', 'info');
            setTimeout(function() {
                var data = window._laporanData ? window._laporanData.stok : [];
                var csv = 'Nama Komoditas\\tJumlah Stok\\tLokasi Gudang\\tTanggal Update\\n';
                if(data && data.length > 0) {
                    for(var i=0; i<data.length; i++) {
                        var s = data[i];
                        var tgl = s.tanggalUpdate ? s.tanggalUpdate.split('T')[0] : '';
                        csv += (s.namaKomoditas||'') + '\\t' + (s.jumlahStok||0) + '\\t' + (s.lokasiGudang||'') + '\\t' + tgl + '\\n';
                    }
                } else {
                    csv += 'Belum ada data\\t0\\t\\t\\n';
                }
                var csvFile = new Blob(["\\ufeff"+csv], {type: "application/vnd.ms-excel;charset=utf-8;"});
                var downloadLink = document.createElement("a");
                downloadLink.download = 'Laporan_Stok_Pangan.xls';
                downloadLink.href = window.URL.createObjectURL(csvFile);
                downloadLink.style.display = "none";
                document.body.appendChild(downloadLink);
                downloadLink.click();
                showToast('File Excel berhasil diunduh!', 'success');
            }, 1200);
        }

        window.exportToPDF = function() {
            showToast('Menyiapkan dokumen PDF...', 'info');
            setTimeout(function() {
                var printTitle = document.getElementById('printTitle');
                var printSub = document.getElementById('printSub');
                var printDate = document.getElementById('printDate');
                if(printTitle) printTitle.textContent = 'Laporan & Analisis Ketahanan Pangan';
                if(printSub) printSub.textContent = 'Laporan lengkap seluruh data analitik';
                if(printDate) {
                    var now = new Date();
                    var months = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
                    printDate.textContent = now.getDate() + ' ' + months[now.getMonth()] + ' ' + now.getFullYear() + ', ' + String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0') + ' WIB';
                }
                window.print();
            }, 800);
        }
"""

if "window.exportToCSV" not in content:
    content = content.replace('// ----------------------------------------\n        // Filter Periode', js_exports + '\n        // ----------------------------------------\n        // Filter Periode')

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Export functions added to laporan.html")

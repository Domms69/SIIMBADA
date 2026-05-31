import re

filepath = 'src/main/resources/static/js/utils.js'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

lang_script = """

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
"""

if "function initLanguage()" not in content:
    content = content.replace("})();", lang_script + "\n})();")
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
    print("Multi-language logic injected into utils.js")
else:
    print("Multi-language logic already exists in utils.js")

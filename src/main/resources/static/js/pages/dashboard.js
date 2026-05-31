async function loadDashboard() {
    const user = auth.getUser();
    const role = user ? user.role : null;

    // Update dashboard title based on role
    const titleEl = document.getElementById('dashboardTitle');
    if (titleEl && user) {
        const roleLabel = user.namaLengkap || user.username;
        const roleType = user.role || '';
        titleEl.textContent = `SIMBADA PANGAN - Dashboard ${roleType}`;
    }

    try {
        // Load stats based on role permissions
        const promises = [];
        
        // All roles can see petani, kelompok, komoditas, distribusi stats
        promises.push(api.get('/petani'));
        promises.push(api.get('/kelompok-tani'));
        promises.push(api.get('/komoditas'));
        promises.push(api.get('/distribusi'));

        const [petaniRes, kelompokRes, komoditasRes, distribusiRes] = await Promise.all(promises);

        const petaniData = petaniRes.data || [];
        const kelompokData = kelompokRes.data || [];
        const komoditasData = komoditasRes.data || [];
        const distribusiData = distribusiRes.data || [];

        document.getElementById('totalPetani').textContent = petaniData.length;
        document.getElementById('totalKelompok').textContent = kelompokData.length;
        document.getElementById('totalKomoditas').textContent = komoditasData.length;
        document.getElementById('totalDistribusi').textContent = distribusiData.length;

        // Petani table
        const petaniTable = document.getElementById('petaniTable');
        if (petaniTable) {
            const tbody = petaniTable.querySelector('tbody');
            if (petaniData.length === 0) {
                tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">Belum ada data petani</td></tr>';
            } else {
                tbody.innerHTML = petaniData.slice(0, 5).map(p => `
                    <tr>
                        <td>${p.nama || p.namaLengkap || '-'}</td>
                        <td>${p.nik || '-'}</td>
                        <td>${p.kelompokTani?.namaKelompok || '-'}</td>
                    </tr>
                `).join('');
            }
        }

        // Komoditas table
        const komoditasTable = document.getElementById('komoditasTable');
        if (komoditasTable) {
            const tbody = komoditasTable.querySelector('tbody');
            if (komoditasData.length === 0) {
                tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">Belum ada data komoditas</td></tr>';
            } else {
                tbody.innerHTML = komoditasData.slice(0, 5).map(k => `
                    <tr>
                        <td>${k.namaKomoditas || '-'}</td>
                        <td>${k.kodeKomoditas || '-'}</td>
                        <td><span class="badge bg-secondary">${k.kategori || '-'}</span></td>
                    </tr>
                `).join('');
            }
        }

        // Role-specific content
        renderRoleContent(role);

    } catch (error) {
        console.error('Error loading dashboard:', error);
        const pageContent = document.getElementById('pageContent');
        if (pageContent) {
            pageContent.innerHTML += `<div class="alert alert-danger mt-3">Gagal memuat dashboard: ${error.message}</div>`;
        }
    }
}

/**
 * Render role-specific dashboard content
 */
function renderRoleContent(role) {
    const container = document.getElementById('roleContent');
    if (!container) return;

    let html = '';

    if (role === 'ADMIN') {
        // Admin: Quick actions
        html = `
            <div class="row g-3 mb-4">
                <div class="col-12">
                    <h5 class="text-white mb-3">⚡ Aksi Cepat</h5>
                </div>
                <div class="col-md-3">
                    <a href="pages/petani.html" class="btn btn-outline-primary w-100">
                        <i class="bi bi-plus-circle me-2"></i>Tambah Petani
                    </a>
                </div>
                <div class="col-md-3">
                    <a href="pages/stok.html" class="btn btn-outline-success w-100">
                        <i class="bi bi-plus-circle me-2"></i>Input Stok
                    </a>
                </div>
                <div class="col-md-3">
                    <a href="pages/distribusi.html" class="btn btn-outline-warning w-100">
                        <i class="bi bi-plus-circle me-2"></i>Buat Distribusi
                    </a>
                </div>
                <div class="col-md-3">
                    <a href="pages/komoditas.html" class="btn btn-outline-info w-100">
                        <i class="bi bi-plus-circle me-2"></i>Tambah Komoditas
                    </a>
                </div>
            </div>
        `;
    } else if (role === 'PETUGAS') {
        // Petugas: Quick input focus
        html = `
            <div class="row g-3 mb-4">
                <div class="col-12">
                    <h5 class="text-white mb-3">📝 Input Data Cepat</h5>
                </div>
                <div class="col-md-6">
                    <a href="pages/petani.html" class="btn btn-outline-primary w-100">
                        <i class="bi bi-plus-circle me-2"></i>Tambah Petani
                    </a>
                </div>
                <div class="col-md-6">
                    <a href="pages/stok.html" class="btn btn-outline-success w-100">
                        <i class="bi bi-plus-circle me-2"></i>Update Stok
                    </a>
                </div>
            </div>
        `;
    }

    container.innerHTML = html;
}

document.addEventListener('DOMContentLoaded', loadDashboard);

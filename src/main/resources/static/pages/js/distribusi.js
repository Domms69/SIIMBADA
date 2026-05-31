let distribusiData = [];
let komoditasData = [];

async function loadDistribusi() {
    const tbody = document.querySelector('table tbody');
    app.showLoading(tbody);

    try {
        const [distRes, komRes] = await Promise.all([
            api.get('/distribusi'),
            api.get('/komoditas')
        ]);

        distribusiData = distRes.data || [];
        komoditasData = komRes.data || [];
        
        populateKomoditasSelect();
        renderDistribusiTable(distribusiData);
    } catch (error) {
        console.error('Error:', error);
        app.showError(tbody, 'Gagal memuat data');
    }
}

function populateKomoditasSelect() {
    const select = document.getElementById('distribusiKomoditas');
    select.innerHTML = '<option value="">-- Pilih Komoditas --</option>' +
        komoditasData.map(k => `<option value="${k.id}">${k.namaKomoditas}</option>`).join('');
}

function renderDistribusiTable(data) {
    const tbody = document.querySelector('table tbody');
    
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    tbody.innerHTML = data.map(d => `
        <tr>
            <td class="fw-medium">${d.komoditas?.namaKomoditas || '-'}</td>
            <td>${app.formatNumber(d.jumlah)} ${d.komoditas?.satuan || ''}</td>
            <td>${app.formatDate(d.tanggalDistribusi)}</td>
            <td>${d.tujuan || '-'}</td>
            <td>${d.jenisDistribusi || '-'}</td>
            <td><span class="badge bg-secondary">${d.status || '-'}</span></td>
            <td>
                ${can('distribusi', 'update') && d.status === 'PROSES' ? `
                <button class="btn btn-sm btn-action btn-outline-success btn-edit-distribusi" onclick="konfirmasiDistribusi(${d.id})" title="Konfirmasi">
                    <i class="bi bi-check-lg"></i>
                </button>
                <button class="btn btn-sm btn-action btn-outline-warning btn-edit-distribusi" onclick="batalkanDistribusi(${d.id})" title="Batalkan">
                    <i class="bi bi-x-lg"></i>
                </button>
                ` : ''}
                ${can('distribusi', 'update') ? `<button class="btn btn-sm btn-action btn-outline-primary btn-edit-distribusi" onclick="editDistribusi(${d.id})"><i class="bi bi-pencil"></i></button>` : ''}
                ${can('distribusi', 'delete') ? `<button class="btn btn-sm btn-action btn-outline-danger btn-delete-distribusi" onclick="deleteDistribusi(${d.id})"><i class="bi bi-trash"></i></button>` : ''}
            </td>
        </tr>
    `).join('');
}

window.editDistribusi = function(id) {
    const dist = distribusiData.find(d => d.id === id);
    if (!dist) return;

    document.getElementById('modalTitle').textContent = 'Edit Distribusi';
    document.getElementById('distribusiId').value = id;
    document.getElementById('distribusiKomoditas').value = dist.komoditas?.id || '';
    document.getElementById('distribusiJumlah').value = dist.jumlah || '';
    document.getElementById('distribusiTanggal').value = dist.tanggalDistribusi || '';
    document.getElementById('distribusiTujuan').value = dist.tujuan || '';
    document.getElementById('distribusiJenis').value = dist.jenisDistribusi || 'BANTUAN';
    document.getElementById('distribusiCatatan').value = dist.catatan || '';

    new bootstrap.Modal(document.getElementById('distribusiModal')).show();
};

window.konfirmasiDistribusi = async function(id) {
    if (!confirm('Konfirmasi distribusi ini selesai?')) return;

    try {
        await api.patch(`/distribusi/${id}/konfirmasi`);
        alert('Distribusi dikonfirmasi');
        loadDistribusi();
    } catch (error) {
        alert('Gagal: ' + error.message);
    }
};

window.batalkanDistribusi = async function(id) {
    const alasan = prompt('Masukkan alasan pembatalan:');
    if (!alasan) return;

    try {
        await api.patch(`/distribusi/${id}/batalkan`, { alasanBatal: alasan });
        alert('Distribusi dibatalkan');
        loadDistribusi();
    } catch (error) {
        alert('Gagal: ' + error.message);
    }
};

window.deleteDistribusi = async function(id) {
    if (!confirm('Yakin hapus distribusi ini?')) return;

    try {
        await api.delete(`/distribusi/${id}`);
        alert('Data dihapus');
        loadDistribusi();
    } catch (error) {
        alert('Gagal: ' + error.message);
    }
};

document.addEventListener('DOMContentLoaded', () => {
    if (!auth.requireAuth()) return;

    const toggleBtn = document.getElementById('toggleBtn');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('show');
            overlay.classList.toggle('show');
        });
        overlay.addEventListener('click', () => {
            sidebar.classList.remove('show');
            overlay.classList.remove('show');
        });
    }

    loadDistribusi();

    document.getElementById('statusFilter').addEventListener('change', (e) => {
        const status = e.target.value;
        const filtered = status 
            ? distribusiData.filter(d => d.status === status)
            : distribusiData;
        renderDistribusiTable(filtered);
    });

    const form = document.getElementById('distribusiForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = document.getElementById('distribusiId').value;
        const today = new Date().toISOString().split('T')[0];
        
        const data = {
            komoditasId: parseInt(document.getElementById('distribusiKomoditas').value),
            jumlah: parseFloat(document.getElementById('distribusiJumlah').value),
            tanggalDistribusi: document.getElementById('distribusiTanggal').value || today,
            tujuan: document.getElementById('distribusiTujuan').value,
            jenisDistribusi: document.getElementById('distribusiJenis').value,
            catatan: document.getElementById('distribusiCatatan').value
        };

        try {
            if (id) {
                await api.put(`/distribusi/${id}`, data);
                alert('Data diperbarui');
            } else {
                await api.post('/distribusi', data);
                alert('Data disimpan');
            }

            bootstrap.Modal.getInstance(document.getElementById('distribusiModal')).hide();
            form.reset();
            loadDistribusi();
        } catch (error) {
            alert('Gagal: ' + error.message);
        }
    });

    const modalEl = document.getElementById('distribusiModal');
    modalEl.addEventListener('hidden.bs.modal', () => {
        document.getElementById('modalTitle').textContent = 'Tambah Distribusi';
        document.getElementById('distribusiId').value = '';
        form.reset();
    });

    document.getElementById('logoutBtn').addEventListener('click', () => auth.logout());
});
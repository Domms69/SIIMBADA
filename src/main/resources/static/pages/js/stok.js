let stokData = [];
let komoditasData = [];

async function loadStok() {
    const tbody = document.querySelector('table tbody');
    app.showLoading(tbody);

    try {
        const [stokRes, komRes] = await Promise.all([
            api.get('/stok'),
            api.get('/komoditas')
        ]);

        stokData = stokRes.data || [];
        komoditasData = komRes.data || [];
        
        populateKomoditasFilter();
        renderStokTable(stokData);
    } catch (error) {
        console.error('Error:', error);
        app.showError(tbody, 'Gagal memuat data');
    }
}

function populateKomoditasFilter() {
    const filter = document.getElementById('komoditasFilter');
    const select = document.getElementById('stokKomoditas');
    
    const options = '<option value="">Semua Komoditas</option>' +
        komoditasData.map(k => `<option value="${k.id}">${k.namaKomoditas}</option>`).join('');
    
    filter.innerHTML = options;
    select.innerHTML = options;
}

function renderStokTable(data) {
    const tbody = document.querySelector('table tbody');
    
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    tbody.innerHTML = data.map(s => `
        <tr>
            <td class="fw-medium">${s.komoditas?.namaKomoditas || '-'}</td>
            <td>${app.formatNumber(s.jumlahStok)} ${s.komoditas?.satuan || ''}</td>
            <td>${s.lokasiGudang || '-'}</td>
            <td>${app.formatDate(s.tanggalUpdate)}</td>
            <td>${s.keterangan || '-'}</td>
            <td>
                ${can('stok', 'update') ? `<button class="btn btn-sm btn-action btn-outline-primary btn-edit-stok" onclick="editStok(${s.id})"><i class="bi bi-pencil"></i></button>` : ''}
                ${can('stok', 'delete') ? `<button class="btn btn-sm btn-action btn-outline-danger btn-delete-stok" onclick="deleteStok(${s.id})"><i class="bi bi-trash"></i></button>` : ''}
            </td>
        </tr>
    `).join('');
}

window.editStok = function(id) {
    const stok = stokData.find(s => s.id === id);
    if (!stok) return;

    document.getElementById('modalTitle').textContent = 'Edit Stok';
    document.getElementById('stokId').value = id;
    document.getElementById('stokKomoditas').value = stok.komoditas?.id || '';
    document.getElementById('stokJumlah').value = stok.jumlahStok || '';
    document.getElementById('stokLokasi').value = stok.lokasiGudang || '';
    document.getElementById('stokTanggal').value = stok.tanggalUpdate || '';
    document.getElementById('stokKeterangan').value = stok.keterangan || '';

    new bootstrap.Modal(document.getElementById('stokModal')).show();
};

window.deleteStok = async function(id) {
    if (!confirm('Yakin hapus stok ini?')) return;

    try {
        await api.delete(`/stok/${id}`);
        alert('Data dihapus');
        loadStok();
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

    loadStok();

    document.getElementById('komoditasFilter').addEventListener('change', (e) => {
        const komId = parseInt(e.target.value);
        const filtered = komId 
            ? stokData.filter(s => s.komoditas?.id === komId)
            : stokData;
        renderStokTable(filtered);
    });

    const form = document.getElementById('stokForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = document.getElementById('stokId').value;
        const today = new Date().toISOString().split('T')[0];
        
        const data = {
            komoditasId: parseInt(document.getElementById('stokKomoditas').value),
            jumlahStok: parseFloat(document.getElementById('stokJumlah').value),
            lokasiGudang: document.getElementById('stokLokasi').value,
            tanggalUpdate: document.getElementById('stokTanggal').value || today,
            keterangan: document.getElementById('stokKeterangan').value
        };

        try {
            if (id) {
                await api.put(`/stok/${id}`, data);
                alert('Data diperbarui');
            } else {
                await api.post('/stok', data);
                alert('Data disimpan');
            }

            bootstrap.Modal.getInstance(document.getElementById('stokModal')).hide();
            form.reset();
            loadStok();
        } catch (error) {
            alert('Gagal: ' + error.message);
        }
    });

    const modalEl = document.getElementById('stokModal');
    modalEl.addEventListener('hidden.bs.modal', () => {
        document.getElementById('modalTitle').textContent = 'Tambah Stok';
        document.getElementById('stokId').value = '';
        form.reset();
    });

    document.getElementById('logoutBtn').addEventListener('click', () => auth.logout());
});
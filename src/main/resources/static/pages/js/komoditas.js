let komoditasData = [];

async function loadKomoditas() {
    const tbody = document.querySelector('table tbody');
    app.showLoading(tbody);

    try {
        const res = await api.get('/komoditas');
        komoditasData = res.data || [];
        renderKomoditasTable(komoditasData);
    } catch (error) {
        console.error('Error:', error);
        app.showError(tbody, 'Gagal memuat data');
    }
}

function renderKomoditasTable(data) {
    const tbody = document.querySelector('table tbody');
    
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    tbody.innerHTML = data.map(k => `
        <tr>
            <td><code>${k.kodeKomoditas || '-'}</code></td>
            <td class="fw-medium">${k.namaKomoditas || '-'}</td>
            <td><span class="badge bg-secondary">${k.kategori || '-'}</span></td>
            <td>${k.satuan || '-'}</td>
            <td>Rp ${app.formatNumber(k.hargaReferensi)}</td>
            <td>
                ${can('komoditas', 'update') ? `<button class="btn btn-sm btn-action btn-outline-primary btn-edit-komoditas" onclick="editKomoditas(${k.id})"><i class="bi bi-pencil"></i></button>` : ''}
                ${can('komoditas', 'delete') ? `<button class="btn btn-sm btn-action btn-outline-danger btn-delete-komoditas" onclick="deleteKomoditas(${k.id})"><i class="bi bi-trash"></i></button>` : ''}
            </td>
        </tr>
    `).join('');
}

window.editKomoditas = function(id) {
    const komoditas = komoditasData.find(k => k.id === id);
    if (!komoditas) return;

    document.getElementById('modalTitle').textContent = 'Edit Komoditas';
    document.getElementById('komoditasId').value = id;
    document.getElementById('komoditasNama').value = komoditas.namaKomoditas || '';
    document.getElementById('komoditasKode').value = komoditas.kodeKomoditas || '';
    document.getElementById('komoditasSatuan').value = komoditas.satuan || 'kg';
    document.getElementById('komoditasKategori').value = komoditas.kategori || 'BERAS';
    document.getElementById('komoditasHarga').value = komoditas.hargaReferensi || '';
    document.getElementById('komoditasDeskripsi').value = komoditas.deskripsi || '';

    new bootstrap.Modal(document.getElementById('komoditasModal')).show();
};

window.deleteKomoditas = async function(id) {
    if (!confirm('Yakin hapus komoditas ini?')) return;

    try {
        await api.delete(`/komoditas/${id}`);
        alert('Data dihapus');
        loadKomoditas();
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

    loadKomoditas();

    const filter = document.getElementById('kategoriFilter');
    filter.addEventListener('change', (e) => {
        const kategori = e.target.value;
        const filtered = kategori 
            ? komoditasData.filter(k => k.kategori === kategori)
            : komoditasData;
        renderKomoditasTable(filtered);
    });

    const form = document.getElementById('komoditasForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = document.getElementById('komoditasId').value;
        const data = {
            namaKomoditas: document.getElementById('komoditasNama').value,
            kodeKomoditas: document.getElementById('komoditasKode').value,
            satuan: document.getElementById('komoditasSatuan').value,
            kategori: document.getElementById('komoditasKategori').value,
            hargaReferensi: parseFloat(document.getElementById('komoditasHarga').value) || null,
            deskripsi: document.getElementById('komoditasDeskripsi').value
        };

        try {
            if (id) {
                await api.put(`/komoditas/${id}`, data);
                alert('Data diperbarui');
            } else {
                await api.post('/komoditas', data);
                alert('Data disimpan');
            }

            bootstrap.Modal.getInstance(document.getElementById('komoditasModal')).hide();
            form.reset();
            loadKomoditas();
        } catch (error) {
            alert('Gagal: ' + error.message);
        }
    });

    const modalEl = document.getElementById('komoditasModal');
    modalEl.addEventListener('hidden.bs.modal', () => {
        document.getElementById('modalTitle').textContent = 'Tambah Komoditas';
        document.getElementById('komoditasId').value = '';
        form.reset();
    });

    document.getElementById('logoutBtn').addEventListener('click', () => auth.logout());
});
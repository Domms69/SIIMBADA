let kelompokData = [];

async function loadKelompok() {
    const tbody = document.querySelector('#kelompokTable tbody');
    app.showLoading(tbody);

    try {
        const res = await api.get('/kelompok-tani');
        kelompokData = res.data || [];
        renderKelompokTable(kelompokData);
    } catch (error) {
        console.error('Error:', error);
        app.showError(tbody, 'Gagal memuat data');
    }
}

function renderKelompokTable(data) {
    const tbody = document.querySelector('#kelompokTable tbody');
    
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    tbody.innerHTML = data.map(k => `
        <tr>
            <td class="fw-medium">${k.namaKelompok || '-'}</td>
            <td>${k.namaKetua || '-'}</td>
            <td>${k.alamat || '-'}</td>
            <td>${k.desa || '-'}</td>
            <td>${k.kecamatan || '-'}</td>
            <td>${k.jumlahAnggota || 0}</td>
            <td>
                ${can('kelompokTani', 'update') ? `<button class="btn btn-sm btn-action btn-outline-primary btn-edit-kelompok" onclick="editKelompok(${k.id})"><i class="bi bi-pencil"></i></button>` : ''}
                ${can('kelompokTani', 'delete') ? `<button class="btn btn-sm btn-action btn-outline-danger btn-delete-kelompok" onclick="deleteKelompok(${k.id})"><i class="bi bi-trash"></i></button>` : ''}
            </td>
        </tr>
    `).join('');
}

window.editKelompok = function(id) {
    const kelompok = kelompokData.find(k => k.id === id);
    if (!kelompok) return;

    document.getElementById('modalTitle').textContent = 'Edit Kelompok Tani';
    document.getElementById('kelompokId').value = id;
    document.getElementById('kelompokNama').value = kelompok.namaKelompok || '';
    document.getElementById('kelompokKetua').value = kelompok.namaKetua || '';
    document.getElementById('kelompokAlamat').value = kelompok.alamat || '';
    document.getElementById('kelompokDesa').value = kelompok.desa || '';
    document.getElementById('kelompokKecamatan').value = kelompok.kecamatan || '';

    new bootstrap.Modal(document.getElementById('kelompokModal')).show();
};

window.deleteKelompok = async function(id) {
    if (!confirm('Yakin hapus kelompok tani ini?')) return;

    try {
        await api.delete(`/kelompok-tani/${id}`);
        alert('Data berhasil dihapus');
        loadKelompok();
    } catch (error) {
        alert('Gagal menghapus: ' + error.message);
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

    loadKelompok();

    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', (e) => {
        const search = e.target.value.toLowerCase();
        const filtered = kelompokData.filter(k => 
            (k.namaKelompok || '').toLowerCase().includes(search) ||
            (k.desa || '').toLowerCase().includes(search) ||
            (k.kecamatan || '').toLowerCase().includes(search)
        );
        renderKelompokTable(filtered);
    });

    const form = document.getElementById('kelompokForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = document.getElementById('kelompokId').value;
        const data = {
            namaKelompok: document.getElementById('kelompokNama').value,
            namaKetua: document.getElementById('kelompokKetua').value,
            alamat: document.getElementById('kelompokAlamat').value,
            desa: document.getElementById('kelompokDesa').value,
            kecamatan: document.getElementById('kelompokKecamatan').value
        };

        try {
            if (id) {
                await api.put(`/kelompok-tani/${id}`, data);
                alert('Data diperbarui');
            } else {
                await api.post('/kelompok-tani', data);
                alert('Data disimpan');
            }

            bootstrap.Modal.getInstance(document.getElementById('kelompokModal')).hide();
            form.reset();
            loadKelompok();
        } catch (error) {
            alert('Gagal: ' + error.message);
        }
    });

    const modalEl = document.getElementById('kelompokModal');
    modalEl.addEventListener('hidden.bs.modal', () => {
        document.getElementById('modalTitle').textContent = 'Tambah Kelompok Tani';
        document.getElementById('kelompokId').value = '';
        form.reset();
    });

    document.getElementById('logoutBtn').addEventListener('click', () => auth.logout());
});
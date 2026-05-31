let petaniData = [];
let kelompokTaniData = [];

async function loadPetani() {
    const tbody = document.querySelector('#petaniTable tbody');
    app.showLoading(tbody);

    try {
        const [petaniRes, kelompokRes] = await Promise.all([
            api.get('/petani'),
            api.get('/kelompok-tani')
        ]);

        petaniData = petaniRes.data || [];
        kelompokTaniData = kelompokRes.data || [];

        renderPetaniTable(petaniData);
        populateKelompokSelect();

    } catch (error) {
        console.error('Error:', error);
        app.showError(tbody, 'Gagal memuat data');
    }
}

function renderPetaniTable(data) {
    const tbody = document.querySelector('#petaniTable tbody');
    
    if (data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">Tidak ada data</td></tr>';
        return;
    }

    tbody.innerHTML = data.map(p => `
        <tr>
            <td><code>${p.nik || '-'}</code></td>
            <td class="fw-medium">${p.nama || '-'}</td>
            <td>${p.alamat || '-'}</td>
            <td>${p.noHp || '-'}</td>
            <td>${p.kelompokTani?.namaKelompok || '-'}</td>
            <td>${app.formatNumber(p.luasLahan)}</td>
            <td>
                ${can('petani', 'update') ? `<button class="btn btn-sm btn-action btn-outline-primary btn-edit-petani" onclick="editPetani(${p.id})"><i class="bi bi-pencil"></i></button>` : ''}
                ${can('petani', 'delete') ? `<button class="btn btn-sm btn-action btn-outline-danger btn-delete-petani" onclick="deletePetani(${p.id})"><i class="bi bi-trash"></i></button>` : ''}
            </td>
        </tr>
    `).join('');
}

function populateKelompokSelect() {
    const select = document.getElementById('petaniKelompok');
    select.innerHTML = '<option value="">-- Pilih Kelompok Tani --</option>' +
        kelompokTaniData.map(k => `<option value="${k.id}">${k.namaKelompok}</option>`).join('');
}

function populateSearchFilter() {
    const searchInput = document.getElementById('searchInput');
    searchInput.addEventListener('input', (e) => {
        const search = e.target.value.toLowerCase();
        const filtered = petaniData.filter(p => 
            (p.nama || '').toLowerCase().includes(search) ||
            (p.nik || '').toLowerCase().includes(search) ||
            (p.kelompokTani?.namaKelompok || '').toLowerCase().includes(search)
        );
        renderPetaniTable(filtered);
    });
}

window.editPetani = function(id) {
    const petani = petaniData.find(p => p.id === id);
    if (!petani) return;

    document.getElementById('modalTitle').textContent = 'Edit Petani';
    document.getElementById('petaniId').value = id;
    document.getElementById('petaniNik').value = petani.nik || '';
    document.getElementById('petaniNama').value = petani.nama || '';
    document.getElementById('petaniAlamat').value = petani.alamat || '';
    document.getElementById('petaniHp').value = petani.noHp || '';
    document.getElementById('petaniKelompok').value = petani.kelompokTani?.id || '';
    document.getElementById('petaniLuas').value = petani.luasLahan || '';

    const modal = new bootstrap.Modal(document.getElementById('petaniModal'));
    modal.show();
};

window.deletePetani = async function(id) {
    if (!confirm('Yakin hapus data petani ini?')) return;

    try {
        await api.delete(`/petani/${id}`);
        alert('Data berhasil dihapus');
        loadPetani();
    } catch (error) {
        alert('Gagal menghapus data: ' + error.message);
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
            overlay.classList.toggle('search');
        });
        overlay.addEventListener('click', () => {
            sidebar.classList.remove('show');
            overlay.classList.remove('show');
        });
    }

    loadPetani();
    populateSearchFilter();

    const form = document.getElementById('petaniForm');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = document.getElementById('petaniId').value;
        const data = {
            nik: document.getElementById('petaniNik').value,
            nama: document.getElementById('petaniNama').value,
            alamat: document.getElementById('petaniAlamat').value,
            noHp: document.getElementById('petaniHp').value,
            kelompokTaniId: parseInt(document.getElementById('petaniKelompok').value) || null,
            luasLahan: parseFloat(document.getElementById('petaniLuas').value) || null
        };

        try {
            if (id) {
                await api.put(`/petani/${id}`, data);
                alert('Data berhasil diperbarui');
            } else {
                await api.post('/petani', data);
                alert('Data berhasil disimpan');
            }

            bootstrap.Modal.getInstance(document.getElementById('petaniModal')).hide();
            form.reset();
            loadPetani();

        } catch (error) {
            alert('Gagal menyimpan: ' + error.message);
        }
    });

    const modalEl = document.getElementById('petaniModal');
    modalEl.addEventListener('hidden.bs.modal', () => {
        document.getElementById('modalTitle').textContent = 'Tambah Petani';
        document.getElementById('petaniId').value = '';
        form.reset();
    });

    document.getElementById('logoutBtn').addEventListener('click', () => auth.logout());
});
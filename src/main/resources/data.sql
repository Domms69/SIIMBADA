-- ============================================================
-- SIMBADA PANGAN - Seed Data untuk H2 Database
-- Database: simbada_pangan (H2 in-memory, MySQL mode)
-- 
-- DATA KOSONG: Hapus semua data sebelum insert ulang
-- NOTE: Karena H2 mode MySQL + ddl-auto=create-drop,
--       data.sql akan dijalankan SETELAH Hibernate membuat tabel.
-- ============================================================

-- ============================================================
-- 1. USERS (2 akun: ADMIN, PETUGAS)
-- Password untuk semua akun (dev): password
-- Hash (BCrypt) sudah diverifikasi cocok dengan "password"
-- ============================================================
INSERT INTO users (id, username, password, role, nama_lengkap, created_at, updated_at) VALUES
(1, 'admin',   '$2a$10$PoldcbeNsZLIMwQjqKvzHuFhoZmlAp2tvGTTX0Vjky.HhKC131YQ2', 'ADMIN',   'Administrator Sistem',       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'petugas', '$2a$10$PoldcbeNsZLIMwQjqKvzHuFhoZmlAp2tvGTTX0Vjky.HhKC131YQ2', 'PETUGAS', 'Petugas Lapangan',           CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================================
-- 2. KOMODITAS (4 komoditas, masing-masing kategori berbeda)
-- Kategori: BERAS, PALAWIJA, HORTIKULTURA, LAINNYA
-- ============================================================
INSERT INTO komoditas (id, nama_komoditas, kode_komoditas, satuan, kategori, harga_referensi, deskripsi, created_at, updated_at) VALUES
(1, 'Beras Premium',   'BRG001', 'Ton',  'BERAS',       15000, 'Beras premium kualitas tinggi asal Jawa Barat',       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Jagung Pipil',    'JAG001', 'Ton',  'PALAWIJA',     8000, 'Jagung pipil kering siap olah',                       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Cabai Merah',     'CBM001', 'Kg',   'HORTIKULTURA', 35000, 'Cabai merah keriting segar dari petani lokal',        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Gula Pasir',      'GLP001', 'Kg',   'LAINNYA',      14000, 'Gula pasir rafinasi kemasan 50 kg',                   CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================================
-- 3. KELOMPOK TANI (2 kelompok)
-- ============================================================
INSERT INTO kelompok_tani (id, nama_kelompok, nama_ketua, alamat, desa, kecamatan, jumlah_anggota, created_at, updated_at) VALUES
(1, 'Tani Makmur',    'Ahmad Subagio',   'Jl. Cisaranten Kidul No. 10',  'Cisaranten Kidul', 'Arcamanik',  3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Tani Sejahtera', 'Siti Nurhayati',  'Jl. Palasari No. 5',           'Palasari',         'Cibiru',     2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================================
-- 4. PETANI (5 petani, terbagi dalam 2 kelompok)
-- ============================================================
INSERT INTO petani (id, nik, nama, alamat, no_hp, luas_lahan, kelompok_tani_id, created_at, updated_at) VALUES
(1, '3201010101010001', 'Ahmad Subagio',   'Jl. Cisaranten Kidul No. 10, Arcamanik',  '081234567890', 2.50, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '3201010101010002', 'Dedi Kurniawan',  'Jl. Cisurupan No. 15, Cibiru',             '082112345678', 3.20, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '3201010101010003', 'Agus Setiawan',   'Jl. Pasir Impun No. 22, Mandalajati',      '082211223344', 4.00, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '3201010101010004', 'Siti Nurhayati',  'Jl. Palasari No. 5, Cibiru',               '081323456789', 1.75, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '3201010101010005', 'Eka Prasetyo',    'Jl. Sukamiskin No. 8, Arcamanik',          '081287654321', 2.10, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================================
-- 5. KOMODITAS_KELOMPOK_TANI (junction Many-to-Many)
-- ============================================================
INSERT INTO komoditas_kelompok_tani (komoditas_id, kelompok_tani_id, tahun_musim, target_produksi, realisasi_produksi) VALUES
(1, 1, 2026, 50.00, 45.00),
(2, 1, 2026, 30.00, 28.00),
(3, 2, 2026, 10.00,  8.50),
(4, 2, 2026, 15.00, 12.00);

-- ============================================================
-- 6. STOK PANGAN (4 record, setiap komoditas terwakili)
-- ============================================================
INSERT INTO stok_pangan (id, komoditas_id, jumlah_stok, lokasi_gudang, tanggal_update, keterangan, updated_by, created_at, updated_at) VALUES
(1, 1, 5200, 'Gudang Utama - Gedebage',     '2026-05-20', 'Stok beras premium siap distribusi',   1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 2150, 'Gudang B - Ujungberung',      '2026-05-20', 'Stok jagung pipil kering',             2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 3,  350, 'Gudang C - Arcamanik',        '2026-05-19', 'Stok cabai merah (cold storage)',      2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 4,  800, 'Gudang A - Cibiru',           '2026-05-18', 'Stok gula pasir kemasan 50 kg',        1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================================
-- 7. DISTRIBUSI (5 record - mencakup semua status & jenis)
-- Status distribusi: PROSES, SELESAI, BATAL
-- Jenis distribusi: BANTUAN, JUAL, HIBAH
-- ============================================================
INSERT INTO distribusi (id, komoditas_id, jumlah, tanggal_distribusi, tujuan, jenis_distribusi, petugas_id, status, catatan, created_at, updated_at) VALUES
(1, 1, 50.00, '2026-05-18', 'Kecamatan Gedebage, Kota Bandung',      'BANTUAN', 2, 'SELESAI', 'Bantuan pangan bulan Mei untuk warga kurang mampu',              CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 25.00, '2026-05-19', 'Kecamatan Cibiru, Kota Bandung',        'JUAL',    2, 'PROSES',  'Penjualan jagung ke pedagang pasar tradisional',                  CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 1, 12.00, '2026-05-17', 'Kecamatan Arcamanik, Kota Bandung',     'BANTUAN', 2, 'BATAL',   'Dibatalkan karena kendala logistik dan cuaca buruk',              CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 4,  5.00, '2026-05-16', 'Kecamatan Ujungberung, Kota Bandung',   'HIBAH',   2, 'SELESAI', 'Hibah gula pasir ke Dinas Sosial Kota Bandung',                   CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 3, 10.00, '2026-05-20', 'Kecamatan Mandalajati, Kota Bandung',   'JUAL',    2, 'PROSES',  'Permintaan cabai dari pedagang eceran',                            CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

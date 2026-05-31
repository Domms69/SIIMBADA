package com.simbadapangan.config;

import com.simbadapangan.model.entity.*;
import com.simbadapangan.model.enums.*;
import com.simbadapangan.repository.*;
import com.simbadapangan.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * DataInitializer - DISABLED: seeding now handled by data.sql
 * To re-enable, uncomment @Component and restore seed methods.
 */
// @Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final KomoditasRepository komoditasRepository;
    private final KelompokTaniRepository kelompokTaniRepository;
    private final PetaniRepository petaniRepository;
    private final StokPanganRepository stokPanganRepository;
    private final DistribusiRepository distribusiRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        seedDefaultUsers();
        seedKomoditas();
        seedKelompokTani();
        seedPetani();
        seedStokPangan();
        seedDistribusi();
        log.info("=== SEEDING COMPLETED ===");
    }

    private void seedDefaultUsers() {
        if (!userService.existsByUsername("admin")) {
            userService.createUser("admin", "admin123", Role.ADMIN, "Administrator");
            log.info("Default user created: admin (ADMIN)");
        }
        if (!userService.existsByUsername("petugas")) {
            userService.createUser("petugas", "petugas123", Role.PETUGAS, "Petugas Lapangan");
            log.info("Default user created: petugas (PETUGAS)");
        }

    }

    private void seedKomoditas() {
        if (komoditasRepository.count() > 0) {
            log.info("Komoditas data already exists, skipping seed");
            return;
        }
        log.info("Seeding Komoditas data...");

        String[][] data = {
            {"Beras Premium", "BRG001", "Ton", "BERAS", "15000", "Beras premium kualitas tinggi"},
            {"Beras Medium", "BRM001", "Ton", "BERAS", "12000", "Beras medium kualitas standar"},
            {"Jagung", "JAG001", "Ton", "PALAWIJA", "8000", "Jagung pipil kering"},
            {"Kedelai", "KDL001", "Ton", "PALAWIJA", "12000", "Kedelai lokal"},
            {"Cabai Merah", "CBM001", "Kg", "HORTIKULTURA", "35000", "Cabai merah keriting"},
            {"Bawang Merah", "BGM001", "Kg", "HORTIKULTURA", "28000", "Bawang merah brebes"},
            {"Gula Pasir", "GLP001", "Kg", "LAINNYA", "14000", "Gula pasir rafinasi"},
            {"Minyak Goreng", "MGG001", "Liter", "LAINNYA", "16000", "Minyak goreng curah"}
        };

        for (String[] row : data) {
            Komoditas k = Komoditas.builder()
                .namaKomoditas(row[0])
                .kodeKomoditas(row[1])
                .satuan(row[2])
                .kategori(KategoriEnum.valueOf(row[3]))
                .hargaReferensi(new BigDecimal(row[4]))
                .deskripsi(row[5])
                .build();
            komoditasRepository.save(k);
            log.info("  Saved: {}", row[0]);
        }
        log.info("Seeded {} Komoditas", data.length);
    }

    private void seedKelompokTani() {
        if (kelompokTaniRepository.count() > 0) {
            log.info("KelompokTani data already exists, skipping seed");
            return;
        }
        log.info("Seeding KelompokTani data...");

        String[][] data = {
            {"Tani Makmur", "Ahmad Subagio", "Jl. Cisaranten Kidul, Arcamanik", "Cisaranten Kidul", "Arcamanik", "45"},
            {"Tani Sejahtera", "Siti Nurhayati", "Jl. Palasari, Cibiru", "Palasari", "Cibiru", "38"},
            {"Tani Jaya", "Dedi Kurniawan", "Jl. Cisurupan, Cibiru", "Cisurupan", "Cibiru", "52"},
            {"Tani Mandiri", "Eka Prasetyo", "Jl. Sukamiskin, Arcamanik", "Sukamiskin", "Arcamanik", "31"},
            {"Tani Bersatu", "Maya Lestari", "Jl. Cigending, Ujungberung", "Cigending", "Ujungberung", "27"}
        };

        for (String[] row : data) {
            KelompokTani kt = KelompokTani.builder()
                .namaKelompok(row[0])
                .namaKetua(row[1])
                .alamat(row[2])
                .desa(row[3])
                .kecamatan(row[4])
                .jumlahAnggota(Integer.parseInt(row[5]))
                .build();
            kelompokTaniRepository.save(kt);
            log.info("  Saved: {}", row[0]);
        }
        log.info("Seeded {} KelompokTani", data.length);
    }

    private void seedPetani() {
        if (petaniRepository.count() > 0) {
            log.info("Petani data already exists, skipping seed");
            return;
        }
        log.info("Seeding Petani data...");

        var kelompokList = kelompokTaniRepository.findAll();
        if (kelompokList.isEmpty()) {
            log.warn("Cannot seed Petani: no KelompokTani found");
            return;
        }

        // Map kelompok names to entities
        Map<String, KelompokTani> kelompokMap = new HashMap<>();
        for (KelompokTani kt : kelompokList) {
            kelompokMap.put(kt.getNamaKelompok(), kt);
        }

        Object[][] data = {
            {"3201010101010001", "Ahmad Subagio", "Tani Makmur", new BigDecimal("2.50"), "081234567890", "Jl. Cisaranten Kidul, Arcamanik, Bandung"},
            {"3201010101010002", "Siti Nurhayati", "Tani Sejahtera", new BigDecimal("1.75"), "081323456789", "Jl. Palasari, Cibiru, Bandung"},
            {"3201010101010003", "Dedi Kurniawan", "Tani Jaya", new BigDecimal("3.20"), "082112345678", "Jl. Cisurupan, Cibiru, Bandung"},
            {"3201010101010004", "Eka Prasetyo", "Tani Mandiri", new BigDecimal("2.10"), "081287654321", "Jl. Sukamiskin, Arcamanik, Bandung"},
            {"3201010101010005", "Maya Lestari", "Tani Sejahtera", new BigDecimal("1.50"), "081365432109", "Jl. Cigending, Ujungberung, Bandung"},
            {"3201010101010006", "Agus Setiawan", "Tani Makmur", new BigDecimal("4.00"), "082211223344", "Jl. Pasir Impun, Mandalajati, Bandung"},
            {"3201010101010007", "Nani Suryani", "Tani Jaya", new BigDecimal("1.20"), "081299887766", "Jl. Cipadung, Cibiru, Bandung"},
            {"3201010101010008", "Budi Hartono", "Tani Mandiri", new BigDecimal("2.80"), "081344332211", "Jl. Sukamiskin Raya, Arcamanik, Bandung"}
        };

        for (Object[] row : data) {
            KelompokTani kt = kelompokMap.get(row[2]);
            if (kt == null) continue;

            Petani p = Petani.builder()
                .nik((String) row[0])
                .nama((String) row[1])
                .alamat((String) row[5])
                .noHp((String) row[4])
                .luasLahan((BigDecimal) row[3])
                .kelompokTani(kt)
                .build();
            petaniRepository.save(p);
            log.info("  Saved: {}", row[1]);
        }
        log.info("Seeded {} Petani", data.length);
    }

    private void seedStokPangan() {
        if (stokPanganRepository.count() > 0) {
            log.info("StokPangan data already exists, skipping seed");
            return;
        }
        log.info("Seeding StokPangan data...");

        var komoditasList = komoditasRepository.findAll();
        if (komoditasList.isEmpty()) {
            log.warn("Cannot seed StokPangan: no Komoditas found");
            return;
        }

        var admin = userRepository.findByUsername("admin").orElse(null);

        Map<String, Komoditas> komoditasMap = new HashMap<>();
        for (Komoditas k : komoditasList) {
            komoditasMap.put(k.getKodeKomoditas(), k);
        }

        Object[][] data = {
            {"BRG001", new BigDecimal("5200"), "Gudang Utama - Gedebage, Bandung", "2026-05-15", "Stok beras premium"},
            {"BRG001", new BigDecimal("1800"), "Gudang A - Cibiru, Bandung", "2026-05-15", "Stok beras premium cabang"},
            {"BRM001", new BigDecimal("1200"), "Gudang Utama - Gedebage, Bandung", "2026-05-14", "Stok beras medium"},
            {"JAG001", new BigDecimal("2150"), "Gudang B - Ujungberung, Bandung", "2026-05-15", "Stok jagung pipil"},
            {"KDL001", new BigDecimal("950"), "Gudang Utama - Gedebage, Bandung", "2026-05-13", "Stok kedelai lokal"},
            {"CBM001", new BigDecimal("350"), "Gudang C - Arcamanik, Bandung", "2026-05-15", "Stok cabai merah"},
            {"BGM001", new BigDecimal("280"), "Gudang C - Arcamanik, Bandung", "2026-05-14", "Stok bawang merah"},
            {"GLP001", new BigDecimal("800"), "Gudang A - Cibiru, Bandung", "2026-05-15", "Stok gula pasir"}
        };

        for (Object[] row : data) {
            Komoditas k = komoditasMap.get(row[0]);
            if (k == null) continue;

            StokPangan s = StokPangan.builder()
                .komoditas(k)
                .jumlahStok((BigDecimal) row[1])
                .lokasiGudang((String) row[2])
                .tanggalUpdate(LocalDate.parse((String) row[3]))
                .keterangan((String) row[4])
                .updatedBy(admin)
                .build();
            stokPanganRepository.save(s);
            log.info("  Saved: {} - {} {}", k.getNamaKomoditas(), row[1], k.getSatuan());
        }
        log.info("Seeded {} StokPangan", data.length);
    }

    private void seedDistribusi() {
        if (distribusiRepository.count() > 0) {
            log.info("Distribusi data already exists, skipping seed");
            return;
        }
        log.info("Seeding Distribusi data...");

        var komoditasList = komoditasRepository.findAll();
        if (komoditasList.isEmpty()) {
            log.warn("Cannot seed Distribusi: no Komoditas found");
            return;
        }

        var admin = userRepository.findByUsername("admin").orElse(null);
        var petugas = userRepository.findByUsername("petugas").orElse(null);

        Map<String, Komoditas> komoditasMap = new HashMap<>();
        for (Komoditas k : komoditasList) {
            komoditasMap.put(k.getKodeKomoditas(), k);
        }

        Object[][] data = {
            {"BRG001", new BigDecimal("5000"), "2024-05-20", "Kec. Gedebage, Kota Bandung", "BANTUAN", "SELESAI", "Bantuan pangan bulan Mei"},
            {"JAG001", new BigDecimal("2500"), "2024-05-19", "Kec. Cibiru, Kota Bandung", "JUAL", "SELESAI", "Penjualan jagung ke pedagang"},
            {"BRG001", new BigDecimal("1200"), "2024-05-18", "Kec. Arcamanik, Kota Bandung", "BANTUAN", "BATAL", "Dibatalkan karena kendala logistik"},
            {"KDL001", new BigDecimal("800"), "2024-05-17", "Kec. Ujungberung, Kota Bandung", "HIBAH", "SELESAI", "Hibah ke dinas sosial"},
            {"BRG001", new BigDecimal("3000"), "2024-05-16", "Kec. Mandalajati, Kota Bandung", "BANTUAN", "PROSES", "Dalam proses pengiriman"},
            {"GLP001", new BigDecimal("500"), "2024-05-15", "Kec. Cileunyi, Kab. Bandung", "JUAL", "PROSES", "Penjualan gula ke pasar"},
            {"CBM001", new BigDecimal("200"), "2024-05-14", "Kec. Rancasari, Kota Bandung", "BANTUAN", "PROSES", "Bantuan cabai untuk pasar rakyat"}
        };

        for (Object[] row : data) {
            Komoditas k = komoditasMap.get(row[0]);
            if (k == null) continue;

            Distribusi d = Distribusi.builder()
                .komoditas(k)
                .jumlah((BigDecimal) row[1])
                .tanggalDistribusi(LocalDate.parse((String) row[2]))
                .tujuan((String) row[3])
                .jenisDistribusi(JenisDistribusi.valueOf((String) row[4]))
                .status(StatusDistribusi.valueOf((String) row[5]))
                .petugas(petugas)
                .catatan((String) row[6])
                .build();
            distribusiRepository.save(d);
            log.info("  Saved: {} - {} {} ke {} [{}]", k.getNamaKomoditas(), row[1], k.getSatuan(), row[3], row[5]);
        }
        log.info("Seeded {} Distribusi", data.length);
    }
}

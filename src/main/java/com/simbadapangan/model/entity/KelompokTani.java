package com.simbadapangan.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity KelompokTani - Kelompok Tani
 * Sisi 'One' dari relasi One-to-Many dengan Petani
 */
@Entity
@Table(name = "kelompok_tani")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KelompokTani extends BaseEntity {

    @Column(name = "nama_kelompok", nullable = false, length = 100)
    private String namaKelompok;

    @Column(name = "nama_ketua", nullable = false, length = 100)
    private String namaKetua;

    @Column(name = "alamat", nullable = false, columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "desa", nullable = false, length = 100)
    private String desa;

    @Column(name = "kecamatan", nullable = false, length = 100)
    private String kecamatan;

    @Column(name = "jumlah_anggota")
    private Integer jumlahAnggota = 0;

    @OneToMany(mappedBy = "kelompokTani", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Petani> petaniList = new ArrayList<>();

    @OneToMany(mappedBy = "kelompokTani", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<KomoditasKelompokTani> komoditasKelompokTaniList = new ArrayList<>();

    public void addPetani(Petani petani) {
        if (petaniList == null) petaniList = new ArrayList<>();
        petaniList.add(petani);
        petani.setKelompokTani(this);
        this.jumlahAnggota = petaniList.size();
    }

    public void removePetani(Petani petani) {
        if (petaniList == null) return;
        petaniList.remove(petani);
        petani.setKelompokTani(null);
        this.jumlahAnggota = petaniList.size();
    }
}
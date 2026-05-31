package com.simbadapangan.model.entity;

import com.simbadapangan.model.enums.KategoriEnum;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity Komoditas - Central entity
 * Berelasi dengan StokPangan (One-to-Many), Distribusi (One-to-Many), 
 * dan KelompokTani (Many-to-Many via junction table)
 */
@Entity
@Table(name = "komoditas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Komoditas extends BaseEntity {

    @Column(name = "nama_komoditas", nullable = false, length = 100)
    private String namaKomoditas;

    @Column(name = "kode_komoditas", unique = true, nullable = false, length = 20)
    private String kodeKomoditas;

    @Column(name = "satuan", length = 20)
    private String satuan; // contoh: kg, ton, kwintal

    @Enumerated(EnumType.STRING)
    @Column(name = "kategori", nullable = false, length = 20)
    private KategoriEnum kategori;

    @Column(name = "harga_referensi", precision = 15, scale = 2)
    private BigDecimal hargaReferensi; // harga per satuan (Rp)

    @Column(name = "deskripsi", columnDefinition = "TEXT")
    private String deskripsi;

    // Relasi One-to-Many dengan StokPangan
    @OneToMany(mappedBy = "komoditas", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StokPangan> stokList = new ArrayList<>();

    // Relasi One-to-Many dengan Distribusi
    @OneToMany(mappedBy = "komoditas", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Distribusi> distribusiList = new ArrayList<>();

    // Relasi Many-to-Many dengan KelompokTani via junction table
    @OneToMany(mappedBy = "komoditas", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<KomoditasKelompokTani> komoditasKelompokTaniList = new ArrayList<>();

    /**
     * Method untuk menghitung total stok keseluruhan
     * @return BigDecimal total stok
     */
    public BigDecimal getStokTotal() {
        return stokList.stream()
                .map(StokPangan::getJumlahStok)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}

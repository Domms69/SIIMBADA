package com.simbadapangan.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Junction Table untuk relasi Many-to-Many antara Komoditas dan KelompokTani
 * Primary Key Composite: komoditas_id + kelompok_tani_id
 */
@Entity
@Table(name = "komoditas_kelompok_tani")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KomoditasKelompokTani {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "komoditas_id", nullable = false)
    private Komoditas komoditas;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kelompok_tani_id", nullable = false)
    private KelompokTani kelompokTani;

    @Column(name = "tahun_musim")
    private Integer tahunMusim; // tahun musim tanam

    @Column(name = "target_produksi", precision = 15, scale = 2)
    private BigDecimal targetProduksi; // dalam satuan komoditas

    @Column(name = "realisasi_produksi", precision = 15, scale = 2)
    private BigDecimal realisasiProduksi; // dalam satuan komoditas

}

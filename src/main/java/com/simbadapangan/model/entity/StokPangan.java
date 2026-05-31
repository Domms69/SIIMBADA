package com.simbadapangan.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity StokPangan - Mencatat stok per gudang per komoditas
 * Mewarisi BaseEntity
 */
@Entity
@Table(name = "stok_pangan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StokPangan extends BaseEntity {

    // Relasi Many-to-One dengan Komoditas
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "komoditas_id", nullable = false)
    private Komoditas komoditas;

    @Column(name = "jumlah_stok", precision = 15, scale = 2, nullable = false)
    private BigDecimal jumlahStok;

    @Column(name = "lokasi_gudang", nullable = false, length = 200)
    private String lokasiGudang;

    @Column(name = "tanggal_update", nullable = false)
    private LocalDate tanggalUpdate;

    @Column(name = "keterangan", columnDefinition = "TEXT")
    private String keterangan;

    // Relasi Many-to-One dengan User (petugas yang mengupdate)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

}

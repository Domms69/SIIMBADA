package com.simbadapangan.model.entity;

import com.simbadapangan.model.enums.JenisDistribusi;
import com.simbadapangan.model.enums.StatusDistribusi;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity Distribusi - Mencatat transaksi distribusi pangan
 * Menerapkan Polymorphism dengan method konfirmasi() dan batalkan()
 */
@Entity
@Table(name = "distribusi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Distribusi extends BaseEntity {

    // Relasi Many-to-One dengan Komoditas
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "komoditas_id", nullable = false)
    private Komoditas komoditas;

    @Column(name = "jumlah", precision = 15, scale = 2, nullable = false)
    private BigDecimal jumlah;

    @Column(name = "tanggal_distribusi", nullable = false)
    private LocalDate tanggalDistribusi;

    @Column(name = "tujuan", nullable = false, length = 200)
    private String tujuan; // desa/kecamatan/instansi

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis_distribusi", nullable = false, length = 20)
    private JenisDistribusi jenisDistribusi;

    // Relasi Many-to-One dengan User (petugas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "petugas_id")
    private User petugas;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusDistribusi status = StatusDistribusi.PROSES;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    // Polymorphism - Runtime behavior change
    public void konfirmasi() {
        this.status = StatusDistribusi.SELESAI;
    }

    public void batalkan(String alasan) {
        this.status = StatusDistribusi.BATAL;
        if (alasan != null && !alasan.isEmpty()) {
            this.catatan = "Dibatalkan: " + alasan;
        }
    }

}

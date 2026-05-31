package com.simbadapangan.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity Petani
 * Sisi 'Many' dari relasi One-to-Many dengan KelompokTani
 */
@Entity
@Table(name = "petani")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Petani extends BaseEntity {

    @Column(name = "nik", unique = true, nullable = false, length = 16)
    private String nik;

    @Column(name = "nama", nullable = false, length = 100)
    private String nama;

    @Column(name = "alamat", nullable = false, columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "no_hp", length = 15)
    private String noHp;

    @Column(name = "luas_lahan", precision = 10, scale = 2)
    private BigDecimal luasLahan; // dalam hektar

    // Relasi Many-to-One dengan KelompokTani
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kelompok_tani_id", nullable = false)
    private KelompokTani kelompokTani;

}

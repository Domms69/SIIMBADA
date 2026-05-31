package com.simbadapangan.dto;

import com.simbadapangan.model.enums.KategoriEnum;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class KomoditasResponse {

    private Long id;
    private String namaKomoditas;
    private String kodeKomoditas;
    private String satuan;
    private KategoriEnum kategori;
    private BigDecimal hargaReferensi;
    private String deskripsi;
    private BigDecimal totalStok;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}

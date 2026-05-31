package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class StokPanganResponse {

    private Long id;
    private Long komoditasId;
    private String namaKomoditas;
    private BigDecimal jumlahStok;
    private String lokasiGudang;
    private LocalDate tanggalUpdate;
    private String keterangan;
    private String updatedBy;
    private LocalDateTime createdAt;

}

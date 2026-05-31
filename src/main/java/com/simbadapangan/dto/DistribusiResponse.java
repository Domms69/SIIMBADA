package com.simbadapangan.dto;

import com.simbadapangan.model.enums.JenisDistribusi;
import com.simbadapangan.model.enums.StatusDistribusi;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class DistribusiResponse {

    private Long id;
    private Long komoditasId;
    private String namaKomoditas;
    private BigDecimal jumlah;
    private LocalDate tanggalDistribusi;
    private String tujuan;
    private JenisDistribusi jenisDistribusi;
    private Long petugasId;
    private String namaPetugas;
    private StatusDistribusi status;
    private String catatan;
    private LocalDateTime createdAt;

}

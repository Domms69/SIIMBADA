package com.simbadapangan.dto;

import com.simbadapangan.model.enums.JenisDistribusi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DistribusiRequest {

    @NotNull(message = "Komoditas ID wajib diisi")
    private Long komoditasId;

    @NotNull(message = "Jumlah wajib diisi")
    private BigDecimal jumlah;

    @NotNull(message = "Tanggal distribusi wajib diisi")
    private LocalDate tanggalDistribusi;

    @NotBlank(message = "Tujuan wajib diisi")
    private String tujuan;

    @NotNull(message = "Jenis distribusi wajib diisi")
    private JenisDistribusi jenisDistribusi;

    private Long petugasId;

    private String catatan;

}

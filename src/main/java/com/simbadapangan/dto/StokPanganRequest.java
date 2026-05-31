package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class StokPanganRequest {

    @NotNull(message = "Komoditas ID wajib diisi")
    private Long komoditasId;

    @NotNull(message = "Jumlah stok wajib diisi")
    private BigDecimal jumlahStok;

    @NotBlank(message = "Lokasi gudang wajib diisi")
    private String lokasiGudang;

    @NotNull(message = "Tanggal update wajib diisi")
    private LocalDate tanggalUpdate;

    private String keterangan;

    private Long updatedBy;

}

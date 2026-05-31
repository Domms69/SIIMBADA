package com.simbadapangan.dto;

import com.simbadapangan.model.enums.KategoriEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class KomoditasRequest {

    @NotBlank(message = "Nama komoditas wajib diisi")
    private String namaKomoditas;

    @NotBlank(message = "Kode komoditas wajib diisi")
    private String kodeKomoditas;

    private String satuan;

    @NotNull(message = "Kategori wajib diisi")
    private KategoriEnum kategori;

    private BigDecimal hargaReferensi;

    private String deskripsi;

}

package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PetaniRequest {

    @NotBlank(message = "NIK wajib diisi")
    @Size(min = 16, max = 16, message = "NIK harus 16 karakter")
    private String nik;

    @NotBlank(message = "Nama wajib diisi")
    private String nama;

    @NotBlank(message = "Alamat wajib diisi")
    private String alamat;

    private String noHp;

    private BigDecimal luasLahan;

    @NotNull(message = "Kelompok Tani ID wajib diisi")
    private Long kelompokTaniId;

}

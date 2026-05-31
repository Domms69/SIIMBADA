package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KelompokTaniRequest {

    @NotBlank(message = "Nama kelompok wajib diisi")
    private String namaKelompok;

    @NotBlank(message = "Nama ketua wajib diisi")
    private String namaKetua;

    @NotBlank(message = "Alamat wajib diisi")
    private String alamat;

    @NotBlank(message = "Desa wajib diisi")
    private String desa;

    @NotBlank(message = "Kecamatan wajib diisi")
    private String kecamatan;

    private Integer jumlahAnggota;

}
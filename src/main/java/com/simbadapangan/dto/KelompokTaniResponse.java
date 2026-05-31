package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class KelompokTaniResponse {

    private Long id;
    private String namaKelompok;
    private String namaKetua;
    private String alamat;
    private String desa;
    private String kecamatan;
    private Integer jumlahAnggota;
    private List<PetaniResponse> daftarPetani;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}

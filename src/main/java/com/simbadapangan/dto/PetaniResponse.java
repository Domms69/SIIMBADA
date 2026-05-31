package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PetaniResponse {

    private Long id;
    private String nik;
    private String nama;
    private String alamat;
    private String noHp;
    private BigDecimal luasLahan;
    private Long kelompokTaniId;
    private String namaKelompokTani;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}

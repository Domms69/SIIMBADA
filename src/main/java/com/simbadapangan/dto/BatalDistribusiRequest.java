package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BatalDistribusiRequest {

    @NotBlank(message = "Alasan pembatalan wajib diisi")
    private String alasanBatal;

}

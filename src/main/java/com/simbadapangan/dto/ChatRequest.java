package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatRequest {

    @NotBlank(message = "Pesan tidak boleh kosong")
    @Size(max = 1000, message = "Pesan maksimal 1000 karakter")
    private String message;
}

package com.simbadapangan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Nama lengkap wajib diisi")
    @Size(min = 3, max = 100, message = "Nama lengkap harus 3-100 karakter")
    private String namaLengkap;

    @NotBlank(message = "Username wajib diisi")
    @Size(min = 3, max = 50, message = "Username harus 3-50 karakter")
    private String username;

    @NotBlank(message = "Password wajib diisi")
    @Size(min = 6, max = 100, message = "Password harus 6-100 karakter")
    private String password;
}

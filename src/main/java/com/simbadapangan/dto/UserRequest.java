package com.simbadapangan.dto;

import com.simbadapangan.model.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    @NotBlank(message = "Username wajib diisi")
    private String username;

    private String password;

    @NotNull(message = "Role wajib diisi")
    private Role role;

    @NotBlank(message = "Nama lengkap wajib diisi")
    private String namaLengkap;
}

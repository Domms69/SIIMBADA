package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Home Controller - Info API
 */
@RestController
public class HomeController {

    /**
     * Endpoint informasi API: GET /api
     * Root website dilayani oleh file static index.html
     */
    @GetMapping("/api")
    public ResponseEntity<ApiResponse<Map<String, Object>>> home() {
        Map<String, Object> info = Map.of(
            "application", "SIMBADA PANGAN",
            "version", "1.0.0",
            "description", "Sistem Informasi Manajemen Basis Data Pangan",
            "endpoints", Map.of(
                "auth", "/api/v1/auth/login",
                "komoditas", "/api/v1/komoditas",
                "petani", "/api/v1/petani",
                "kelompok_tani", "/api/v1/kelompok-tani",
                "stok_pangan", "/api/v1/stok",
                "distribusi", "/api/v1/distribusi"
            ),
            "h2_console", "/h2-console (JDBC URL: jdbc:h2:mem:simbada_pangan, User: sa)"
        );

        return ResponseEntity.ok(ApiResponse.success("SIMBADA PANGAN API", info));
    }
}

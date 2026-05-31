package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.KelompokTaniRequest;
import com.simbadapangan.dto.KelompokTaniResponse;
import com.simbadapangan.service.KelompokTaniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Kelompok Tani Controller - Endpoint CRUD Kelompok Tani
 * Base URL: /api/v1/kelompok-tani
 * 
 * Role Access:
 * - READ: ADMIN
 * - CREATE/DELETE: ADMIN only
 */
@RestController
@RequestMapping("/api/v1/kelompok-tani")
@RequiredArgsConstructor
public class KelompokTaniController {

    private final KelompokTaniService kelompokTaniService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KelompokTaniResponse>>> getAllKelompokTani(
            @RequestParam(required = false) String desa,
            @RequestParam(required = false) String kecamatan) {
        
        List<KelompokTaniResponse> kelompokList;
        
        if (desa != null && kecamatan != null) {
            kelompokList = kelompokTaniService.findByDesa(desa);
        } else if (desa != null) {
            kelompokList = kelompokTaniService.findByDesa(desa);
        } else if (kecamatan != null) {
            kelompokList = kelompokTaniService.findByKecamatan(kecamatan);
        } else {
            kelompokList = kelompokTaniService.findAll();
        }
        
        return ResponseEntity.ok(ApiResponse.success("Data kelompok tani berhasil diambil", kelompokList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelompokTaniResponse>> getKelompokTaniById(@PathVariable Long id) {
        KelompokTaniResponse kelompok = kelompokTaniService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Data kelompok tani berhasil diambil", kelompok));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelompokTaniResponse>> createKelompokTani(
            @Valid @RequestBody KelompokTaniRequest request) {
        KelompokTaniResponse created = kelompokTaniService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KelompokTaniResponse>> updateKelompokTani(
            @PathVariable Long id,
            @Valid @RequestBody KelompokTaniRequest request) {
        KelompokTaniResponse updated = kelompokTaniService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Data kelompok tani berhasil diperbarui", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteKelompokTani(@PathVariable Long id) {
        kelompokTaniService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Data kelompok tani berhasil dihapus", null));
    }

}

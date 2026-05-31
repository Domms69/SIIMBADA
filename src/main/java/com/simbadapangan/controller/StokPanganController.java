package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.StokPanganRequest;
import com.simbadapangan.dto.StokPanganResponse;
import com.simbadapangan.service.StokPanganService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Stok Pangan Controller - Endpoint CRUD Stok Pangan
 * Base URL: /api/v1/stok
 * 
 * Role Access:
 * - READ: ADMIN, PETUGAS
 * - CREATE/UPDATE: ADMIN, PETUGAS
 * - DELETE: ADMIN only
 */
@RestController
@RequestMapping("/api/v1/stok")
@RequiredArgsConstructor
public class StokPanganController {

    private final StokPanganService stokPanganService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StokPanganResponse>>> getAllStok(
            @RequestParam(required = false) Long komoditasId,
            @RequestParam(required = false) String lokasi) {
        
        List<StokPanganResponse> stokList;
        
        if (komoditasId != null) {
            stokList = stokPanganService.findByKomoditas(komoditasId);
        } else {
            stokList = stokPanganService.findAll();
        }
        
        return ResponseEntity.ok(ApiResponse.success("Data stok pangan berhasil diambil", stokList));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StokPanganResponse>> getStokById(@PathVariable Long id) {
        StokPanganResponse stok = stokPanganService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Data stok pangan berhasil diambil", stok));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<StokPanganResponse>> createStok(
            @Valid @RequestBody StokPanganRequest request) {
        StokPanganResponse created = stokPanganService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<StokPanganResponse>> updateStok(
            @PathVariable Long id,
            @Valid @RequestBody StokPanganRequest request) {
        StokPanganResponse updated = stokPanganService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Data stok pangan berhasil diperbarui", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStok(@PathVariable Long id) {
        stokPanganService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Data stok pangan berhasil dihapus", null));
    }

}

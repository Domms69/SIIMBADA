package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.BatalDistribusiRequest;
import com.simbadapangan.dto.DistribusiRequest;
import com.simbadapangan.dto.DistribusiResponse;
import com.simbadapangan.model.enums.StatusDistribusi;
import com.simbadapangan.service.DistribusiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Distribusi Controller - Endpoint CRUD Distribusi
 * Base URL: /api/v1/distribusi
 * 
 * Role Access:
 * - READ: ADMIN
 * - CREATE/UPDATE/DELETE: ADMIN only
 */
@RestController
@RequestMapping("/api/v1/distribusi")
@RequiredArgsConstructor
public class DistribusiController {

    private final DistribusiService distribusiService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DistribusiResponse>>> getAllDistribusi(
            @RequestParam(required = false) String status) {
        
        List<DistribusiResponse> distribusiList;
        
        if (status != null) {
            try {
                StatusDistribusi statusDist = StatusDistribusi.valueOf(status.toUpperCase());
                distribusiList = distribusiService.findByStatus(statusDist);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(ApiResponse.error(400, "Status tidak valid: " + status));
            }
        } else {
            distribusiList = distribusiService.findAll();
        }
        
        return ResponseEntity.ok(ApiResponse.success("Data distribusi berhasil diambil", distribusiList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DistribusiResponse>> getDistribusiById(@PathVariable Long id) {
        DistribusiResponse distribusi = distribusiService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Data distribusi berhasil diambil", distribusi));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DistribusiResponse>> createDistribusi(
            @Valid @RequestBody DistribusiRequest request) {
        DistribusiResponse created = distribusiService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DistribusiResponse>> updateDistribusi(
            @PathVariable Long id,
            @Valid @RequestBody DistribusiRequest request) {
        DistribusiResponse updated = distribusiService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Data distribusi berhasil diperbarui", updated));
    }

    @PatchMapping("/{id}/konfirmasi")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DistribusiResponse>> konfirmasiDistribusi(@PathVariable Long id) {
        DistribusiResponse konfirmasi = distribusiService.konfirmasi(id);
        return ResponseEntity.ok(ApiResponse.success("Distribusi berhasil dikonfirmasi", konfirmasi));
    }

    @PatchMapping("/{id}/batalkan")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DistribusiResponse>> batalkanDistribusi(
            @PathVariable Long id,
            @Valid @RequestBody BatalDistribusiRequest request) {
        DistribusiResponse batal = distribusiService.batalkan(id, request);
        return ResponseEntity.ok(ApiResponse.success("Distribusi berhasil dibatalkan", batal));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDistribusi(@PathVariable Long id) {
        distribusiService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Data distribusi berhasil dihapus", null));
    }

}

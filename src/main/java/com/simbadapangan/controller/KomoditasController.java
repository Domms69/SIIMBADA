package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.KomoditasRequest;
import com.simbadapangan.dto.KomoditasResponse;
import com.simbadapangan.model.enums.KategoriEnum;
import com.simbadapangan.service.KomoditasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Komoditas Controller - Endpoint CRUD Komoditas
 * Base URL: /api/v1/komoditas
 * 
 * Role Access:
 * - READ: ADMIN
 * - CREATE/UPDATE/DELETE: ADMIN only
 */
@RestController
@RequestMapping("/api/v1/komoditas")
@RequiredArgsConstructor
public class KomoditasController {

    private final KomoditasService komoditasService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<KomoditasResponse>>> getAllKomoditas(
            @RequestParam(required = false) KategoriEnum kategori) {
        
        List<KomoditasResponse> komoditasList;
        
        if (kategori != null) {
            komoditasList = komoditasService.findByKategori(kategori);
        } else {
            komoditasList = komoditasService.findAll();
        }
        
        return ResponseEntity.ok(ApiResponse.success("Data komoditas berhasil diambil", komoditasList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KomoditasResponse>> getKomoditasById(@PathVariable Long id) {
        KomoditasResponse komoditas = komoditasService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Data komoditas berhasil diambil", komoditas));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KomoditasResponse>> createKomoditas(
            @Valid @RequestBody KomoditasRequest request) {
        KomoditasResponse created = komoditasService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<KomoditasResponse>> updateKomoditas(
            @PathVariable Long id,
            @Valid @RequestBody KomoditasRequest request) {
        KomoditasResponse updated = komoditasService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Data komoditas berhasil diperbarui", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteKomoditas(@PathVariable Long id) {
        komoditasService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Data komoditas berhasil dihapus", null));
    }

}

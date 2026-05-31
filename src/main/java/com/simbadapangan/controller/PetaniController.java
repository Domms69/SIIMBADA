package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.PetaniRequest;
import com.simbadapangan.dto.PetaniResponse;
import com.simbadapangan.service.PetaniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Petani Controller - Endpoint CRUD Petani
 * Base URL: /api/v1/petani
 * 
 * Role Access:
 * - READ: ADMIN, PETUGAS
 * - CREATE/UPDATE: ADMIN, PETUGAS
 * - DELETE: ADMIN only
 */
@RestController
@RequestMapping("/api/v1/petani")
@RequiredArgsConstructor
public class PetaniController {

    private final PetaniService petaniService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PetaniResponse>>> getAllPetani() {
        List<PetaniResponse> petaniList = petaniService.findAll();
        return ResponseEntity.ok(ApiResponse.success("Data petani berhasil diambil", petaniList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PetaniResponse>> getPetaniById(@PathVariable Long id) {
        PetaniResponse petani = petaniService.findById(id);
        return ResponseEntity.ok(ApiResponse.success("Data petani berhasil diambil", petani));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<PetaniResponse>> createPetani(@Valid @RequestBody PetaniRequest request) {
        PetaniResponse created = petaniService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<PetaniResponse>> updatePetani(
            @PathVariable Long id,
            @Valid @RequestBody PetaniRequest request) {
        PetaniResponse updated = petaniService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Data petani berhasil diperbarui", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePetani(@PathVariable Long id) {
        petaniService.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Data petani berhasil dihapus", null));
    }

}

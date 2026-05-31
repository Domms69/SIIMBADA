package com.simbadapangan.controller;

import com.simbadapangan.dto.*;
import com.simbadapangan.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Global Search Controller - Search across all entities
 * Base URL: /api/v1/search
 */
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final PetaniService petaniService;
    private final KomoditasService komoditasService;
    private final KelompokTaniService kelompokTaniService;
    private final DistribusiService distribusiService;
    private final StokPanganService stokPanganService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<SearchResponse>> globalSearch(
            @RequestParam String q) {

        // Return empty if query is too short
        if (q == null || q.trim().length() < 2) {
            return ResponseEntity.ok(ApiResponse.success("Pencarian", buildEmptyResponse(q)));
        }

        String query = q.trim().toLowerCase();
        List<SearchResponse.SearchResultItem> results = new ArrayList<>();

        // Search Petani (by nama, nik)
        try {
            for (PetaniResponse p : petaniService.findAll()) {
                if (matches(query, p.getNama(), p.getNik())) {
                    results.add(SearchResponse.SearchResultItem.builder()
                            .type("petani")
                            .id(String.valueOf(p.getId()))
                            .title(p.getNama() != null ? p.getNama() : "-")
                            .subtitle("NIK: " + (p.getNik() != null ? p.getNik() : "-") +
                                    (p.getNamaKelompokTani() != null ? " | " + p.getNamaKelompokTani() : ""))
                            .link("/pages/petani.html")
                            .build());
                }
            }
        } catch (Exception e) { /* skip */ }

        // Search Komoditas (by nama, kode)
        try {
            for (KomoditasResponse k : komoditasService.findAll()) {
                if (matches(query, k.getNamaKomoditas(), k.getKodeKomoditas())) {
                    results.add(SearchResponse.SearchResultItem.builder()
                            .type("komoditas")
                            .id(String.valueOf(k.getId()))
                            .title(k.getNamaKomoditas() != null ? k.getNamaKomoditas() : "-")
                            .subtitle("Kode: " + (k.getKodeKomoditas() != null ? k.getKodeKomoditas() : "-") +
                                    " | Kategori: " + (k.getKategori() != null ? k.getKategori() : "-"))
                            .link("/pages/komoditas.html")
                            .build());
                }
            }
        } catch (Exception e) { /* skip */ }

        // Search Kelompok Tani (by nama, ketua, desa, kecamatan)
        try {
            for (KelompokTaniResponse kt : kelompokTaniService.findAll()) {
                if (matches(query, kt.getNamaKelompok(), kt.getNamaKetua(), kt.getDesa(), kt.getKecamatan())) {
                    results.add(SearchResponse.SearchResultItem.builder()
                            .type("kelompok-tani")
                            .id(String.valueOf(kt.getId()))
                            .title(kt.getNamaKelompok() != null ? kt.getNamaKelompok() : "-")
                            .subtitle("Ketua: " + (kt.getNamaKetua() != null ? kt.getNamaKetua() : "-") +
                                    " | " + (kt.getDesa() != null ? kt.getDesa() : "-") +
                                    ", " + (kt.getKecamatan() != null ? kt.getKecamatan() : "-"))
                            .link("/pages/kelompok-tani.html")
                            .build());
                }
            }
        } catch (Exception e) { /* skip */ }

        // Search Distribusi (by tujuan, namaKomoditas)
        try {
            for (DistribusiResponse d : distribusiService.findAll()) {
                if (matches(query, d.getTujuan(), d.getNamaKomoditas())) {
                    results.add(SearchResponse.SearchResultItem.builder()
                            .type("distribusi")
                            .id(String.valueOf(d.getId()))
                            .title("Distribusi ke " + (d.getTujuan() != null ? d.getTujuan() : "-"))
                            .subtitle(d.getNamaKomoditas() != null ? d.getNamaKomoditas() : "-" +
                                    " | " + (d.getJenisDistribusi() != null ? d.getJenisDistribusi() : "-") +
                                    " | " + (d.getStatus() != null ? d.getStatus() : "-"))
                            .link("/pages/distribusi.html")
                            .build());
                }
            }
        } catch (Exception e) { /* skip */ }

        // Search Stok (by namaKomoditas, lokasiGudang)
        try {
            for (StokPanganResponse s : stokPanganService.findAll()) {
                if (matches(query, s.getNamaKomoditas(), s.getLokasiGudang())) {
                    results.add(SearchResponse.SearchResultItem.builder()
                            .type("stok")
                            .id(String.valueOf(s.getId()))
                            .title("Stok " + (s.getNamaKomoditas() != null ? s.getNamaKomoditas() : "-"))
                            .subtitle(s.getLokasiGudang() != null ? s.getLokasiGudang() : "-" +
                                    " | Jumlah: " + (s.getJumlahStok() != null ? s.getJumlahStok() : "0") + " ton")
                            .link("/pages/stok.html")
                            .build());
                }
            }
        } catch (Exception e) { /* skip */ }

        // Limit to 20 results
        if (results.size() > 20) {
            results = results.subList(0, 20);
        }

        SearchResponse response = SearchResponse.builder()
                .query(q)
                .totalResults(results.size())
                .results(results)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Ditemukan " + results.size() + " hasil", response));
    }

    private boolean matches(String query, String... fields) {
        for (String field : fields) {
            if (field != null && field.toLowerCase().contains(query)) {
                return true;
            }
        }
        return false;
    }

    private SearchResponse buildEmptyResponse(String q) {
        return SearchResponse.builder()
                .query(q != null ? q : "")
                .totalResults(0)
                .results(new ArrayList<>())
                .build();
    }

}

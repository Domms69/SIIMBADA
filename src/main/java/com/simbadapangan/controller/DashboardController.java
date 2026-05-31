package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.DashboardResponse;
import com.simbadapangan.dto.DistribusiResponse;
import com.simbadapangan.dto.KomoditasResponse;
import com.simbadapangan.dto.StokPanganResponse;
import com.simbadapangan.model.enums.StatusDistribusi;
import com.simbadapangan.service.DistribusiService;
import com.simbadapangan.service.KomoditasService;
import com.simbadapangan.service.KelompokTaniService;
import com.simbadapangan.service.PetaniService;
import com.simbadapangan.service.StokPanganService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dashboard Controller - Returns dashboard stats and chart data from database
 * Base URL: /api/v1/dashboard
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PetaniService petaniService;
    private final KelompokTaniService kelompokTaniService;
    private final KomoditasService komoditasService;
    private final StokPanganService stokPanganService;
    private final DistribusiService distribusiService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {

        // --- Stats ---
        long totalPetani = 0;
        try { totalPetani = petaniService.findAll().size(); } catch (Exception ignored) {}

        long totalKelompok = 0;
        try { totalKelompok = kelompokTaniService.findAll().size(); } catch (Exception ignored) {}

        double totalStok = 0;
        try {
            List<StokPanganResponse> allStok = stokPanganService.findAll();
            totalStok = allStok.stream()
                    .mapToDouble(s -> s.getJumlahStok() != null ? s.getJumlahStok().doubleValue() : 0)
                    .sum();
        } catch (Exception ignored) {}

        long distribusiAktif = 0;
        try {
            List<DistribusiResponse> prosesList = distribusiService.findByStatus(StatusDistribusi.PROSES);
            distribusiAktif = prosesList.size();
        } catch (Exception ignored) {}

        DashboardResponse.Stats stats = DashboardResponse.Stats.builder()
                .totalPetani(totalPetani)
                .totalKelompokTani(totalKelompok)
                .totalStok(totalStok)
                .distribusiAktif(distribusiAktif)
                .build();

        // --- Stok Bar Chart: group stok by komoditas ---
        List<DashboardResponse.ChartDataset> stokChart = buildStokChart();

        // --- Distribusi Donut Chart: count by jenis ---
        List<DashboardResponse.ChartDataset> distribusiChart = buildDistribusiChart();

        // --- Recent Distribusi (last 5) ---
        List<DashboardResponse.DistribusiItem> recentDistribusi = buildRecentDistribusi();

        DashboardResponse response = DashboardResponse.builder()
                .stats(stats)
                .stokChart(stokChart)
                .distribusiChart(distribusiChart)
                .recentDistribusi(recentDistribusi)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Data dashboard berhasil diambil", response));
    }

    private List<DashboardResponse.ChartDataset> buildStokChart() {
        List<DashboardResponse.ChartDataset> datasets = new ArrayList<>();

        try {
            List<KomoditasResponse> komoditasList = komoditasService.findAll();
            List<StokPanganResponse> allStok = stokPanganService.findAll();

            // Group stok by komoditas
            Map<String, BigDecimal> stokByKomoditas = new LinkedHashMap<>();
            for (StokPanganResponse s : allStok) {
                String nama = s.getNamaKomoditas() != null ? s.getNamaKomoditas() : "Lainnya";
                BigDecimal existing = stokByKomoditas.getOrDefault(nama, BigDecimal.ZERO);
                stokByKomoditas.put(nama, existing.add(s.getJumlahStok() != null ? s.getJumlahStok() : BigDecimal.ZERO));
            }

            List<String> labels = new ArrayList<>(stokByKomoditas.keySet());
            List<Double> data = stokByKomoditas.values().stream()
                    .map(BigDecimal::doubleValue)
                    .collect(Collectors.toList());

            if (!labels.isEmpty()) {
                datasets.add(DashboardResponse.ChartDataset.builder()
                        .label("Stok per Komoditas (ton)")
                        .labels(labels)
                        .data(data)
                        .build());
            }
        } catch (Exception ignored) {}

        return datasets;
    }

    private List<DashboardResponse.ChartDataset> buildDistribusiChart() {
        List<DashboardResponse.ChartDataset> datasets = new ArrayList<>();

        try {
            List<DistribusiResponse> allDistribusi = distribusiService.findAll();

            // Count by jenis
            Map<String, Long> countByJenis = new LinkedHashMap<>();
            for (DistribusiResponse d : allDistribusi) {
                String jenis = d.getJenisDistribusi() != null ? d.getJenisDistribusi().name() : "Lainnya";
                countByJenis.put(jenis, countByJenis.getOrDefault(jenis, 0L) + 1);
            }

            List<String> labels = new ArrayList<>(countByJenis.keySet());
            List<Double> data = countByJenis.values().stream()
                    .map(Long::doubleValue)
                    .collect(Collectors.toList());

            if (!labels.isEmpty()) {
                datasets.add(DashboardResponse.ChartDataset.builder()
                        .label("Distribusi by Jenis")
                        .labels(labels)
                        .data(data)
                        .build());
            }
        } catch (Exception ignored) {}

        return datasets;
    }

    private List<DashboardResponse.DistribusiItem> buildRecentDistribusi() {
        List<DashboardResponse.DistribusiItem> items = new ArrayList<>();

        try {
            List<DistribusiResponse> allDistribusi = distribusiService.findAll();

            // Sort by tanggal descending, take 5
            List<DistribusiResponse> sorted = allDistribusi.stream()
                    .sorted(Comparator.comparing(
                            d -> d.getTanggalDistribusi() != null ? d.getTanggalDistribusi() : LocalDate.MIN,
                            Comparator.reverseOrder()))
                    .limit(5)
                    .collect(Collectors.toList());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

            for (DistribusiResponse d : sorted) {
                items.add(DashboardResponse.DistribusiItem.builder()
                        .id(d.getId())
                        .komoditas(d.getNamaKomoditas() != null ? d.getNamaKomoditas() : "-")
                        .jumlah(d.getJumlah() != null ? d.getJumlah().doubleValue() : 0)
                        .tujuan(d.getTujuan() != null ? d.getTujuan() : "-")
                        .status(d.getStatus() != null ? d.getStatus().name() : "-")
                        .tanggal(d.getTanggalDistribusi() != null ? d.getTanggalDistribusi().format(formatter) : "-")
                        .build());
            }
        } catch (Exception ignored) {}

        return items;
    }

}

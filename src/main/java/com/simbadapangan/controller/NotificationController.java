package com.simbadapangan.controller;

import com.simbadapangan.dto.ApiResponse;
import com.simbadapangan.dto.DistribusiResponse;
import com.simbadapangan.dto.NotificationResponse;
import com.simbadapangan.dto.StokPanganResponse;
import com.simbadapangan.model.enums.StatusDistribusi;
import com.simbadapangan.service.DistribusiService;
import com.simbadapangan.service.StokPanganService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Notification Controller - Derives notifications from existing data
 * Base URL: /api/v1/notifications
 *
 * Notifications are generated from:
 * - Distribusi with status PROSES (pending distributions)
 * - Stok with jumlahStok < 1000 (low stock alerts)
 * - Distribusi with status SELESAI within last 7 days (recent completions)
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final DistribusiService distribusiService;
    private final StokPanganService stokPanganService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @RequestParam(required = false, defaultValue = "10") int limit) {

        List<NotificationResponse> notifications = new ArrayList<>();
        AtomicLong idCounter = new AtomicLong(1);

        // 1. Distribusi PROSES - pending distributions
        try {
            List<DistribusiResponse> prosesList = distribusiService.findByStatus(StatusDistribusi.PROSES);
            for (DistribusiResponse d : prosesList) {
                notifications.add(NotificationResponse.builder()
                        .id(idCounter.getAndIncrement())
                        .type("DISTRIBUSI_PROSES")
                        .title("Distribusi Sedang Diproses")
                        .message(String.format("Distribusi %s sebanyak %s kg ke %s sedang dalam proses.",
                                d.getNamaKomoditas() != null ? d.getNamaKomoditas() : "Komoditas",
                                formatNumber(d.getJumlah()),
                                d.getTujuan() != null ? d.getTujuan() : "-"))
                        .timestamp(formatDate(d.getTanggalDistribusi()))
                        .read(false)
                        .link("/pages/distribusi.html")
                        .build());
            }
        } catch (Exception e) {
            // Silently skip if distribusi service fails
        }

        // 2. Stok rendah - low stock alerts (jumlahStok < 1000)
        try {
            List<StokPanganResponse> allStok = stokPanganService.findAll();
            BigDecimal threshold = new BigDecimal("1000");
            for (StokPanganResponse s : allStok) {
                if (s.getJumlahStok() != null && s.getJumlahStok().compareTo(threshold) < 0) {
                    notifications.add(NotificationResponse.builder()
                            .id(idCounter.getAndIncrement())
                            .type("STOK_RENDAH")
                            .title("Stok Menipis")
                            .message(String.format("Stok %s di %s tersisa %s ton.",
                                    s.getNamaKomoditas() != null ? s.getNamaKomoditas() : "Komoditas",
                                    s.getLokasiGudang() != null ? s.getLokasiGudang() : "-",
                                    formatNumber(s.getJumlahStok())))
                            .timestamp(formatDate(s.getTanggalUpdate()))
                            .read(false)
                            .link("/pages/stok.html")
                            .build());
                }
            }
        } catch (Exception e) {
            // Silently skip if stok service fails
        }

        // 3. Distribusi SELESAI recently (within last 7 days)
        try {
            List<DistribusiResponse> selesaiList = distribusiService.findByStatus(StatusDistribusi.SELESAI);
            LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
            for (DistribusiResponse d : selesaiList) {
                if (d.getTanggalDistribusi() != null && !d.getTanggalDistribusi().isBefore(sevenDaysAgo)) {
                    notifications.add(NotificationResponse.builder()
                            .id(idCounter.getAndIncrement())
                            .type("DISTRIBUSI_SELESAI")
                            .title("Distribusi Selesai")
                            .message(String.format("Distribusi %s sebanyak %s kg ke %s telah selesai.",
                                    d.getNamaKomoditas() != null ? d.getNamaKomoditas() : "Komoditas",
                                    formatNumber(d.getJumlah()),
                                    d.getTujuan() != null ? d.getTujuan() : "-"))
                            .timestamp(formatDate(d.getTanggalDistribusi()))
                            .read(false)
                            .link("/pages/distribusi.html")
                            .build());
                }
            }
        } catch (Exception e) {
            // Silently skip
        }

        // Sort by timestamp descending (newest first) - simple string sort works for ISO dates
        notifications.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));

        // Limit results
        if (notifications.size() > limit) {
            notifications = notifications.subList(0, limit);
        }

        return ResponseEntity.ok(ApiResponse.success("Notifikasi berhasil diambil", notifications));
    }

    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<Integer>> getNotificationCount() {
        int count = 0;

        try {
            count += distribusiService.findByStatus(StatusDistribusi.PROSES).size();
        } catch (Exception e) {
            // Silently skip
        }

        try {
            BigDecimal threshold = new BigDecimal("1000");
            for (StokPanganResponse s : stokPanganService.findAll()) {
                if (s.getJumlahStok() != null && s.getJumlahStok().compareTo(threshold) < 0) {
                    count++;
                }
            }
        } catch (Exception e) {
            // Silently skip
        }

        try {
            List<DistribusiResponse> selesaiList = distribusiService.findByStatus(StatusDistribusi.SELESAI);
            LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
            for (DistribusiResponse d : selesaiList) {
                if (d.getTanggalDistribusi() != null && !d.getTanggalDistribusi().isBefore(sevenDaysAgo)) {
                    count++;
                }
            }
        } catch (Exception e) {
            // Silently skip
        }

        return ResponseEntity.ok(ApiResponse.success("Jumlah notifikasi", count));
    }

    private String formatNumber(java.math.BigDecimal num) {
        if (num == null) return "0";
        return num.toPlainString();
    }

    private String formatDate(LocalDate date) {
        if (date == null) return "-";
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

}

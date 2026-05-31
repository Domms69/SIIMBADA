package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardResponse {

    private Stats stats;
    private List<ChartDataset> stokChart;
    private List<ChartDataset> distribusiChart;
    private List<DistribusiItem> recentDistribusi;

    @Data
    @Builder
    public static class Stats {
        private long totalPetani;
        private long totalKelompokTani;
        private double totalStok;
        private long distribusiAktif;
    }

    @Data
    @Builder
    public static class ChartDataset {
        private String label;
        private List<String> labels;    // x-axis labels
        private List<Double> data;      // y-axis values
    }

    @Data
    @Builder
    public static class DistribusiItem {
        private Long id;
        private String komoditas;
        private double jumlah;
        private String tujuan;
        private String status;
        private String tanggal;
    }

}

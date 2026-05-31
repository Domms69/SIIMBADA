package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchResponse {

    private String query;
    private int totalResults;
    private List<SearchResultItem> results;

    @Data
    @Builder
    public static class SearchResultItem {
        private String type;       // "petani", "komoditas", "kelompok-tani", "distribusi", "stok"
        private String id;
        private String title;
        private String subtitle;
        private String link;
    }

}

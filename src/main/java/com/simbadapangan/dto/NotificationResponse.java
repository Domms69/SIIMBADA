package com.simbadapangan.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationResponse {

    private Long id;
    private String type;       // "DISTRIBUSI_PROSES", "STOK_RENDAH", "DISTRIBUSI_SELESAI"
    private String title;
    private String message;
    private String timestamp;  // ISO format
    private boolean read;
    private String link;

}

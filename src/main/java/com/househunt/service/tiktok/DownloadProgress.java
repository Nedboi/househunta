package com.househunt.service.tiktok;

import lombok.Data;

@Data
public class DownloadProgress {
    private Integer percent;
    private String message;
    private Long downloadedBytes;
    private Long totalBytes;
    private String speed;
    private String eta;
}

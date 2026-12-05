package com.househunt.service.tiktok;

import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DownloadResult {

    private Long jobId;
    private DownloadJobStatus status;
    private String backend;
    private String targetUrl;
    private String targetUsername;
    private List<TiktokMediaFile> mediaFiles;
    private Integer totalFiles;
    private Integer completedFiles;
    private Integer progressPercent;
    private String progressMessage;
    private Long totalBytes;
    private String errorMessage;
    private String resultJson;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static DownloadResult inProgress(Long jobId, String targetUrl, String targetUsername) {
        return DownloadResult.builder()
                .jobId(jobId)
                .status(DownloadJobStatus.PROCESSING)
                .targetUrl(targetUrl)
                .targetUsername(targetUsername)
                .progressPercent(0)
                .progressMessage("Queued for download")
                .startedAt(LocalDateTime.now())
                .build();
    }
}

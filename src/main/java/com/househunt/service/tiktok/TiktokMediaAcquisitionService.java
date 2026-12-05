package com.househunt.service.tiktok;

import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.enums.tiktok.DownloadBackend;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * HouseHunta TikTok Media Acquisition Service.
 *
 * Provides a stable, replaceable interface for acquiring authorised TikTok media.
 * Downloader backends (yt-dlp, tt-dlp, rapidok) are invoked as external processes
 * behind this interface so any single tool can be swapped without changing callers.
 *
 * Only media where authorised may be downloaded. Callers are responsible for
 * establishing authorisation before invoking download operations.
 */
public interface TiktokMediaAcquisitionService {

    /**
     * Download a single TikTok video in the background.
     * Returns a job id the caller can poll via {@link #getDownloadStatus(Long)}.
     */
    Long downloadVideo(String url);

    /**
     * Download all videos from a TikTok profile in the background.
     */
    Long downloadProfile(String username);

    /**
     * Extract metadata for a TikTok URL without downloading media (synchronous).
     */
    DownloadResult extractMetadata(String url);

    /**
     * Download a TikTok photo carousel (image post) in the background.
     */
    Long downloadCarousel(String url);

    /**
     * Retrieve the thumbnail for a TikTok video without downloading the full video.
     */
    DownloadResult getThumbnail(String url);

    /**
     * Poll the status and progress of a download job.
     */
    DownloadResult getDownloadStatus(Long jobId);

    /**
     * List all media files belonging to a download job.
     */
    List<TiktokMediaFile> getMediaFiles(Long jobId);

    /**
     * List download jobs with optional status filter, paginated.
     */
    Page<TiktokMediaAcquisitionJob> listJobs(DownloadJobStatus status, Pageable pageable);

    /**
     * Retry a failed download job (resets status to PENDING).
     */
    void retryJob(Long jobId);

    /**
     * Cancel a pending or processing download job.
     */
    void cancelJob(Long jobId);

    /**
     * Record that a downloaded file has been authorised for use.
     */
    void authorizeMedia(Long fileId, boolean authorised);

    /**
     * Get the configured backend in use.
     */
    DownloadBackend getActiveBackend();

    /**
     * Map of backend name -> whether the backend binary is available on this host.
     */
    Map<String, Boolean> probeBackends();
}

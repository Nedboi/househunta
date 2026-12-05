package com.househunt.controller.tiktok;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.entity.tiktok.TiktokVideoProcessingJob;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import com.househunt.model.enums.tiktok.VideoProcessingJobStatus;
import com.househunt.service.tiktok.DownloadResult;
import com.househunt.service.tiktok.TiktokMediaAcquisitionService;
import com.househunt.service.tiktok.TiktokMediaStorage;
import com.househunt.service.tiktok.TiktokVideoProcessingService;
import com.househunt.repository.tiktok.TiktokVideoProcessingJobRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

@RestController
@RequestMapping("/api/tiktok")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "TikTok Media Acquisition", description = "Admin endpoints for authorised TikTok media download and discovery")
public class TiktokMediaAcquisitionController {

    private final TiktokMediaAcquisitionService downloadService;
    private final TiktokMediaStorage storage;
    private final TiktokVideoProcessingService videoProcessingService;
    private final TiktokVideoProcessingJobRepository videoProcessingJobRepository;

    @PostMapping("/download/video")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Download a TikTok video", description = "Queues a background download job for a single TikTok video URL")
    public ResponseEntity<ApiResponse<Map<String, Object>>> downloadVideo(@RequestParam String url) {
        Long jobId = downloadService.downloadVideo(url);
        return ResponseEntity.ok(ApiResponse.success("Video download queued",
                Map.of("jobId", jobId, "status", DownloadJobStatus.PENDING)));
    }

    @PostMapping("/download/profile")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Download a TikTok profile", description = "Queues a background download job for all videos from a TikTok profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> downloadProfile(@RequestParam String username) {
        Long jobId = downloadService.downloadProfile(username);
        return ResponseEntity.ok(ApiResponse.success("Profile download queued",
                Map.of("jobId", jobId, "status", DownloadJobStatus.PENDING)));
    }

    @PostMapping("/download/carousel")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Download a TikTok carousel", description = "Queues a background download job for a TikTok photo carousel URL")
    public ResponseEntity<ApiResponse<Map<String, Object>>> downloadCarousel(@RequestParam String url) {
        Long jobId = downloadService.downloadCarousel(url);
        return ResponseEntity.ok(ApiResponse.success("Carousel download queued",
                Map.of("jobId", jobId, "status", DownloadJobStatus.PENDING)));
    }

    @PostMapping("/metadata")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Extract TikTok metadata", description = "Synchronously extracts metadata for a TikTok URL without downloading media")
    public ResponseEntity<ApiResponse<DownloadResult>> extractMetadata(@RequestParam String url) {
        DownloadResult result = downloadService.extractMetadata(url);
        return ResponseEntity.ok(ApiResponse.success("Metadata extracted", result));
    }

    @PostMapping("/thumbnail")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get TikTok thumbnail", description = "Retrieves and stores the thumbnail for a TikTok video without downloading the full video")
    public ResponseEntity<ApiResponse<DownloadResult>> getThumbnail(@RequestParam String url) {
        DownloadResult result = downloadService.getThumbnail(url);
        return ResponseEntity.ok(ApiResponse.success("Thumbnail retrieved", result));
    }

    @GetMapping("/download/status/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get download status", description = "Polls the status and progress of a download job")
    public ResponseEntity<ApiResponse<DownloadResult>> getDownloadStatus(@PathVariable Long jobId) {
        DownloadResult result = downloadService.getDownloadStatus(jobId);
        return ResponseEntity.ok(ApiResponse.success("Download status", result));
    }

    @GetMapping("/download/jobs")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "List download jobs", description = "Lists download jobs, optionally filtered by status, paginated")
    public ResponseEntity<ApiResponse<Page<TiktokMediaAcquisitionJob>>> listJobs(
            @RequestParam(required = false) DownloadJobStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TiktokMediaAcquisitionJob> page = downloadService.listJobs(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Download jobs", page));
    }

    @GetMapping("/download/jobs/{jobId}/media")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get media files for a job", description = "Lists the media files produced by a download job")
    public ResponseEntity<ApiResponse<List<TiktokMediaFile>>> getMediaFiles(@PathVariable Long jobId) {
        List<TiktokMediaFile> files = downloadService.getMediaFiles(jobId);
        return ResponseEntity.ok(ApiResponse.success("Media files", files));
    }

    @PostMapping("/download/retry/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Retry a failed download job", description = "Resets a failed download job to PENDING for re-processing")
    public ResponseEntity<ApiResponse<Void>> retryJob(@PathVariable Long jobId) {
        downloadService.retryJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job retried"));
    }

    @PostMapping("/download/cancel/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Cancel a download job", description = "Cancels a pending or processing download job")
    public ResponseEntity<ApiResponse<Void>> cancelJob(@PathVariable Long jobId) {
        downloadService.cancelJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job cancelled"));
    }

    @PostMapping("/media/authorize/{fileId}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Authorise media file", description = "Marks a downloaded media file as authorised for use in property listings")
    public ResponseEntity<ApiResponse<Void>> authorizeMedia(@PathVariable Long fileId,
                                                            @RequestParam(defaultValue = "true") boolean authorised) {
        downloadService.authorizeMedia(fileId, authorised);
        return ResponseEntity.ok(ApiResponse.success("Media authorisation updated"));
    }

    @GetMapping("/download/backends")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Probe downloader backends", description = "Checks which downloader backends (yt-dlp, tt-dlp, rapidok) are available on this host")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> probeBackends() {
        Map<String, Boolean> backends = downloadService.probeBackends();
        return ResponseEntity.ok(ApiResponse.success("Backend availability", backends));
    }

    @GetMapping("/download/active-backend")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get active backend", description = "Returns the currently active downloader backend")
    public ResponseEntity<ApiResponse<String>> activeBackend() {
        return ResponseEntity.ok(ApiResponse.success("Active backend",
                downloadService.getActiveBackend().name()));
    }

    @GetMapping("/media/serve/{path:.+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Serve secure media file", description = "Serves a downloaded media file from secure storage (outside webroot)")
    public ResponseEntity<Resource> serveMedia(@PathVariable String path) {
        try {
            Path filePath = storage.toAbsolutePath(path);
            if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
                return ResponseEntity.notFound().build();
            }
            if (!filePath.normalize().startsWith(storage.getRootPath().normalize())) {
                return ResponseEntity.status(403).build();
            }
            Resource resource = new FileSystemResource(filePath);
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) contentType = "application/octet-stream";
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" +
                            filePath.getFileName().toString() + "\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("Failed to serve media {}", path, e);
            return ResponseEntity.status(500).build();
        }
    }
    /* ---------------------------------------------------------------- *
     *  AI Video Processing (Step 4)
     * ---------------------------------------------------------------- */

    @PostMapping("/video/process/{mediaFileId}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Process video with AI", description = "Queues an AI video processing job (frames, audio, transcription, vision, property extraction) for an authorised media file")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processVideo(@PathVariable Long mediaFileId) {
        Long jobId = videoProcessingService.processMedia(mediaFileId);
        return ResponseEntity.ok(ApiResponse.success("Video processing job queued",
                Map.of("jobId", jobId, "status", VideoProcessingJobStatus.PENDING)));
    }

    @GetMapping("/video/status/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get video processing status", description = "Polls the status and progress of an AI video processing job")
    public ResponseEntity<ApiResponse<TiktokVideoProcessingJob>> getVideoProcessingStatus(@PathVariable Long jobId) {
        TiktokVideoProcessingJob job = videoProcessingJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Video processing job not found: " + jobId));
        return ResponseEntity.ok(ApiResponse.success("Video processing status", job));
    }

    @GetMapping("/video/jobs")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "List video processing jobs", description = "Lists AI video processing jobs, optionally filtered by status")
    public ResponseEntity<ApiResponse<List<TiktokVideoProcessingJob>>> listVideoJobs(
            @RequestParam(required = false) VideoProcessingJobStatus status) {
        List<TiktokVideoProcessingJob> jobs = videoProcessingService.listJobs(status);
        return ResponseEntity.ok(ApiResponse.success("Video processing jobs", jobs));
    }

}



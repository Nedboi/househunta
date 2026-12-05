package com.househunt.service.tiktok;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.enums.tiktok.*;
import com.househunt.repository.tiktok.*;
import com.househunt.service.ai.security.AesEncryptionService;
import com.househunt.service.tiktok.backend.ExternalDownloaderBackend;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link TiktokMediaAcquisitionService}.
 *
 * Download jobs are created as PENDING records and processed asynchronously by
 * {@link DownloadQueueWorker}. Each job is handled by a pluggable
 * {@link ExternalDownloaderBackend} (yt-dlp by default). Downloaded media is
 * first written to a per-job staging directory, then moved to secure storage
 * outside the webroot. Duplicate downloads are prevented both by the backend
 * (--no-overwrites) and by checking existing media file records.
 *
 * All downloader credentials (cookies) are kept server-side and never exposed
 * to clients. Only media where authorised may be downloaded.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultTiktokMediaAcquisitionService implements TiktokMediaAcquisitionService {

    private final Map<String, ExternalDownloaderBackend> backends;
    private final TiktokMediaStorage storage;
    private final TiktokMediaAcquisitionJobRepository jobRepository;
    private final TiktokMediaFileRepository mediaFileRepository;
    private final ObjectMapper objectMapper;
    private final AesEncryptionService encryptionService;

    private ExternalDownloaderBackend activeBackend;

    @Override
    @Transactional
    public Long downloadVideo(String url) {
        String postId = extractPostId(url);
        TiktokMediaAcquisitionJob job = TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(resolveBackend(null))
                .targetUrl(url)
                .targetPostId(postId)
                .status(DownloadJobStatus.PENDING)
                .priority(10)
                .maxAttempts(3)
                .build();
        job = jobRepository.save(job);
        log.info("Created TikTok video download job {} for url {}", job.getId(), url);
        return job.getId();
    }

    @Override
    @Transactional
    public Long downloadProfile(String username) {
        TiktokMediaAcquisitionJob job = TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.PROFILE)
                .backend(resolveBackend(null))
                .targetUsername(username)
                .targetUrl("https://www.tiktok.com/@" + username)
                .status(DownloadJobStatus.PENDING)
                .priority(5)
                .maxAttempts(3)
                .build();
        job = jobRepository.save(job);
        log.info("Created TikTok profile download job {} for user {}", job.getId(), username);
        return job.getId();
    }

    @Override
    @Transactional
    public Long downloadCarousel(String url) {
        String postId = extractPostId(url);
        TiktokMediaAcquisitionJob job = TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.CAROUSEL)
                .backend(resolveBackend(null))
                .targetUrl(url)
                .targetPostId(postId)
                .status(DownloadJobStatus.PENDING)
                .priority(10)
                .maxAttempts(3)
                .build();
        job = jobRepository.save(job);
        log.info("Created TikTok carousel download job {} for url {}", job.getId(), url);
        return job.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadResult extractMetadata(String url) {
        ExternalDownloaderBackend backend = resolveActiveBackend();
        Map<String, Object> meta = backend.extractMetadata(url);
        return DownloadResult.builder()
                .status(DownloadJobStatus.COMPLETED)
                .backend(backend.displayName())
                .targetUrl(url)
                .progressPercent(100)
                .progressMessage("Metadata extracted")
                .resultJson(toJson(meta))
                .build();
    }
    @Override
    @Transactional
    public DownloadResult getThumbnail(String url) {
        ExternalDownloaderBackend backend = resolveActiveBackend();
        try {
            Path staging = storage.stagingDirFor(null);
            DownloadedFile file = backend.downloadThumbnail(url, staging.toFile());
            if (file == null || file.file() == null) {
                return DownloadResult.builder()
                        .status(DownloadJobStatus.FAILED)
                        .backend(backend.displayName())
                        .targetUrl(url)
                        .progressMessage("No thumbnail found")
                        .build();
            }
            Path secured = storage.secureStore(file.file().toPath(), null, file.postId(), 0);
            String relPath = storage.toRelativePath(secured);
            return DownloadResult.builder()
                    .status(DownloadJobStatus.COMPLETED)
                    .backend(backend.displayName())
                    .targetUrl(url)
                    .progressPercent(100)
                    .progressMessage("Thumbnail stored")
                    .mediaFiles(List.of(toMediaFile(null, relPath, file)))
                    .build();
        } catch (Exception e) {
            log.error("Thumbnail download failed for {}", url, e);
            return DownloadResult.builder()
                    .status(DownloadJobStatus.FAILED)
                    .backend(backend.displayName())
                    .targetUrl(url)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadResult getDownloadStatus(Long jobId) {
        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Download job not found: " + jobId));
        List<TiktokMediaFile> files = mediaFileRepository.findByDownloadJobIdOrderByIdAsc(jobId);

        return DownloadResult.builder()
                .jobId(job.getId())
                .status(job.getStatus())
                .backend(job.getBackend() == null ? null : job.getBackend().name())
                .targetUrl(job.getTargetUrl())
                .targetUsername(job.getTargetUsername())
                .mediaFiles(files)
                .totalFiles(job.getTotalFiles())
                .completedFiles(job.getCompletedFiles())
                .progressPercent(job.getProgressPercent())
                .progressMessage(job.getProgressMessage())
                .totalBytes(job.getTotalBytes())
                .errorMessage(job.getErrorMessage())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TiktokMediaFile> getMediaFiles(Long jobId) {
        return mediaFileRepository.findByDownloadJobIdOrderByIdAsc(jobId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TiktokMediaAcquisitionJob> listJobs(DownloadJobStatus status, Pageable pageable) {
        if (status == null) {
            return jobRepository.findAll(pageable);
        }
        return jobRepository.findByStatusOrderByPriorityDescCreatedAtAsc(status, pageable);
    }

    @Override
    @Transactional
    public void retryJob(Long jobId) {
        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Download job not found: " + jobId));
        if (job.getStatus() != DownloadJobStatus.FAILED) {
            throw new IllegalArgumentException("Only failed jobs can be retried");
        }
        job.setStatus(DownloadJobStatus.PENDING);
        job.setAttemptCount(0);
        job.setErrorMessage(null);
        job.setScheduledAt(LocalDateTime.now());
        jobRepository.save(job);
        log.info("Retried download job {}", jobId);
    }

    @Override
    @Transactional
    public void cancelJob(Long jobId) {
        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Download job not found: " + jobId));
        if (job.getStatus() == DownloadJobStatus.PENDING ||
            job.getStatus() == DownloadJobStatus.PROCESSING) {
            job.setStatus(DownloadJobStatus.CANCELLED);
            jobRepository.save(job);
            storage.cleanupStaging(jobId);
            log.info("Cancelled download job {}", jobId);
        }
    }

    @Override
    @Transactional
    public void authorizeMedia(Long fileId, boolean authorised) {
        TiktokMediaFile file = mediaFileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Media file not found: " + fileId));
        file.setAuthorizationVerified(authorised);
        mediaFileRepository.save(file);
        log.info("Media file {} authorizationVerified={}", fileId, authorised);
    }

    @Override
    public DownloadBackend getActiveBackend() {
        if (activeBackend == null) {
            activeBackend = resolveActiveBackend();
        }
        return activeBackend.backend();
    }

    @Override
    public Map<String, Boolean> probeBackends() {
        Map<String, Boolean> result = new LinkedHashMap<>();
        for (Map.Entry<String, ExternalDownloaderBackend> entry : backends.entrySet()) {
            result.put(entry.getKey(), entry.getValue().isAvailable());
        }
        return result;
    }

    /* ---------------------------------------------------------------- *
     *  Background job processing (called by DownloadQueueWorker)
     * ---------------------------------------------------------------- */

    @Async("taskExecutor")
    @Transactional
    public void processJob(TiktokMediaAcquisitionJob job) {
        DownloadJobStatus status = job.getStatus();
        if (status != DownloadJobStatus.PENDING) {
            return;
        }

        ExternalDownloaderBackend backend = resolveBackend(job.getBackend());
        if (!backend.isAvailable()) {
            markFailed(job, "Backend not available: " + backend.displayName());
            return;
        }

        job.setStatus(DownloadJobStatus.PROCESSING);
        job.setStartedAt(LocalDateTime.now());
        job.setBackend(backend.backend());
        jobRepository.save(job);

        try {
            Path staging = storage.stagingDirFor(job.getId());
            List<DownloadedFile> downloaded = backend.download(targetFor(job), staging.toFile(),
                    progress -> updateProgress(job, progress));

            List<TiktokMediaFile> mediaFiles = new ArrayList<>();
            int index = 0;
            for (DownloadedFile df : downloaded) {
                if (df.postId() != null) {
                    boolean exists = mediaFileRepository.findByPostId(df.postId()).stream()
                            .anyMatch(f -> !Boolean.TRUE.equals(f.getIsDuplicate()));
                    if (exists) {
                        log.info("Skipping duplicate media postId={}", df.postId());
                        continue;
                    }
                }

                Path secured = storage.secureStore(df.file().toPath(), job.getId(),
                        df.postId(), index++);
                String relPath = storage.toRelativePath(secured);

                TiktokMediaFile mediaFile = TiktokMediaFile.builder()
                        .downloadJob(job)
                        .postId(df.postId())
                        .mediaType(parseMediaType(df.mediaType()))
                        .originalUrl(df.originalUrl())
                        .cdnUrl(df.cdnUrl())
                        .storagePath(relPath)
                        .storageUrl("/api/tiktok/media/serve/" + relPath)
                        .fileSizeBytes(df.fileSizeBytes())
                        .mimeType(df.mimeType())
                        .durationSeconds(df.durationSeconds())
                        .width(df.width())
                        .height(df.height())
                        .description(df.description())
                        .uploader(df.uploader())
                        .uploaderId(df.uploaderId())
                        .uploadDate(df.uploadDate())
                        .viewCount(df.viewCount())
                        .likeCount(df.likeCount())
                        .commentCount(df.commentCount())
                        .isDuplicate(false)
                        .authorizationVerified(false)
                        .downloadedAt(LocalDateTime.now())
                        .build();
                mediaFiles.add(mediaFileRepository.save(mediaFile));
            }

            job.setTotalFiles(mediaFiles.size());
            job.setCompletedFiles(mediaFiles.size());
            job.setProgressPercent(100);
            job.setProgressMessage("Downloaded " + mediaFiles.size() + " file(s)");
            job.setStatus(DownloadJobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            jobRepository.save(job);

            storage.cleanupStaging(job.getId());
            log.info("Download job {} completed: {} files", job.getId(), mediaFiles.size());

        } catch (Exception e) {
            log.error("Download job {} failed: {}", job.getId(), e.getMessage(), e);
            markFailed(job, e.getMessage());
            storage.cleanupStaging(job.getId());
        }
    }

    /* ---------------------------------------------------------------- *
     *  Private helpers
     * ---------------------------------------------------------------- */

    private void markFailed(TiktokMediaAcquisitionJob job, String error) {
        job.setAttemptCount(job.getAttemptCount() == null ? 1 : job.getAttemptCount() + 1);
        if (job.getAttemptCount() >= job.getMaxAttempts()) {
            job.setStatus(DownloadJobStatus.FAILED);
            job.setCompletedAt(LocalDateTime.now());
        } else {
            job.setStatus(DownloadJobStatus.PENDING);
            job.setScheduledAt(LocalDateTime.now().plusMinutes(5 * job.getAttemptCount()));
        }
        job.setErrorMessage(error);
        jobRepository.save(job);
    }

    private void updateProgress(TiktokMediaAcquisitionJob job, DownloadProgress progress) {
        job.setProgressPercent(progress.getPercent());
        job.setProgressMessage(progress.getMessage());
        if (progress.getTotalBytes() != null) {
            job.setTotalBytes(progress.getTotalBytes());
        }
        jobRepository.save(job);
    }

    private ExternalDownloaderBackend resolveActiveBackend() {
        if (activeBackend != null) return activeBackend;
        ExternalDownloaderBackend yt = backends.get("ytDlpBackend");
        if (yt != null && yt.isAvailable()) {
            activeBackend = yt;
            return yt;
        }
        for (ExternalDownloaderBackend b : backends.values()) {
            if (b.isAvailable()) {
                activeBackend = b;
                return b;
            }
        }
        throw new IllegalStateException("No TikTok downloader backend is available");
    }

    private ExternalDownloaderBackend resolveBackend(DownloadBackend preferred) {
        if (preferred != null) {
            String beanName = switch (preferred) {
                case YT_DLP -> "ytDlpBackend";
                case TT_DLP -> "ttDlpBackend";
                case RAPIDOK -> "rapidokBackend";
            };
            ExternalDownloaderBackend b = backends.get(beanName);
            if (b != null && b.isAvailable()) return b;
        }
        return resolveActiveBackend();
    }

    private String targetFor(TiktokMediaAcquisitionJob job) {
        if (job.getJobType() == DownloadJobType.PROFILE) {
            return job.getTargetUsername();
        }
        return job.getTargetUrl();
    }

    private String extractPostId(String url) {
        if (url == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("/video/(\\d{9,})").matcher(url);
        if (m.find()) return m.group(1);
        m = java.util.regex.Pattern.compile("/(\\d{9,})").matcher(url);
        if (m.find()) return m.group(1);
        return null;
    }

    private MediaType parseMediaType(String type) {
        if (type == null) return MediaType.VIDEO;
        try {
            return MediaType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return MediaType.VIDEO;
        }
    }

    private TiktokMediaFile toMediaFile(Long jobId, String relPath, DownloadedFile file) {
        TiktokMediaFile mf = new TiktokMediaFile();
        mf.setStoragePath(relPath);
        mf.setPostId(file.postId());
        mf.setMediaType(parseMediaType(file.mediaType()));
        mf.setMimeType(file.mimeType());
        mf.setFileSizeBytes(file.fileSizeBytes());
        mf.setDescription(file.description());
        mf.setAuthorizationVerified(false);
        return mf;
    }

    private String toJson(Object o) {
        try { return objectMapper.writeValueAsString(o); } catch (Exception e) { return "{}"; }
    }
}


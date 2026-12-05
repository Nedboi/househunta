package com.househunt.service.tiktok;

import com.househunt.model.entity.tiktok.TiktokVideoProcessingJob;
import com.househunt.model.enums.tiktok.VideoProcessingJobStatus;
import com.househunt.repository.tiktok.TiktokVideoProcessingJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Background queue worker for TikTok video AI processing jobs.
 *
 * Polls for PENDING video processing jobs and dispatches them to
 * {@link TiktokVideoProcessingService#processJob}. Mirrors the pattern used
 * by {@code DownloadQueueWorker} and {@code AiOrchestrator.processPendingJobs}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VideoProcessingWorker {

    private static final int BATCH_SIZE = 3;

    private final TiktokVideoProcessingJobRepository jobRepository;
    private final TiktokVideoProcessingService processingService;

    /**
     * Run every 10 seconds to pick up pending video processing jobs.
     */
    @Scheduled(fixedDelay = 10000)
    public void processPendingVideoJobs() {
        Pageable pageable = PageRequest.of(0, BATCH_SIZE);
        List<TiktokVideoProcessingJob> jobs = jobRepository.findPendingJobsForProcessing(
                VideoProcessingJobStatus.PENDING, LocalDateTime.now(), pageable);

        for (TiktokVideoProcessingJob job : jobs) {
            try {
                processingService.processJob(job);
            } catch (Exception e) {
                log.error("Failed to dispatch video processing job {}: {}", job.getId(), e.getMessage(), e);
            }
        }
    }
}

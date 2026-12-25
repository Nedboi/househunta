package com.househunt.service.tiktok;

import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import com.househunt.repository.tiktok.TiktokMediaAcquisitionJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Background queue worker for TikTok media acquisition downloads.
 *
 * Polls for PENDING download jobs (ordered by priority, then creation time) and
 * dispatches them to {@link DefaultTiktokMediaAcquisitionService#processJob}.
 * Mirrors the pattern used by {@code AiOrchestrator.processPendingJobs} so the
 * downloader integrates with HouseHunta's existing job-processing infrastructure.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DownloadQueueWorker {

    private static final int BATCH_SIZE = 5;

    private final TiktokMediaAcquisitionJobRepository jobRepository;
    private final DefaultTiktokMediaAcquisitionService downloadService;

    /**
     * Run every 5 seconds to pick up pending download jobs.
     */
    @Scheduled(fixedDelay = 5000)
    @Transactional(readOnly = true)
    public void processPendingDownloads() {
        Pageable pageable = PageRequest.of(0, BATCH_SIZE);
        List<TiktokMediaAcquisitionJob> jobs = jobRepository.findPendingJobsForProcessing(
                DownloadJobStatus.PENDING, LocalDateTime.now(), pageable);

        for (TiktokMediaAcquisitionJob job : jobs) {
            try {
                downloadService.processJob(job);
            } catch (Exception e) {
                log.error("Failed to dispatch download job {}: {}", job.getId(), e.getMessage(), e);
            }
        }
    }
}

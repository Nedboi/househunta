package com.househunt.service.hh;

import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.enums.hh.JobStatus;
import com.househunt.repository.hh.AiProcessingJobRepository;
import com.househunt.repository.hh.IncomingMessageRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiOrchestrator {

    private final AiProcessingJobRepository jobRepository;
    private final IncomingMessageRepository messageRepository;
    private final MessageClassificationWorker classificationWorker;
    private final AgentOnboardingWorker agentOnboardingWorker;
    private final PropertyExtractionWorker extractionWorker;
    private final DuplicateDetectionWorker duplicateDetectionWorker;
    private final DataValidationWorker validationWorker;
    private final ListingPublishingAgent publishingAgent;
    private final SeoIntelligenceWorker seoWorker;
    private final SocialMediaDistributionWorker socialWorker;

    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long[] BACKOFF_MS = {60000L, 300000L, 900000L};

    public void enqueueClassificationJob(Long messageId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("CLASSIFY")
                .incomingMessageId(messageId)
                .priority(10)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
        log.info("Enqueued classification job {} for message {}", job.getId(), messageId);
    }

    @Async("taskExecutor")
    public CompletableFuture<Void> processJob(AiProcessingJob job) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                executeJob(job);
                return null;
            } catch (Exception e) {
                handleJobFailure(job, e);
                return null;
            }
        });
    }

    private void executeJob(AiProcessingJob job) throws Exception {
        job.setStatus(JobStatus.PROCESSING);
        job.setStartedAt(LocalDateTime.now());
        jobRepository.save(job);

        String jobType = job.getJobType();
        boolean jobCompleted = true;

        switch (jobType) {
            case "CLASSIFY" -> {
                IncomingMessage msg = messageRepository.findById(job.getIncomingMessageId())
                        .orElseThrow(() -> new RuntimeException("Message not found"));
                classificationWorker.process(msg, job);
                if (msg.getIsPropertyAd()) {
                    enqueueAgentOnboardingJob(msg.getId());
                }
            }
            case "AGENT_ONBOARD" -> agentOnboardingWorker.process(job);
            case "EXTRACT" -> extractionWorker.process(job);
            case "DUPLICATE_CHECK" -> duplicateDetectionWorker.process(job);
            case "VALIDATE" -> validationWorker.process(job);
            case "PUBLISH" -> publishingAgent.process(job);
            case "SEO" -> seoWorker.process(job);
            case "SOCIAL" -> socialWorker.process(job);
            default -> {
                log.warn("Unknown job type: {}", jobType);
                jobCompleted = false;
            }
        }

        if (jobCompleted) {
            completeJob(job);
        }
    }

    private void completeJob(AiProcessingJob job) {
        job.setStatus(JobStatus.COMPLETED);
        job.setCompletedAt(LocalDateTime.now());
        jobRepository.save(job);
    }

    private void handleJobFailure(AiProcessingJob job, Exception e) {
        job.setAttemptCount(job.getAttemptCount() + 1);
        job.setErrorMessage(e.getMessage());

        if (job.getAttemptCount() >= job.getMaxAttempts()) {
            job.setStatus(JobStatus.FAILED);
            job.setCompletedAt(LocalDateTime.now());
            log.error("Job {} permanently failed after {} attempts: {}",
                    job.getId(), job.getAttemptCount(), e.getMessage());
        } else {
            long delayMs = BACKOFF_MS[Math.min(job.getAttemptCount() - 1, BACKOFF_MS.length - 1)];
            job.setScheduledAt(LocalDateTime.now().plusSeconds(delayMs / 1000));
            job.setStatus(JobStatus.PENDING);
            log.warn("Job {} retry attempt {} scheduled in {}s",
                    job.getId(), job.getAttemptCount() + 1, delayMs / 1000);
        }
        jobRepository.save(job);
    }

    private void enqueueAgentOnboardingJob(Long messageId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("AGENT_ONBOARD")
                .incomingMessageId(messageId)
                .priority(9)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueueExtractionJob(Long messageId, Long agentAcquisitionId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("EXTRACT")
                .incomingMessageId(messageId)
                .agentAcquisitionId(agentAcquisitionId)
                .priority(8)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueueDuplicateCheckJob(Long extractionResultId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("DUPLICATE_CHECK")
                .extractionResultId(extractionResultId)
                .priority(7)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueueValidationJob(Long extractionResultId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("VALIDATE")
                .extractionResultId(extractionResultId)
                .priority(6)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueuePublishJob(Long extractionResultId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("PUBLISH")
                .extractionResultId(extractionResultId)
                .priority(5)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueueSeoJob(Long propertyId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("SEO")
                .propertyId(propertyId)
                .priority(4)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    public void enqueueSocialJob(Long propertyId) {
        AiProcessingJob job = AiProcessingJob.builder()
                .jobType("SOCIAL")
                .propertyId(propertyId)
                .priority(3)
                .status(JobStatus.PENDING)
                .scheduledAt(LocalDateTime.now())
                .build();
        jobRepository.save(job);
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional(readOnly = true)
    public void processPendingJobs() {
        Pageable pageable = PageRequest.of(0, 5);
        List<AiProcessingJob> jobs = jobRepository.findPendingJobsForProcessing(
                JobStatus.PENDING, LocalDateTime.now(), pageable);

        for (AiProcessingJob job : jobs) {
            processJob(job);
        }
    }

    public void retryJob(Long jobId) {
        AiProcessingJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
        job.setStatus(JobStatus.PENDING);
        job.setAttemptCount(0);
        job.setErrorMessage(null);
        job.setScheduledAt(LocalDateTime.now());
        jobRepository.save(job);
    }
}

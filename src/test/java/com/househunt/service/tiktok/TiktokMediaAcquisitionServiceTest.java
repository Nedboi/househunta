package com.househunt.service.tiktok;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.config.TestRedisConfig;
import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.entity.tiktok.TiktokMediaFile;
import com.househunt.model.enums.tiktok.*;
import com.househunt.repository.tiktok.TiktokMediaAcquisitionJobRepository;
import com.househunt.repository.tiktok.TiktokMediaFileRepository;
import com.househunt.service.ai.security.AesEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestRedisConfig.class)
public class TiktokMediaAcquisitionServiceTest {

    @Autowired
    private TiktokMediaAcquisitionService downloadService;

    @Autowired
    private TiktokMediaAcquisitionJobRepository jobRepository;

    @Autowired
    private TiktokMediaFileRepository mediaFileRepository;

    @MockBean(name = "ytDlpBackend")
    private ExternalDownloaderBackend ytDlpBackend;

    @MockBean
    private TiktokMediaStorage storage;

    @MockBean
    private AesEncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        mediaFileRepository.deleteAllInBatch();
        jobRepository.deleteAllInBatch();
        reset(ytDlpBackend, storage, encryptionService);
        when(ytDlpBackend.backend()).thenReturn(DownloadBackend.YT_DLP);
        when(ytDlpBackend.displayName()).thenReturn("yt-dlp");
        when(ytDlpBackend.isAvailable()).thenReturn(true);
        when(storage.getRootPath()).thenReturn(Paths.get("/tmp/tiktok-test"));
    }

    @Test
    void downloadVideo_createsPendingJob() {
        Long jobId = downloadService.downloadVideo("https://www.tiktok.com/@user/video/7671697231396998408");
        assertNotNull(jobId);

        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId).orElseThrow();
        assertEquals(DownloadJobType.VIDEO, job.getJobType());
        assertEquals(DownloadJobStatus.PENDING, job.getStatus());
        assertEquals("7671697231396998408", job.getTargetPostId());
    }

    @Test
    void downloadProfile_createsPendingJob() {
        Long jobId = downloadService.downloadProfile("realestate_agent");
        assertNotNull(jobId);

        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId).orElseThrow();
        assertEquals(DownloadJobType.PROFILE, job.getJobType());
        assertEquals("realestate_agent", job.getTargetUsername());
        assertEquals(DownloadJobStatus.PENDING, job.getStatus());
    }

    @Test
    void downloadCarousel_createsPendingJob() {
        Long jobId = downloadService.downloadCarousel("https://www.tiktok.com/@user/photo/7671697231396998409");
        assertNotNull(jobId);

        TiktokMediaAcquisitionJob job = jobRepository.findById(jobId).orElseThrow();
        assertEquals(DownloadJobType.CAROUSEL, job.getJobType());
        assertEquals(DownloadJobStatus.PENDING, job.getStatus());
    }

    @Test
    void extractMetadata_returnsResult() {
        when(ytDlpBackend.extractMetadata(any(String.class)))
                .thenReturn(Map.of("id", "7671697231396998408", "title", "House for rent",
                        "uploader", "agent_user", "view_count", 1000L));

        DownloadResult result = downloadService.extractMetadata("https://www.tiktok.com/@user/video/7671697231396998408");
        assertNotNull(result);
        assertEquals(DownloadJobStatus.COMPLETED, result.getStatus());
        assertEquals("yt-dlp", result.getBackend());
    }

    @Test
    void getDownloadStatus_returnsJobStatus() {
        TiktokMediaAcquisitionJob job = jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(DownloadBackend.YT_DLP)
                .targetUrl("https://www.tiktok.com/@user/video/1234567890")
                .status(DownloadJobStatus.PENDING)
                .priority(10)
                .maxAttempts(3)
                .build());

        DownloadResult result = downloadService.getDownloadStatus(job.getId());
        assertEquals(job.getId(), result.getJobId());
        assertEquals(DownloadJobStatus.PENDING, result.getStatus());
        assertEquals("https://www.tiktok.com/@user/video/1234567890", result.getTargetUrl());
    }

    @Test
    void retryJob_resetsFailedJobToPending() {
        TiktokMediaAcquisitionJob job = jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(DownloadBackend.YT_DLP)
                .targetUrl("https://www.tiktok.com/@user/video/1234567890")
                .status(DownloadJobStatus.FAILED)
                .attemptCount(3)
                .errorMessage("boom")
                .priority(10)
                .maxAttempts(3)
                .build());

        downloadService.retryJob(job.getId());

        TiktokMediaAcquisitionJob updated = jobRepository.findById(job.getId()).orElseThrow();
        assertEquals(DownloadJobStatus.PENDING, updated.getStatus());
        assertEquals(0, updated.getAttemptCount());
        assertNull(updated.getErrorMessage());
    }

    @Test
    void cancelJob_cancelsPendingJob() {
        TiktokMediaAcquisitionJob job = jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(DownloadBackend.YT_DLP)
                .targetUrl("https://www.tiktok.com/@user/video/1234567890")
                .status(DownloadJobStatus.PENDING)
                .priority(10)
                .maxAttempts(3)
                .build());

        downloadService.cancelJob(job.getId());

        TiktokMediaAcquisitionJob updated = jobRepository.findById(job.getId()).orElseThrow();
        assertEquals(DownloadJobStatus.CANCELLED, updated.getStatus());
    }

    @Test
    void authorizeMedia_setsVerificationFlag() {
        TiktokMediaAcquisitionJob job = jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(DownloadBackend.YT_DLP)
                .targetUrl("https://www.tiktok.com/@user/video/1234567890")
                .status(DownloadJobStatus.COMPLETED)
                .priority(10)
                .maxAttempts(3)
                .build());

        TiktokMediaFile file = mediaFileRepository.save(TiktokMediaFile.builder()
                .downloadJob(job)
                .postId("1234567890")
                .mediaType(MediaType.VIDEO)
                .storagePath("2026/01/01/1/1234567890_0.mp4")
                .mimeType("video/mp4")
                .fileSizeBytes(1000L)
                .authorizationVerified(false)
                .build());

        downloadService.authorizeMedia(file.getId(), true);

        TiktokMediaFile updated = mediaFileRepository.findById(file.getId()).orElseThrow();
        assertTrue(updated.getAuthorizationVerified());
    }

    @Test
    void listJobs_returnsPaginated() {
        jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.VIDEO)
                .backend(DownloadBackend.YT_DLP)
                .targetUrl("https://www.tiktok.com/@user/video/1")
                .status(DownloadJobStatus.COMPLETED)
                .priority(10)
                .maxAttempts(3)
                .build());
        jobRepository.save(TiktokMediaAcquisitionJob.builder()
                .jobType(DownloadJobType.PROFILE)
                .backend(DownloadBackend.YT_DLP)
                .targetUsername("agent_user")
                .targetUrl("https://www.tiktok.com/@agent_user")
                .status(DownloadJobStatus.PENDING)
                .priority(10)
                .maxAttempts(3)
                .build());

        var page = downloadService.listJobs(DownloadJobStatus.PENDING, PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
        assertEquals(DownloadJobStatus.PENDING, page.getContent().get(0).getStatus());
    }

    @Test
    void probeBackends_returnsAvailabilityMap() {
        when(ytDlpBackend.isAvailable()).thenReturn(true);
        Map<String, Boolean> backends = downloadService.probeBackends();
        assertNotNull(backends);
    }
}
package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.acquisition.WorkerCallbackRequest;
import com.househunt.model.entity.SocialIngestionJob;
import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.SocialIngestionStatus;
import com.househunt.model.enums.SocialPlatform;
import com.househunt.repository.SocialIngestionJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SocialIngestionServiceTest {

    @Mock private SocialIngestionJobRepository jobRepository;
    @Mock private SocialUrlValidator urlValidator;
    @Mock private SocialWorkerClient workerClient;
    @Mock private TenantProspectService prospectService;
    @Mock private ObjectMapper objectMapper;

    @InjectMocks private SocialIngestionService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "workerEnabled", false);
        ReflectionTestUtils.setField(service, "platformUrl", "http://app");
        when(jobRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(urlValidator.validate(anyString())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void unsupportedSource() {
        when(urlValidator.detectPlatform("https://example.com/x")).thenReturn(SocialPlatform.OTHER);
        SocialIngestionJob job = service.submit("https://example.com/x");
        assertEquals(SocialIngestionStatus.UNSUPPORTED_SOURCE, job.getStatus());
    }

    @Test
    void requiresAuthorisationWhenWorkerDisabled() {
        when(urlValidator.detectPlatform("https://tiktok.com/x")).thenReturn(SocialPlatform.TIKTOK);
        when(jobRepository.findBySourceUrl("https://tiktok.com/x")).thenReturn(Optional.empty());
        SocialIngestionJob job = service.submit("https://tiktok.com/x");
        assertEquals(SocialIngestionStatus.REQUIRES_AUTHORISATION, job.getStatus());
    }

    @Test
    void duplicateSubmissionReturnsExistingJob() {
        when(urlValidator.detectPlatform("https://tiktok.com/x")).thenReturn(SocialPlatform.TIKTOK);
        SocialIngestionJob existing = SocialIngestionJob.builder().id(5L).sourceUrl("https://tiktok.com/x")
                .status(SocialIngestionStatus.COMPLETED).build();
        when(jobRepository.findBySourceUrl("https://tiktok.com/x")).thenReturn(Optional.of(existing));
        SocialIngestionJob job = service.submit("https://tiktok.com/x");
        assertEquals(5L, job.getId());
        verify(jobRepository, times(1)).save(any());
    }

    @Test
    void callbackSavesRecordsAndCompletes() {
        SocialIngestionJob job = SocialIngestionJob.builder().id(1L).sourceUrl("u")
                .platform(SocialPlatform.TIKTOK).status(SocialIngestionStatus.QUEUED).attempts(0).build();
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(prospectService.ingest(any())).thenReturn(TenantProspect.builder().id(9L).commentText("x").build());

        WorkerCallbackRequest req = WorkerCallbackRequest.builder().jobId(1L).status("COMPLETED")
                .recordsFound(1).records(List.of(Map.of("commentId", "c1", "commentText", "I need a flat in Lekki")))
                .build();
        SocialIngestionJob result = service.handleCallback(req);
        assertEquals(SocialIngestionStatus.COMPLETED, result.getStatus());
        assertEquals(1, result.getRecordsSaved());
        verify(prospectService, times(1)).ingest(any());
    }

    @Test
    void importRowsIngestsEachRow() {
        when(prospectService.ingest(any())).thenAnswer(i -> i.getArgument(0));
        Map<String, Object> out = service.importRows(List.of(
                Map.of("commentText", "I need a flat in Lekki", "commentId", "c1")));
        assertEquals(1, out.get("imported"));
        verify(prospectService, times(1)).ingest(any());
    }
}
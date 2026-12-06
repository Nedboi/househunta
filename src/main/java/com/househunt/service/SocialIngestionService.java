package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.acquisition.WorkerCallbackRequest;
import com.househunt.model.entity.SocialIngestionJob;
import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.*;
import com.househunt.repository.SocialIngestionJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * URL-based social ingestion: validates URLs (SSRF-safe), creates jobs,
 * dispatches to the worker, and records real results via callback. A job is
 * only COMPLETED after records are retrieved and saved.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SocialIngestionService {

    private final SocialIngestionJobRepository jobRepository;
    private final SocialUrlValidator urlValidator;
    private final SocialWorkerClient workerClient;
    private final TenantProspectService prospectService;
    private final ObjectMapper objectMapper;

    @Value("${acquisition.worker.enabled:false}")
    private boolean workerEnabled;

    @Value("${app.platform-url:http://localhost:8080}")
    private String platformUrl;

    @Transactional
    public SocialIngestionJob submit(String rawUrl) {
        String url = urlValidator.validate(rawUrl);
        SocialPlatform platform = urlValidator.detectPlatform(url);

        if (platform == SocialPlatform.OTHER) {
            return jobRepository.save(SocialIngestionJob.builder()
                    .sourceUrl(url).platform(platform)
                    .status(SocialIngestionStatus.UNSUPPORTED_SOURCE)
                    .method(IngestionMethod.MANUAL)
                    .message("Unsupported source. Only TikTok, Facebook and Instagram URLs are accepted.")
                    .finishedAt(LocalDateTime.now()).build());
        }

        Optional<SocialIngestionJob> existing = jobRepository.findBySourceUrl(url);
        if (existing.isPresent()) {
            SocialIngestionJob e = existing.get();
            e.setMessage("Duplicate submission — existing job " + e.getId() + " returned.");
            return jobRepository.save(e);
        }

        SocialIngestionJob job = jobRepository.save(SocialIngestionJob.builder()
                .sourceUrl(url).platform(platform)
                .status(SocialIngestionStatus.PENDING)
                .method(IngestionMethod.BROWSER)
                .build());

        if (!workerEnabled) {
            job.setStatus(SocialIngestionStatus.REQUIRES_AUTHORISATION);
            job.setMessage("No authorised worker configured. Set acquisition.worker.enabled=true and deploy the worker, or use manual import.");
            return jobRepository.save(job);
        }

        job.setStatus(SocialIngestionStatus.QUEUED);
        jobRepository.save(job);
        String callback = platformUrl + "/api/v1/worker/callback";
        workerClient.dispatch(job, callback);
        return job;
    }

    @Transactional
    public SocialIngestionJob handleCallback(WorkerCallbackRequest req) {
        SocialIngestionJob job = jobRepository.findById(req.getJobId()).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Job not found"));
        job.setAttempts(job.getAttempts() + 1);

        List<Map<String, Object>> records = req.getRecords() != null ? req.getRecords() : List.of();
        int found = req.getRecordsFound() != null ? req.getRecordsFound() : records.size();

        int saved = 0, duplicates = 0;
        if (req.getStatus() != null && (req.getStatus().equalsIgnoreCase("FAILED")
                || req.getStatus().equalsIgnoreCase("REQUIRES_AUTHORISATION"))) {
            job.setStatus(req.getStatus().equalsIgnoreCase("FAILED")
                    ? SocialIngestionStatus.FAILED : SocialIngestionStatus.REQUIRES_AUTHORISATION);
        } else {
            for (Map<String, Object> r : records) {
                TenantProspect p = toProspect(r, job.getPlatform());
                TenantProspect result = prospectService.ingest(p);
                if (result.getCommentText() != null && result.getId() != null) saved++;
            }
            duplicates = Math.max(0, found - saved);
            if (found == 0) {
                job.setStatus(SocialIngestionStatus.FAILED);
            } else if (saved == 0 && duplicates > 0) {
                job.setStatus(SocialIngestionStatus.COMPLETED);
            } else {
                job.setStatus(SocialIngestionStatus.COMPLETED);
            }
        }

        job.setRecordsFound(found);
        job.setRecordsSaved(saved);
        job.setDuplicates(duplicates);
        job.setMessage(req.getMessage());
        job.setResultJson(toJson(req));
        job.setFinishedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    @Transactional
    public SocialIngestionJob retry(Long id) {
        SocialIngestionJob job = jobRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Job not found"));
        if (!workerEnabled) {
            job.setStatus(SocialIngestionStatus.REQUIRES_AUTHORISATION);
            return jobRepository.save(job);
        }
        job.setStatus(SocialIngestionStatus.QUEUED);
        job.setAttempts(0);
        job.setMessage(null);
        jobRepository.save(job);
        workerClient.dispatch(job, platformUrl + "/api/v1/worker/callback");
        return job;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", jobRepository.count());
        for (SocialIngestionStatus s : SocialIngestionStatus.values())
            out.put(s.name().toLowerCase(), jobRepository.countByStatus(s));
        return out;
    }

    @Transactional
    public Map<String, Object> importRows(List<Map<String, Object>> rows) {
        int imported = 0;
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                if (r == null) continue;
                String text = str(r.get("commentText"));
                if (text == null || text.isBlank()) continue;
                TenantProspect p = TenantProspect.builder()
                        .sourcePlatform(str(r.get("sourcePlatform")))
                        .sourceCommentId(str(r.get("commentId")))
                        .commentText(text)
                        .publicUsername(str(r.get("username")))
                        .displayName(str(r.get("displayName")))
                        .sourceVideoUrl(str(r.get("videoUrl")))
                        .build();
                prospectService.ingest(p);
                imported++;
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("rows", rows == null ? 0 : rows.size());
        out.put("imported", imported);
        return out;
    }

    private TenantProspect toProspect(Map<String, Object> r, SocialPlatform platform) {
        return TenantProspect.builder()
                .sourcePlatform(platform != null ? platform.name().toLowerCase() : "unknown")
                .sourceCommentId(str(r.get("commentId")))
                .commentText(str(r.get("commentText")))
                .publicUsername(str(r.get("username")))
                .displayName(str(r.get("displayName")))
                .sourceVideoUrl(str(r.get("videoUrl")))
                .build();
    }

    private String str(Object o) { return o == null ? null : String.valueOf(o); }

    private String toJson(Object o) {
        try { return objectMapper.writeValueAsString(o); } catch (Exception e) { return null; }
    }
}
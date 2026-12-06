package com.househunt.service;

import com.househunt.model.entity.SocialIngestionJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/** Dispatches ingestion jobs to the external Playwright worker asynchronously. */
@Service
@RequiredArgsConstructor
@Slf4j
public class SocialWorkerClient {

    private final RestTemplate restTemplate;

    @Value("${acquisition.worker.base-url:http://localhost:4300}")
    private String baseUrl;

    @Value("${acquisition.worker.api-token:}")
    private String apiToken;

    @Async("taskExecutor")
    public void dispatch(SocialIngestionJob job, String callbackUrl) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiToken != null && !apiToken.isBlank())
                headers.set("X-Worker-Token", apiToken);
            Map<String, Object> body = Map.of(
                    "jobId", job.getId(),
                    "url", job.getSourceUrl(),
                    "callbackUrl", callbackUrl);
            restTemplate.postForEntity(baseUrl + "/submit", new HttpEntity<>(body, headers), String.class);
            log.info("Dispatched ingestion job {} to worker", job.getId());
        } catch (Exception e) {
            log.error("Failed to dispatch job {} to worker: {}", job.getId(), e.getMessage());
        }
    }
}
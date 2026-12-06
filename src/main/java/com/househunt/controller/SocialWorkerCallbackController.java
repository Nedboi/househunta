package com.househunt.controller;

import com.househunt.dto.acquisition.WorkerCallbackRequest;
import com.househunt.dto.response.ApiResponse;
import com.househunt.service.SocialIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Worker → application callback. Authenticated by a shared worker token
 * (X-Worker-Token). Permitted without a user session (see SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/worker")
@RequiredArgsConstructor
@Slf4j
public class SocialWorkerCallbackController {

    private final SocialIngestionService ingestionService;

    @Value("${acquisition.worker.api-token:}")
    private String workerToken;

    @PostMapping("/callback")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callback(
            @RequestBody WorkerCallbackRequest req,
            @RequestHeader(value = "X-Worker-Token", required = false) String token) {
        if (workerToken != null && !workerToken.isBlank()) {
            if (token == null || !token.equals(workerToken)) {
                log.warn("Rejected worker callback with invalid token");
                return ResponseEntity.status(403).body(ApiResponse.error(403, "Forbidden"));
            }
        }
        try {
            ingestionService.handleCallback(req);
            return ResponseEntity.ok(ApiResponse.success(Map.of("recorded", true)));
        } catch (Exception e) {
            log.error("Worker callback failed: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.success(Map.of("recorded", false)));
        }
    }
}
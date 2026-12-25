package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.SocialIngestionJob;
import com.househunt.repository.SocialIngestionJobRepository;
import com.househunt.service.SocialIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Admin: URL-based social ingestion jobs. ADMIN role enforced in SecurityConfig. */
@RestController
@RequestMapping("/api/v1/admin/acquisition/ingestion")
@RequiredArgsConstructor
public class SocialIngestionController {

    private final SocialIngestionService ingestionService;
    private final SocialIngestionJobRepository jobRepository;

    @PostMapping("/jobs")
    public ApiResponse<SocialIngestionJob> submit(@RequestBody Map<String, String> body) {
        return ApiResponse.success(ingestionService.submit(body.get("url")));
    }

    @GetMapping("/jobs")
    public ApiResponse<List<SocialIngestionJob>> jobs() {
        return ApiResponse.success(jobRepository.findTop100ByOrderByCreatedAtDesc());
    }

    @GetMapping("/jobs/{id}")
    public ApiResponse<SocialIngestionJob> job(@PathVariable Long id) {
        return ApiResponse.success(jobRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Job not found")));
    }

    @PostMapping("/jobs/{id}/retry")
    public ApiResponse<SocialIngestionJob> retry(@PathVariable Long id) {
        return ApiResponse.success(ingestionService.retry(id));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        return ApiResponse.success(ingestionService.stats());
    }

    /** Manual CSV import of reviewed comment records. */
    @PostMapping("/import-csv")
    public ApiResponse<Map<String, Object>> importCsv(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestBody(required = false) Map<String, Object> body) {
        List<Map<String, Object>> rows = new ArrayList<>();
        if (file != null && !file.isEmpty()) {
            rows = parseCsv(file);
        } else if (body != null && body.get("rows") instanceof List<?> list) {
            for (Object o : list) {
                if (o instanceof Map<?, ?> m) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> entry : m.entrySet()) {
                        row.put(String.valueOf(entry.getKey()), entry.getValue());
                    }
                    rows.add(row);
                }
            }
        }
        return ApiResponse.success(ingestionService.importRows(rows));
    }

    private List<Map<String, Object>> parseCsv(MultipartFile file) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = r.readLine();
            if (header == null) return rows;
            String[] cols = header.split(",");
            String line;
            while ((line = r.readLine()) != null) {
                String[] vals = line.split(",", -1);
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 0; i < cols.length && i < vals.length; i++)
                    row.put(cols[i].trim(), vals[i].trim());
                rows.add(row);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse CSV: " + e.getMessage());
        }
        return rows;
    }
}
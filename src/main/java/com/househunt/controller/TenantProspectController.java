package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.*;
import com.househunt.model.enums.*;
import com.househunt.repository.*;
import com.househunt.security.CurrentUser;
import com.househunt.service.TenantProspectCsvExportService;
import com.househunt.service.TenantProspectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

/** Admin module: User Acquisition Agent. ADMIN role enforced in SecurityConfig. */
@RestController
@RequestMapping("/api/v1/admin/acquisition/prospects")
@RequiredArgsConstructor
public class TenantProspectController {

    private final TenantProspectService prospectService;
    private final TenantProspectCsvExportService csvExportService;
    private final TenantProspectRepository prospectRepository;
    private final TenantProspectActivityRepository activityRepository;
    private final TenantProspectExportRepository exportRepository;

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(prospectService.stats());
    }

    @GetMapping("/leads")
    public ApiResponse<Map<String, Object>> leads(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String neighbourhood,
            @RequestParam(required = false) String intent,
            @RequestParam(required = false) String review,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) Long campaignId,
            @RequestParam(required = false) Integer minScore,
            @RequestParam(required = false) Integer maxScore,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<Specification<TenantProspect>> parts = new ArrayList<>();
        if (q != null && !q.isBlank())
            parts.add((root, cq, cb) -> cb.like(root.get("commentText"), "%" + q + "%"));
        if (city != null && !city.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("city"), AcquisitionCity.valueOf(city)));
        if (neighbourhood != null && !neighbourhood.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("neighbourhood"), neighbourhood));
        if (intent != null && !intent.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("intentCategory"), RentalIntent.valueOf(intent)));
        if (review != null && !review.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("reviewStatus"), ProspectReviewStatus.valueOf(review)));
        if (platform != null && !platform.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("sourcePlatform"), platform));
        if (campaignId != null)
            parts.add((root, cq, cb) -> cb.equal(root.get("campaignId"), campaignId));
        if (minScore != null)
            parts.add((root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("leadScore"), minScore));
        if (maxScore != null)
            parts.add((root, cq, cb) -> cb.lessThanOrEqualTo(root.get("leadScore"), maxScore));
        if (from != null && !from.isBlank())
            parts.add((root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("discoveryDate"), LocalDate.parse(from)));
        if (to != null && !to.isBlank())
            parts.add((root, cq, cb) -> cb.lessThanOrEqualTo(root.get("discoveryDate"), LocalDate.parse(to)));

        Specification<TenantProspect> spec = parts.stream().reduce((a, b) -> a.and(b))
                .orElse((root, cq, cb) -> cb.conjunction());

        Page<TenantProspect> result = prospectRepository.findAll(spec,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "leadScore")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("content", result.getContent());
        out.put("page", result.getNumber());
        out.put("size", result.getSize());
        out.put("total", result.getTotalElements());
        return ApiResponse.success(out);
    }

    @GetMapping("/leads/{id}")
    public ApiResponse<TenantProspect> lead(@PathVariable Long id) {
        return ApiResponse.success(prospectRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Prospect not found")));
    }

    @PostMapping("/leads/import")
    public ApiResponse<TenantProspect> importComment(@RequestBody Map<String, Object> body) {
        return ApiResponse.success(prospectService.importComment(body));
    }

    @PostMapping("/leads/{id}/review")
    public ApiResponse<TenantProspect> review(
            @PathVariable Long id,
            @RequestParam ProspectReviewStatus status,
            @RequestParam(required = false) String note,
            @RequestBody(required = false) Map<String, Object> corrections,
            Authentication auth) {
        return ApiResponse.success(
                prospectService.review(id, status, note, CurrentUser.id(auth), corrections));
    }

    @GetMapping("/leads/{id}/activities")
    public ApiResponse<List<TenantProspectActivity>> activities(@PathVariable Long id) {
        return ApiResponse.success(activityRepository.findByProspectIdOrderByCreatedAtDesc(id));
    }

    @PostMapping("/leads/{id}/activity")
    public ApiResponse<Map<String, Object>> addActivity(
            @PathVariable Long id, @RequestBody Map<String, String> body) {
        prospectService.recordActivity(id, body.get("type"), body.get("note"));
        return ApiResponse.success(Map.of("recorded", true));
    }

    @GetMapping("/exports")
    public ApiResponse<List<TenantProspectExport>> exports() {
        return ApiResponse.success(exportRepository.findTop50ByOrderByCreatedAtDesc());
    }

    @PostMapping("/exports/{type}")
    public ApiResponse<Map<String, Object>> generate(@PathVariable String type, Authentication auth) {
        return ApiResponse.success(Map.of("path", csvExportService.export(type, CurrentUser.id(auth))));
    }

    @GetMapping("/exports/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) throws IOException {
        TenantProspectExport r = exportRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Export not found"));
        byte[] bytes = Files.readAllBytes(Paths.get(r.getFilePath()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + Paths.get(r.getFilePath()).getFileName() + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}
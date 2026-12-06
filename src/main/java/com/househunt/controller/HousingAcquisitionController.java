package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.*;
import com.househunt.model.enums.*;
import com.househunt.repository.*;
import com.househunt.security.CurrentUser;
import com.househunt.service.HousingAcquisitionService;
import com.househunt.service.HousingCsvExportService;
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
import java.util.*;

/**
 * Admin module: Housing Acquisition Agent (neighbourhoods, keywords, leads,
 * jobs, exports, activity). ADMIN role enforced in SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/admin/acquisition/housing")
@RequiredArgsConstructor
public class HousingAcquisitionController {

    private final HousingAcquisitionService acquisitionService;
    private final HousingCsvExportService csvExportService;
    private final HousingPropertyLeadRepository leadRepository;
    private final AcquisitionNeighbourhoodRepository neighbourhoodRepository;
    private final AcquisitionKeywordRepository keywordRepository;
    private final HousingDiscoveryJobRepository jobRepository;
    private final HousingExportReportRepository exportRepository;
    private final AcquisitionAgentActivityLogRepository activityLogRepository;

    // ---------------- Overview ----------------
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(acquisitionService.stats());
    }

    @GetMapping("/activity")
    public ApiResponse<List<AcquisitionAgentActivityLog>> activity() {
        return ApiResponse.success(activityLogRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    // ---------------- Leads ----------------
    @GetMapping("/leads")
    public ApiResponse<Map<String, Object>> leads(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String neighbourhood,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String verification,
            @RequestParam(required = false) String duplicate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<Specification<HousingPropertyLead>> parts = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            parts.add((root, cq, cb) -> cb.or(
                    cb.like(root.get("propertyTitle"), "%" + q + "%"),
                    cb.like(root.get("propertyDescription"), "%" + q + "%")));
        }
        if (city != null && !city.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("city"), city));
        if (neighbourhood != null && !neighbourhood.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("neighbourhood"), neighbourhood));
        if (category != null && !category.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("aiCategory"), HousingListingCategory.valueOf(category)));
        if (verification != null && !verification.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("verificationStatus"), HousingVerificationStatus.valueOf(verification)));
        if (duplicate != null && !duplicate.isBlank())
            parts.add((root, cq, cb) -> cb.equal(root.get("duplicateStatus"), HousingDuplicateStatus.valueOf(duplicate)));

        Specification<HousingPropertyLead> spec = parts.stream()
                .reduce((a, b) -> a.and(b)).orElse((root, cq, cb) -> cb.conjunction());

        Page<HousingPropertyLead> result = leadRepository.findAll(spec,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("content", result.getContent());
        out.put("page", result.getNumber());
        out.put("size", result.getSize());
        out.put("total", result.getTotalElements());
        return ApiResponse.success(out);
    }

    @GetMapping("/leads/{id}")
    public ApiResponse<HousingPropertyLead> lead(@PathVariable Long id) {
        return ApiResponse.success(leadRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Lead not found")));
    }

    @PostMapping("/leads/import")
    public ApiResponse<HousingPropertyLead> importLead(@RequestBody Map<String, Object> body) {
        return ApiResponse.success(acquisitionService.importLead(body));
    }

    @PostMapping("/leads/{id}/verify")
    public ApiResponse<HousingPropertyLead> verify(
            @PathVariable Long id,
            @RequestParam HousingVerificationStatus status,
            @RequestParam(required = false) String note,
            Authentication auth) {
        return ApiResponse.success(
                acquisitionService.verify(id, status, note, CurrentUser.id(auth)));
    }

    // ---------------- Neighbourhoods ----------------
    @GetMapping("/neighbourhoods")
    public ApiResponse<List<AcquisitionNeighbourhood>> neighbourhoods() {
        return ApiResponse.success(neighbourhoodRepository.findByIsActiveTrueOrderByCityAscNameAsc());
    }

    @PostMapping("/neighbourhoods")
    public ApiResponse<AcquisitionNeighbourhood> addNeighbourhood(@RequestBody AcquisitionNeighbourhood n) {
        if (neighbourhoodRepository.existsByNameAndCity(n.getName(), n.getCity()))
            throw new IllegalArgumentException("Neighbourhood already exists");
        return ApiResponse.success(neighbourhoodRepository.save(n));
    }

    @PutMapping("/neighbourhoods/{id}")
    public ApiResponse<AcquisitionNeighbourhood> updateNeighbourhood(
            @PathVariable Long id, @RequestBody AcquisitionNeighbourhood n) {
        AcquisitionNeighbourhood e = neighbourhoodRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Neighbourhood not found"));
        e.setName(n.getName());
        e.setCity(n.getCity());
        e.setLga(n.getLga());
        e.setAliases(n.getAliases());
        e.setIsActive(n.getIsActive());
        return ApiResponse.success(neighbourhoodRepository.save(e));
    }

    @DeleteMapping("/neighbourhoods/{id}")
    public ApiResponse<Map<String, Object>> deleteNeighbourhood(@PathVariable Long id) {
        neighbourhoodRepository.deleteById(id);
        return ApiResponse.success(Map.of("deleted", true));
    }

    // ---------------- Keywords ----------------
    @GetMapping("/keywords")
    public ApiResponse<List<AcquisitionKeyword>> keywords() {
        return ApiResponse.success(keywordRepository.findByIsActiveTrueOrderByCategoryAscPhraseAsc());
    }

    @PostMapping("/keywords")
    public ApiResponse<AcquisitionKeyword> addKeyword(@RequestBody AcquisitionKeyword k) {
        if (keywordRepository.existsByPhrase(k.getPhrase()))
            throw new IllegalArgumentException("Keyword already exists");
        return ApiResponse.success(keywordRepository.save(k));
    }

    @PutMapping("/keywords/{id}")
    public ApiResponse<AcquisitionKeyword> updateKeyword(@PathVariable Long id, @RequestBody AcquisitionKeyword k) {
        AcquisitionKeyword e = keywordRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Keyword not found"));
        e.setPhrase(k.getPhrase());
        e.setCategory(k.getCategory());
        e.setIsActive(k.getIsActive());
        return ApiResponse.success(keywordRepository.save(e));
    }

    @DeleteMapping("/keywords/{id}")
    public ApiResponse<Map<String, Object>> deleteKeyword(@PathVariable Long id) {
        keywordRepository.deleteById(id);
        return ApiResponse.success(Map.of("deleted", true));
    }

    // ---------------- Jobs ----------------
    @GetMapping("/jobs")
    public ApiResponse<List<HousingDiscoveryJob>> jobs() {
        return ApiResponse.success(jobRepository.findTop50ByOrderByCreatedAtDesc());
    }

    @PostMapping("/jobs")
    public ApiResponse<HousingDiscoveryJob> createJob(@RequestBody Map<String, Object> body) {
        return ApiResponse.success(acquisitionService.createJob(
                (String) body.get("name"),
                body.get("windowDays") == null ? null : ((Number) body.get("windowDays")).intValue(),
                body.get("maxResults") == null ? null : ((Number) body.get("maxResults")).intValue(),
                body.get("maxQueries") == null ? null : ((Number) body.get("maxQueries")).intValue()));
    }

    @PostMapping("/jobs/{id}/run")
    public ApiResponse<HousingDiscoveryJob> runJob(@PathVariable Long id) {
        HousingDiscoveryJob job = jobRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Job not found"));
        return ApiResponse.success(acquisitionService.runJob(job));
    }

    // ---------------- Exports ----------------
    @GetMapping("/exports")
    public ApiResponse<List<HousingExportReport>> exports() {
        return ApiResponse.success(exportRepository.findTop50ByOrderByCreatedAtDesc());
    }

    @PostMapping("/exports/{type}")
    public ApiResponse<Map<String, Object>> generateExport(@PathVariable String type, Authentication auth) {
        Long userId = CurrentUser.id(auth);
        String path = switch (type.toUpperCase()) {
            case "A", "DAILY" -> csvExportService.exportDaily(userId);
            case "B", "LAST30" -> csvExportService.exportLast30(userId);
            case "C", "BY_NEIGHBOURHOOD" -> csvExportService.exportByNeighbourhood(userId);
            case "E", "AWAITING" -> csvExportService.exportAwaitingVerification(userId);
            default -> csvExportService.exportAll(userId);
        };
        return ApiResponse.success(Map.of("path", path));
    }

    @GetMapping("/exports/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) throws IOException {
        HousingExportReport r = exportRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Export not found"));
        byte[] bytes = Files.readAllBytes(Paths.get(r.getFilePath()));
        String filename = Paths.get(r.getFilePath()).getFileName().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}
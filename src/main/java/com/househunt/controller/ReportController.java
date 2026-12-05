package com.househunt.controller;

import com.househunt.dto.ReportRequest;
import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.Report;
import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import com.househunt.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    private Long getUserIdFromAuthentication(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Authentication required");
        }
        User user = (User) authentication.getPrincipal();
        return user.getId();
    }

    @PostMapping("/users/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> reportUser(
            @PathVariable Long userId,
            @RequestBody ReportRequest request,
            Authentication authentication) {
        Long reporterId = getUserIdFromAuthentication(authentication);
        log.info("User {} reporting user {} for reason: {}", reporterId, userId, request.getReason());

        reportService.reportUser(reporterId, userId, request);

        return ResponseEntity.ok(ApiResponse.success("Report submitted successfully. We will review this report."));
    }

    @PostMapping("/properties/{propertyId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> reportProperty(
            @PathVariable Long propertyId,
            @RequestBody ReportRequest request,
            Authentication authentication) {
        Long reporterId = getUserIdFromAuthentication(authentication);
        log.info("User {} reporting property {} for reason: {}", reporterId, propertyId, request.getReason());

        reportService.reportProperty(reporterId, propertyId, request);

        return ResponseEntity.ok(ApiResponse.success("Report submitted successfully. We will review this report."));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        Long reporterId = getUserIdFromAuthentication(authentication);
        Pageable pageable = PageRequest.of(page, size);
        Page<Report> reports = reportService.getReportsByReporter(reporterId, pageable);

        List<Map<String, Object>> result = reports.stream()
                .map(r -> Map.<String, Object>of(
                        "id", r.getId(),
                        "reason", r.getReason(),
                        "details", r.getDetails(),
                        "status", r.getStatus().name(),
                        "createdAt", r.getCreatedAt()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/reasons")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getReportReasons() {
        List<String> reasons = List.of(
                "Hiking agency fees / excessive charges",
                "Fake listing / scam",
                "Harassment or unprofessional conduct",
                "False advertising",
                "Refusing to refund deposit",
                "Other"
        );
        return ResponseEntity.ok(ApiResponse.success(reasons));
    }
}

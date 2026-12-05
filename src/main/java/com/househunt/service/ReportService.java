package com.househunt.service;

import com.househunt.dto.ReportRequest;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.Report;
import com.househunt.model.entity.User;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.ReportRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for handling user reports
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;

    /**
     * Report a property
     */
    @Transactional
    public Report reportProperty(Long reporterId, Long propertyId, ReportRequest request) {
        log.info("User {} reporting property {} for reason: {}", reporterId, propertyId, request.getReason());

        // Check if already reported
        if (reportRepository.existsByReporterIdAndReportedPropertyId(reporterId, propertyId)) {
            throw new IllegalStateException("You have already reported this property");
        }

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Reporter not found"));

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        Report report = Report.builder()
                .reporter(reporter)
                .reportedProperty(property)
                .reason(request.getReason())
                .details(request.getDetails())
                .status(Report.ReportStatus.PENDING)
                .build();

        Report savedReport = reportRepository.save(report);
        log.info("Report created with ID: {}", savedReport.getId());

        return savedReport;
    }

    /**
     * Report a user
     */
    @Transactional
    public Report reportUser(Long reporterId, Long reportedUserId, ReportRequest request) {
        log.info("User {} reporting user {} for reason: {}", reporterId, reportedUserId, request.getReason());

        // Check if already reported
        if (reportRepository.existsByReporterIdAndReportedUserId(reporterId, reportedUserId)) {
            throw new IllegalStateException("You have already reported this user");
        }

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("Reporter not found"));

        User reportedUser = userRepository.findById(reportedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Reported user not found"));

        Report report = Report.builder()
                .reporter(reporter)
                .reportedUser(reportedUser)
                .reason(request.getReason())
                .details(request.getDetails())
                .status(Report.ReportStatus.PENDING)
                .build();

        Report savedReport = reportRepository.save(report);
        log.info("Report created with ID: {}", savedReport.getId());

        return savedReport;
    }

    /**
     * Get all reports with pagination (admin only)
     */
    public Page<Report> getAllReports(Pageable pageable) {
        return reportRepository.findAll(pageable);
    }

    /**
     * Get reports by a specific reporter (current user)
     */
    public Page<Report> getReportsByReporter(Long reporterId, Pageable pageable) {
        return reportRepository.findByReporterId(reporterId, pageable);
    }

    /**
     * Get reports by status
     */
    public Page<Report> getReportsByStatus(Report.ReportStatus status, Pageable pageable) {
        return reportRepository.findByStatus(status, pageable);
    }

    /**
     * Get pending report count
     */
    public long getPendingReportCount() {
        return reportRepository.countByStatus(Report.ReportStatus.PENDING);
    }

    /**
     * Update report status (admin only)
     */
    @Transactional
    public Report updateReportStatus(Long reportId, Report.ReportStatus status, Long adminId, String adminNotes) {
        log.info("Updating report {} status to {} by admin {}", reportId, status, adminId);

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        report.setStatus(status);
        report.setAdminNotes(adminNotes);
        report.setResolvedBy(admin);

        if (status == Report.ReportStatus.RESOLVED || status == Report.ReportStatus.DISMISSED) {
            report.setResolvedAt(java.time.LocalDateTime.now());
        }

        return reportRepository.save(report);
    }
}
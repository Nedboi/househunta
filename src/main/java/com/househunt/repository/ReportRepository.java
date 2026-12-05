package com.househunt.repository;

import com.househunt.model.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    /**
     * Find reports by status
     */
    Page<Report> findByStatus(Report.ReportStatus status, Pageable pageable);

    /**
     * Find reports by reporter
     */
    Page<Report> findByReporterId(Long reporterId, Pageable pageable);

    /**
     * Find reports on a specific property
     */
    Page<Report> findByReportedPropertyId(Long propertyId, Pageable pageable);

    /**
     * Find reports on a specific user
     */
    Page<Report> findByReportedUserId(Long userId, Pageable pageable);

    /**
     * Count pending reports
     */
    long countByStatus(Report.ReportStatus status);

    /**
     * Find recent reports
     */
    @Query("SELECT r FROM Report r WHERE r.createdAt >= :since ORDER BY r.createdAt DESC")
    List<Report> findRecentReports(@Param("since") LocalDateTime since);

    /**
     * Check if user has already reported a property
     */
    boolean existsByReporterIdAndReportedPropertyId(Long reporterId, Long propertyId);

    /**
     * Check if user has already reported another user
     */
    boolean existsByReporterIdAndReportedUserId(Long reporterId, Long reportedUserId);
}
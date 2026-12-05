package com.househunt.repository.tiktok;

import com.househunt.model.entity.tiktok.TiktokMediaAcquisitionJob;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import com.househunt.model.enums.tiktok.DownloadJobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TiktokMediaAcquisitionJobRepository extends JpaRepository<TiktokMediaAcquisitionJob, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM TiktokMediaAcquisitionJob j WHERE j.status = :status AND j.scheduledAt <= :now ORDER BY j.priority DESC, j.createdAt ASC")
    List<TiktokMediaAcquisitionJob> findPendingJobsForProcessing(@Param("status") DownloadJobStatus status,
                                                                  @Param("now") LocalDateTime now,
                                                                  Pageable pageable);

    Page<TiktokMediaAcquisitionJob> findByStatusOrderByPriorityDescCreatedAtAsc(DownloadJobStatus status, Pageable pageable);

    Page<TiktokMediaAcquisitionJob> findByJobTypeAndStatus(DownloadJobType jobType, DownloadJobStatus status, Pageable pageable);

    List<TiktokMediaAcquisitionJob> findByTargetUsernameAndStatus(String targetUsername, DownloadJobStatus status);

    Optional<TiktokMediaAcquisitionJob> findByTargetUrlAndStatus(String targetUrl, DownloadJobStatus status);

    @Query("SELECT COUNT(j) FROM TiktokMediaAcquisitionJob j WHERE j.status = :status")
    long countByStatus(@Param("status") DownloadJobStatus status);

    @Query("SELECT COUNT(j) FROM TiktokMediaAcquisitionJob j WHERE j.status = com.househunt.model.enums.tiktok.DownloadJobStatus.FAILED")
    long countFailedJobs();
}

package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.enums.hh.JobStatus;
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

@Repository
public interface AiProcessingJobRepository extends JpaRepository<AiProcessingJob, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM AiProcessingJob j WHERE j.status = :status AND j.scheduledAt <= :now ORDER BY j.priority DESC, j.createdAt ASC")
    List<AiProcessingJob> findPendingJobsForProcessing(@Param("status") JobStatus status, @Param("now") LocalDateTime now, Pageable pageable);

    Page<AiProcessingJob> findByStatusOrderByPriorityDescCreatedAtAsc(JobStatus status, Pageable pageable);
    Page<AiProcessingJob> findByJobTypeAndStatus(String jobType, JobStatus status, Pageable pageable);

    @Query("SELECT COUNT(j) FROM AiProcessingJob j WHERE j.status = :status")
    long countByStatus(@Param("status") JobStatus status);

    @Query("SELECT COUNT(j) FROM AiProcessingJob j WHERE j.status = com.househunt.model.enums.hh.JobStatus.FAILED")
    long countFailedJobs();

    @Query("SELECT COUNT(j) FROM AiProcessingJob j WHERE j.jobType = ?1")
    long countByJobType(String jobType);
}

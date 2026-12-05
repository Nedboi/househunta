package com.househunt.repository.tiktok;

import com.househunt.model.entity.tiktok.TiktokVideoProcessingJob;
import com.househunt.model.enums.tiktok.VideoProcessingJobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TiktokVideoProcessingJobRepository extends JpaRepository<TiktokVideoProcessingJob, Long> {

    @Query("SELECT j FROM TiktokVideoProcessingJob j WHERE j.status = :status AND j.scheduledAt <= :now ORDER BY j.createdAt ASC")
    List<TiktokVideoProcessingJob> findPendingJobsForProcessing(@Param("status") VideoProcessingJobStatus status,
                                                                 @Param("now") LocalDateTime now, Pageable pageable);

    Page<TiktokVideoProcessingJob> findByStatusOrderByCreatedAtAsc(VideoProcessingJobStatus status, Pageable pageable);

    Optional<TiktokVideoProcessingJob> findByMediaFileId(Long mediaFileId);

    List<TiktokVideoProcessingJob> findByMediaFileIdAndStatus(Long mediaFileId, VideoProcessingJobStatus status);

    @Query("SELECT COUNT(j) FROM TiktokVideoProcessingJob j WHERE j.status = :status")
    long countByStatus(@Param("status") VideoProcessingJobStatus status);
}

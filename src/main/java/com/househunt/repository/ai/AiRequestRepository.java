package com.househunt.repository.ai;

import com.househunt.model.entity.ai.AiRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiRequestRepository extends JpaRepository<AiRequest, Long> {

    Optional<AiRequest> findByRequestId(String requestId);

    List<AiRequest> findByTaskKeyOrderByCreatedAtDesc(String taskKey);

    @Query("SELECT r FROM AiRequest r WHERE r.status = 'FAILED' AND r.createdAt >= :since ORDER BY r.createdAt DESC")
    List<AiRequest> findFailedSince(@Param("since") java.time.LocalDateTime since);
}

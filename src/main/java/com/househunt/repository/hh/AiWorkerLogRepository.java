package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AiWorkerLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AiWorkerLogRepository extends JpaRepository<AiWorkerLog, Long> {
    List<AiWorkerLog> findByWorkerNameAndCreatedAtAfter(String workerName, LocalDateTime after);
    List<AiWorkerLog> findByStatusAndCreatedAtBefore(AiWorkerLog.LogStatus status, LocalDateTime before);
}

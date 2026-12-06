package com.househunt.repository;

import com.househunt.model.entity.AcquisitionAgentActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcquisitionAgentActivityLogRepository extends JpaRepository<AcquisitionAgentActivityLog, Long> {

    List<AcquisitionAgentActivityLog> findTop100ByOrderByCreatedAtDesc();
}
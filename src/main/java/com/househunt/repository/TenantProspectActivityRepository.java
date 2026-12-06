package com.househunt.repository;

import com.househunt.model.entity.TenantProspectActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TenantProspectActivityRepository extends JpaRepository<TenantProspectActivity, Long> {

    List<TenantProspectActivity> findByProspectIdOrderByCreatedAtDesc(Long prospectId);
}
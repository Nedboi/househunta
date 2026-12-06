package com.househunt.repository;

import com.househunt.model.entity.TenantProspectExport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TenantProspectExportRepository extends JpaRepository<TenantProspectExport, Long> {

    List<TenantProspectExport> findTop50ByOrderByCreatedAtDesc();
}
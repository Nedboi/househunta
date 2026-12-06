package com.househunt.repository;

import com.househunt.model.entity.HousingExportReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingExportReportRepository extends JpaRepository<HousingExportReport, Long> {

    List<HousingExportReport> findTop50ByOrderByCreatedAtDesc();
}
package com.househunt.repository;

import com.househunt.model.entity.HousingSourceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingSourceRecordRepository extends JpaRepository<HousingSourceRecord, Long> {

    List<HousingSourceRecord> findByLeadId(Long leadId);
}
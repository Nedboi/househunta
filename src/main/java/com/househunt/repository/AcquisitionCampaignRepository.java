package com.househunt.repository;

import com.househunt.model.entity.AcquisitionCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcquisitionCampaignRepository extends JpaRepository<AcquisitionCampaign, Long> {

    List<AcquisitionCampaign> findByIsActiveTrueOrderByNameAsc();
}
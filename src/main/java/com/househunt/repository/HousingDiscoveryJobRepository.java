package com.househunt.repository;

import com.househunt.model.entity.HousingDiscoveryJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingDiscoveryJobRepository extends JpaRepository<HousingDiscoveryJob, Long> {

    List<HousingDiscoveryJob> findTop50ByOrderByCreatedAtDesc();

    List<HousingDiscoveryJob> findByStatus(String status);
}
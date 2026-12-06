package com.househunt.repository;

import com.househunt.model.entity.HousingVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingVerificationRepository extends JpaRepository<HousingVerification, Long> {

    List<HousingVerification> findByLeadIdOrderByCreatedAtDesc(Long leadId);
}
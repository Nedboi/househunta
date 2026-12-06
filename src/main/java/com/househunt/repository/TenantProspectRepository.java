package com.househunt.repository;

import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.RentalIntent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TenantProspectRepository
        extends JpaRepository<TenantProspect, Long>, JpaSpecificationExecutor<TenantProspect> {

    Optional<TenantProspect> findBySourcePlatformAndSourceCommentId(String sourcePlatform, String sourceCommentId);

    boolean existsBySourcePlatformAndSourceCommentId(String sourcePlatform, String sourceCommentId);

    List<TenantProspect> findTop100ByOrderByCreatedAtDesc();

    long countByIntentCategory(RentalIntent intent);

    long countByDiscoveryDate(LocalDate discoveryDate);
}
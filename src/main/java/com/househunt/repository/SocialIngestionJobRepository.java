package com.househunt.repository;

import com.househunt.model.entity.SocialIngestionJob;
import com.househunt.model.enums.SocialIngestionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialIngestionJobRepository extends JpaRepository<SocialIngestionJob, Long> {

    Optional<SocialIngestionJob> findBySourceUrl(String sourceUrl);

    boolean existsBySourceUrl(String sourceUrl);

    List<SocialIngestionJob> findTop100ByOrderByCreatedAtDesc();

    List<SocialIngestionJob> findByStatus(SocialIngestionStatus status);

    long countByStatus(SocialIngestionStatus status);
}
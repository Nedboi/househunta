package com.househunt.repository.hh;

import com.househunt.model.entity.hh.ListingExtractionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListingExtractionResultRepository extends JpaRepository<ListingExtractionResult, Long> {
    List<ListingExtractionResult> findByIncomingMessageId(Long incomingMessageId);
    Page<ListingExtractionResult> findByStatus(ListingExtractionResult.ExtractionStatus status, Pageable pageable);
    @Query("SELECT COUNT(e) FROM ListingExtractionResult e WHERE e.isDuplicate = true")
    long countDuplicates();
    @Query("SELECT COUNT(e) FROM ListingExtractionResult e WHERE e.status = ?1")
    long countPendingReview(ListingExtractionResult.ExtractionStatus status);
    @Query("SELECT COUNT(e) FROM ListingExtractionResult e WHERE e.status != ?1")
    long countByStatusNotRejected(ListingExtractionResult.ExtractionStatus status);
}

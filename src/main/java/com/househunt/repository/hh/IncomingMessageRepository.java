package com.househunt.repository.hh;

import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.enums.hh.ProcessingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IncomingMessageRepository extends JpaRepository<IncomingMessage, Long> {
    boolean existsBySourceIdAndSourceMessageId(Long sourceId, String sourceMessageId);
    Page<IncomingMessage> findByProcessingStatus(ProcessingStatus status, Pageable pageable);
    Page<IncomingMessage> findByIsPropertyAdTrue(Pageable pageable);
    @Query("SELECT COUNT(m) FROM IncomingMessage m")
    long countAllMessages();

    @Query("SELECT COUNT(m) FROM IncomingMessage m WHERE m.isPropertyAd = true")
    long countPropertyAds();

    @Query(value = "SELECT COUNT(*) FROM hh_incoming_messages m WHERE JSON_EXTRACT(m.classification_details, '$.messageType') IS NOT NULL", nativeQuery = true)
    long countClassifiedAsProperty();

    @Query("SELECT COUNT(m) FROM IncomingMessage m WHERE m.rejectionReason IS NOT NULL")
    long countByRejectionReasonNotNull();
}

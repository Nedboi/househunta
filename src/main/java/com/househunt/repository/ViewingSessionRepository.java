package com.househunt.repository;

import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ViewingSessionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ViewingSessionRepository extends JpaRepository<ViewingSession, Long> {

    List<ViewingSession> findByPropertyIdOrderByScheduledDateAscStartTimeAsc(Long propertyId);

    List<ViewingSession> findByPropertyIdAndStatus(Long propertyId, ViewingSessionStatus status);

    List<ViewingSession> findByStatusOrderByScheduledDateAsc(ViewingSessionStatus status);

    List<ViewingSession> findByStatus(ViewingSessionStatus status);

    long countByPropertyId(Long propertyId);

    long countByStatus(ViewingSessionStatus status);

    List<ViewingSession> findByAgentIdOrderByScheduledDateAsc(Long agentId);

    List<ViewingSession> findByStatusIn(List<ViewingSessionStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ViewingSession s WHERE s.id = :id")
    Optional<ViewingSession> findWithLockById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ViewingSession s WHERE s.property.id = :propertyId ORDER BY s.scheduledDate ASC, s.startTime ASC")
    List<ViewingSession> findWithLockByPropertyId(@Param("propertyId") Long propertyId);
}

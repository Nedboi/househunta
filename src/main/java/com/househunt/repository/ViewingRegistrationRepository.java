package com.househunt.repository;

import com.househunt.model.entity.ViewingRegistration;
import com.househunt.model.enums.ViewingAttendanceStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ViewingRegistrationRepository extends JpaRepository<ViewingRegistration, Long> {

    List<ViewingRegistration> findByViewingSessionId(Long sessionId);

    List<ViewingRegistration> findByRenterId(Long renterId);

    Optional<ViewingRegistration> findByViewingSessionIdAndRenterId(Long sessionId, Long renterId);

    boolean existsByViewingSessionIdAndRenterId(Long sessionId, Long renterId);

    List<ViewingRegistration> findByViewingSessionIdAndRegistrationStatus(Long sessionId, ViewingRegistrationStatus status);

    long countByViewingSessionIdAndRegistrationStatus(Long sessionId, ViewingRegistrationStatus status);

    long countByRenterIdAndRegistrationStatus(Long renterId, ViewingRegistrationStatus status);

    long countByRegistrationStatus(ViewingRegistrationStatus status);

    long countByRegistrationStatusAndAttendanceStatus(ViewingRegistrationStatus registrationStatus,
                                                      ViewingAttendanceStatus attendanceStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ViewingRegistration r WHERE r.viewingSession.id = :sessionId AND r.registrationStatus = 'CONFIRMED'")
    List<ViewingRegistration> findConfirmedWithLockBySessionId(@Param("sessionId") Long sessionId);
}

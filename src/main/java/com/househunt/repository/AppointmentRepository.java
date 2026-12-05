package com.househunt.repository;

import com.househunt.model.entity.Appointment;
import com.househunt.model.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

        List<Appointment> findByTenantIdOrderByAppointmentDateDescStartTimeDesc(Long tenantId);

        List<Appointment> findByAgentIdOrderByAppointmentDateDescStartTimeDesc(Long agentId);

        List<Appointment> findByPropertyIdOrderByAppointmentDateDescStartTimeDesc(Long propertyId);

        List<Appointment> findByStatus(AppointmentStatus status);

        List<Appointment> findByAgentIdAndStatus(Long agentId, AppointmentStatus status);

        List<Appointment> findByTenantIdAndStatus(Long tenantId, AppointmentStatus status);

        @Query("SELECT a FROM Appointment a WHERE a.agent.id = :agentId AND a.appointmentDate = :date " +
                        "AND a.status NOT IN ('CANCELLED', 'NO_SHOW') ORDER BY a.startTime")
        List<Appointment> findByAgentIdAndDate(@Param("agentId") Long agentId, @Param("date") LocalDate date);

        @Query("SELECT a FROM Appointment a WHERE a.tenant.id = :tenantId AND a.appointmentDate = :date " +
                        "AND a.status NOT IN ('CANCELLED', 'NO_SHOW') ORDER BY a.startTime")
        List<Appointment> findByTenantIdAndDate(@Param("tenantId") Long tenantId, @Param("date") LocalDate date);

        @Query("SELECT a FROM Appointment a WHERE a.agent.id = :agentId AND a.appointmentDate = :date " +
                        "AND a.status NOT IN ('CANCELLED', 'NO_SHOW') " +
                        "AND ((a.startTime < :endTime AND a.endTime > :startTime))")
        List<Appointment> findConflictingAppointments(
                        @Param("agentId") Long agentId,
                        @Param("date") LocalDate date,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime);

        /**
         * Find conflicting appointments with pessimistic lock for double-booking
         * prevention
         */
        @Query("SELECT a FROM Appointment a WHERE a.agent.id = :agentId AND a.appointmentDate = :date " +
                        "AND a.status NOT IN ('CANCELLED', 'NO_SHOW') " +
                        "AND ((a.startTime < :endTime AND a.endTime > :startTime))")
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        List<Appointment> findConflictingAppointmentsWithLock(
                        @Param("agentId") Long agentId,
                        @Param("date") LocalDate date,
                        @Param("startTime") LocalTime startTime,
                        @Param("endTime") LocalTime endTime);

        @Query("SELECT COUNT(a) FROM Appointment a WHERE a.agent.id = :agentId AND a.appointmentDate = :date " +
                        "AND a.status NOT IN ('CANCELLED', 'NO_SHOW')")
        long countByAgentIdAndDate(@Param("agentId") Long agentId, @Param("date") LocalDate date);

        /**
         * Count pending appointments for a tenant (for rate limiting)
         */
        @Query("SELECT COUNT(a) FROM Appointment a WHERE a.tenant.id = :tenantId AND a.status = 'PENDING'")
        long countPendingByTenantId(@Param("tenantId") Long tenantId);

        @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date AND a.status = 'CONFIRMED' " +
                        "AND a.reminderSentAt IS NULL ORDER BY a.startTime")
        List<Appointment> findConfirmedAppointmentsForReminder(@Param("date") LocalDate date);

        @Query("SELECT a FROM Appointment a WHERE a.match.id = :matchId ORDER BY a.appointmentDate DESC")
        List<Appointment> findByMatchId(@Param("matchId") Long matchId);

        boolean existsByMatchIdAndStatusNotIn(Long matchId, List<AppointmentStatus> excludedStatuses);
}
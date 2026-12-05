package com.househunt.model.entity;

import com.househunt.model.enums.AppointmentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private SwipeMatch match;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(name = "tenant_notes", columnDefinition = "TEXT")
    private String tenantNotes;

    @Column(name = "agent_notes", columnDefinition = "TEXT")
    private String agentNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rescheduled_from")
    private Appointment rescheduledFrom;

    @Column(name = "rescheduled_reason")
    private String rescheduledReason;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "no_show_at")
    private LocalDateTime noShowAt;

    @Column(name = "reminder_sent_at")
    private LocalDateTime reminderSentAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Confirm the appointment
     */
    public void confirm() {
        this.status = AppointmentStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    /**
     * Cancel the appointment
     */
    public void cancel(String reason) {
        this.status = AppointmentStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;
    }

    /**
     * Mark appointment as completed
     */
    public void complete() {
        this.status = AppointmentStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Mark tenant as no-show
     */
    public void markNoShow() {
        this.status = AppointmentStatus.NO_SHOW;
        this.noShowAt = LocalDateTime.now();
    }

    /**
     * Reschedule to a new appointment
     */
    public Appointment reschedule(LocalDate newDate, LocalTime newStartTime, LocalTime newEndTime, String reason) {
        this.status = AppointmentStatus.RESCHEDULED;
        return Appointment.builder()
                .tenant(this.tenant)
                .agent(this.agent)
                .property(this.property)
                .match(this.match)
                .appointmentDate(newDate)
                .startTime(newStartTime)
                .endTime(newEndTime)
                .status(AppointmentStatus.PENDING)
                .tenantNotes(this.tenantNotes)
                .rescheduledFrom(this)
                .rescheduledReason(reason)
                .build();
    }

    /**
     * Check if appointment is in the past
     */
    public boolean isPast() {
        LocalDateTime appointmentDateTime = appointmentDate.atTime(endTime);
        return appointmentDateTime.isBefore(LocalDateTime.now());
    }

    /**
     * Check if appointment can be cancelled
     */
    public boolean canBeCancelled() {
        return status == AppointmentStatus.PENDING || status == AppointmentStatus.CONFIRMED;
    }

    /**
     * Check if appointment can be confirmed
     */
    public boolean canBeConfirmed() {
        return status == AppointmentStatus.PENDING;
    }
}
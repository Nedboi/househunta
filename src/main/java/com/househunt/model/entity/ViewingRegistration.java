package com.househunt.model.entity;

import com.househunt.model.enums.ViewingAttendanceStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "viewing_registrations",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_viewing_registrations_session_renter",
                        columnNames = {"viewing_session_id", "renter_id"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViewingRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viewing_session_id", nullable = false)
    private ViewingSession viewingSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "renter_id", nullable = false)
    private User renter;

    @Enumerated(EnumType.STRING)
    @Column(name = "registration_status", nullable = false)
    @Builder.Default
    private ViewingRegistrationStatus registrationStatus = ViewingRegistrationStatus.CONFIRMED;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false)
    @Builder.Default
    private ViewingAttendanceStatus attendanceStatus = ViewingAttendanceStatus.PENDING;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "attendance_verified_at")
    private LocalDateTime attendanceVerifiedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Check if the registration is confirmed.
     */
    public boolean isConfirmed() {
        return registrationStatus == ViewingRegistrationStatus.CONFIRMED;
    }

    /**
     * Check if the registration is cancelled.
     */
    public boolean isCancelled() {
        return registrationStatus == ViewingRegistrationStatus.CANCELLED;
    }

    /**
     * Check if attendance has been recorded.
     */
    public boolean isAttendanceSet() {
        return attendanceStatus != ViewingAttendanceStatus.PENDING;
    }

    /**
     * Mark the registration as cancelled.
     */
    public void cancel() {
        this.registrationStatus = ViewingRegistrationStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
    }

    /**
     * Record attendance for the registration.
     */
    public void markAttendance(ViewingAttendanceStatus status) {
        this.attendanceStatus = status;
        this.attendanceVerifiedAt = LocalDateTime.now();
    }
}

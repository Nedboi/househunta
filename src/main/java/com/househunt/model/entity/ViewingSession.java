package com.househunt.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.househunt.model.enums.ViewingSessionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "viewing_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViewingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    @JsonIgnore
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    @JsonIgnore
    private Agent agent;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "meeting_location")
    private String meetingLocation;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "capacity")
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private ViewingSessionStatus status = ViewingSessionStatus.OPEN;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Check if the session's scheduled slot is in the past.
     */
    public boolean isPast() {
        return scheduledDate.atTime(endTime).isBefore(LocalDateTime.now());
    }

    /**
     * Check if the session is in the OPEN status.
     */
    public boolean isOpen() {
        return status == ViewingSessionStatus.OPEN;
    }

    /**
     * Check whether a given number of confirmed registrations exceeds capacity.
     */
    public boolean isFull(int confirmedCount) {
        return capacity != null && confirmedCount >= capacity;
    }
}

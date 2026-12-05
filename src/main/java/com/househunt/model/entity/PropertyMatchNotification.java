package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * In-app notification row for swipe/match events (liked, new match, declined).
 */
@Entity
@Table(name = "property_match_notifications", indexes = {
        @Index(name = "idx_pmn_user_read", columnList = "user_id,is_read"),
        @Index(name = "idx_pmn_match", columnList = "match_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyMatchNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "match_id")
    private Long matchId;

    @Column(name = "property_id")
    private Long propertyId;

    @Column(name = "type", length = 40)
    private String type;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
package com.househunt.model.entity;

import com.househunt.model.enums.HousingVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Human verification decision for a property lead. */
@Entity
@Table(name = "housing_verifications", indexes = {
        @Index(name = "idx_housing_verification_lead", columnList = "lead_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private HousingVerificationStatus status;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
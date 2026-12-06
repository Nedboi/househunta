package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Activity history for a prospect (discovery, review, outreach, conversion). */
@Entity
@Table(name = "tenant_prospect_activities", indexes = {
        @Index(name = "idx_prospect_activity_prospect", columnList = "prospect_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantProspectActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prospect_id", nullable = false)
    private Long prospectId;

    @Column(name = "type", length = 60)
    private String type;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Preserves the source URL for a specific collected field. */
@Entity
@Table(name = "housing_source_records", indexes = {
        @Index(name = "idx_housing_source_lead", columnList = "lead_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingSourceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lead_id", nullable = false)
    private Long leadId;

    @Column(name = "field_name", length = 80)
    private String fieldName;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "raw_value", length = 1000)
    private String rawValue;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
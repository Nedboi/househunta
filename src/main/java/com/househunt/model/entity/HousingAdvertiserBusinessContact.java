package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** A publicly advertised business contact for an advertiser (never private data). */
@Entity
@Table(name = "housing_advertiser_business_contacts", indexes = {
        @Index(name = "idx_housing_contact_advertiser", columnList = "advertiser_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingAdvertiserBusinessContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advertiser_id", nullable = false)
    private Long advertiserId;

    @Column(name = "contact_type", length = 40)
    private String contactType;

    @Column(name = "contact_value", length = 300)
    private String contactValue;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
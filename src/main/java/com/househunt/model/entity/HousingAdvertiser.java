package com.househunt.model.entity;

import com.househunt.model.enums.HousingAdvertiserType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** A property advertiser (public business identity only). */
@Entity
@Table(name = "housing_advertisers", indexes = {
        @Index(name = "idx_housing_advertiser_username", columnList = "public_username")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingAdvertiser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_username", length = 150)
    private String publicUsername;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "business_name", length = 200)
    private String businessName;

    @Enumerated(EnumType.STRING)
    @Column(name = "advertiser_type", length = 30)
    @Builder.Default
    private HousingAdvertiserType advertiserType = HousingAdvertiserType.UNKNOWN;

    @Column(name = "source_platform", length = 50)
    private String sourcePlatform;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
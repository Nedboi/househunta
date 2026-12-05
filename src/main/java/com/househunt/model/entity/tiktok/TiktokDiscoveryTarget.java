package com.househunt.model.entity.tiktok;

import com.househunt.model.enums.tiktok.DiscoveryProvider;
import com.househunt.model.enums.tiktok.DiscoveryStatus;
import com.househunt.model.enums.tiktok.DiscoveryTargetType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_tiktok_discovery_targets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiktokDiscoveryTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    private DiscoveryTargetType targetType;

    @Column(name = "target_value", nullable = false, length = 2000)
    private String targetValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 30)
    @Builder.Default
    private DiscoveryProvider provider = DiscoveryProvider.MANUAL;

    @Column(name = "region_code", length = 10)
    private String regionCode;

    @Column(name = "date_from")
    private LocalDate dateFrom;

    @Column(name = "date_to")
    private LocalDate dateTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private DiscoveryStatus status = DiscoveryStatus.PENDING;

    @Column(name = "videos_found", nullable = false)
    @Builder.Default
    private Integer videosFound = 0;

    @Column(name = "videos_downloaded", nullable = false)
    @Builder.Default
    private Integer videosDownloaded = 0;

    @Column(name = "last_cursor", length = 500)
    private String lastCursor;

    @Column(name = "next_cursor", length = 500)
    private String nextCursor;

    @Column(name = "has_more", nullable = false)
    @Builder.Default
    private Boolean hasMore = false;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "researched_at")
    private LocalDateTime researchedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

package com.househunt.model.entity.hh;

import com.househunt.model.enums.hh.SeoArticleStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_location_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "slug", length = 300, unique = true)
    private String slug;

    @Column(name = "meta_title", length = 300)
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "h1_heading", length = 300)
    private String h1Heading;

    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "property_type", length = 100)
    private String propertyType;

    @Column(name = "transaction_type", length = 50)
    private String transactionType;

    @Column(name = "property_count")
    @Builder.Default
    private Integer propertyCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private SeoArticleStatus status = SeoArticleStatus.DRAFT;

    @Column(name = "ai_generated", nullable = false)
    @Builder.Default
    private Boolean aiGenerated = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

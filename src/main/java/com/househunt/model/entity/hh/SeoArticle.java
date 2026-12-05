package com.househunt.model.entity.hh;

import com.househunt.model.enums.hh.SeoArticleStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_seo_articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeoArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_id")
    private Long propertyId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "slug", length = 300, unique = true)
    private String slug;

    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "excerpt", length = 500)
    private String excerpt;

    @Column(name = "focus_keyword", length = 200)
    private String focusKeyword;

    @Column(name = "meta_title", length = 300)
    private String metaTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "og_title", length = 300)
    private String ogTitle;

    @Column(name = "og_description", columnDefinition = "TEXT")
    private String ogDescription;

    @Column(name = "canonical_url", length = 500)
    private String canonicalUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private SeoArticleStatus status = SeoArticleStatus.DRAFT;

    @Column(name = "ai_generated", nullable = false)
    @Builder.Default
    private Boolean aiGenerated = true;

    @Column(name = "confidence_score", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal confidenceScore;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;
}

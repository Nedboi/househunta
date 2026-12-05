package com.househunt.model.entity.hh;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_seo_metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeoMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_id", nullable = false, unique = true)
    private Long propertyId;

    @Column(name = "slug", length = 300, unique = true)
    private String slug;

    @Column(name = "seo_title", length = 300)
    private String seoTitle;

    @Column(name = "meta_description", columnDefinition = "TEXT")
    private String metaDescription;

    @Column(name = "h1_heading", length = 300)
    private String h1Heading;

    @Column(name = "property_description_seo", columnDefinition = "TEXT")
    private String propertyDescriptionSeo;

    @Column(name = "canonical_url", length = 500)
    private String canonicalUrl;

    @Column(name = "og_title", length = 300)
    private String ogTitle;

    @Column(name = "og_description", columnDefinition = "TEXT")
    private String ogDescription;

    @Column(name = "og_image_url", length = 500)
    private String ogImageUrl;

    @Column(name = "structured_data_json", columnDefinition = "TEXT")
    private String structuredDataJson;

    @Column(name = "location_keywords", columnDefinition = "JSON")
    private String locationKeywords;

    @Column(name = "internal_links_json", columnDefinition = "TEXT")
    private String internalLinksJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

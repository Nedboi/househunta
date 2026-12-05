package com.househunt.model.entity.hh;

import com.househunt.model.enums.hh.SocialPlatform;
import com.househunt.model.enums.hh.SocialPostStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_social_posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_id")
    private Long propertyId;

    @Column(name = "account_id")
    private Long accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    private SocialPlatform platform;

    @Enumerated(EnumType.STRING)
    @Column(name = "post_type", length = 20)
    @Builder.Default
    private PostType postType = PostType.FEED;

    @Column(name = "caption", columnDefinition = "TEXT")
    private String caption;

    @Column(name = "headline", length = 500)
    private String headline;

    @Column(name = "hashtags", columnDefinition = "JSON")
    private String hashtags;

    @Column(name = "call_to_action", length = 255)
    private String callToAction;

    @Column(name = "media_urls_json", columnDefinition = "TEXT")
    private String mediaUrlsJson;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "posted", nullable = false)
    @Builder.Default
    private Boolean posted = false;

    @Column(name = "external_post_id", length = 255)
    private String externalPostId;

    @Column(name = "external_post_url", length = 500)
    private String externalPostUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private SocialPostStatus status = SocialPostStatus.DRAFT;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum PostType {
        FEED,
        STORY,
        VIDEO
    }
}

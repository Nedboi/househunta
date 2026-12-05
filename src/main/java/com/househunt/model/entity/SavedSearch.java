package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "saved_searches", indexes = {
        @Index(name = "idx_saved_searches_tenant", columnList = "tenant_id"),
        @Index(name = "idx_saved_searches_active", columnList = "is_active, notify_new_matches")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_saved_search_tenant"))
    private User tenant;

    @Column(name = "search_name", length = 200)
    private String searchName;

    @Column(name = "search_criteria", nullable = false, columnDefinition = "JSON")
    private String searchCriteria;

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Builder.Default
    @Column(name = "notify_new_matches")
    private Boolean notifyNewMatches = false;

    @Column(name = "last_notified_at")
    private LocalDateTime lastNotifiedAt;

    @Builder.Default
    @Column(name = "result_count")
    private Integer resultCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
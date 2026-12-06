package com.househunt.model.entity;

import com.househunt.model.enums.AcquisitionKeywordCategory;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** A managed search keyword / phrase (shared acquisition infrastructure). */
@Entity
@Table(name = "acquisition_keywords", uniqueConstraints = {
        @UniqueConstraint(name = "uk_acq_keyword_phrase", columnNames = { "phrase" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcquisitionKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phrase", nullable = false, length = 200)
    private String phrase;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private AcquisitionKeywordCategory category;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
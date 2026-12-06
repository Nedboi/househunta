package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A searchable neighbourhood (shared acquisition infrastructure). Supports
 * alternative spellings/aliases and soft disable.
 */
@Entity
@Table(name = "acquisition_neighbourhoods", uniqueConstraints = {
        @UniqueConstraint(name = "uk_acq_neighbourhood_name_city", columnNames = { "name", "city" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcquisitionNeighbourhood {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "city", nullable = false, length = 30)
    private com.househunt.model.enums.AcquisitionCity city;

    @Column(name = "lga", length = 120)
    private String lga;

    /** JSON array of alternative spellings / search aliases. */
    @Column(name = "aliases", columnDefinition = "JSON")
    private String aliases;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
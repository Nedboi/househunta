package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tenant_preferred_locations", uniqueConstraints = @UniqueConstraint(columnNames = { "tenant_id",
        "location_id" }), indexes = {
                @Index(name = "idx_tenant_location_tenant", columnList = "tenant_id"),
                @Index(name = "idx_tenant_location_location", columnList = "location_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantPreferredLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantProfile tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
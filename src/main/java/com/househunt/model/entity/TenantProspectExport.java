package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Generated CSV export record for user acquisition. */
@Entity
@Table(name = "tenant_prospect_exports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantProspectExport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_type", length = 60)
    private String reportType;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "row_count")
    private Integer rowCount;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
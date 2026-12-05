package com.househunt.model.entity.hh;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_listing_extraction_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListingExtractionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incoming_message_id", nullable = false)
    private Long incomingMessageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incoming_message_id", insertable = false, updatable = false)
    @JsonIgnore
    private IncomingMessage incomingMessage;

    @Column(name = "agent_acquisition_id")
    private Long agentAcquisitionId;

    @Column(name = "ai_provider_used", length = 100)
    private String aiProviderUsed;

    @Column(name = "raw_extraction_json", columnDefinition = "TEXT")
    private String rawExtractionJson;

    @Column(name = "confidence_score", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal confidenceScore;

    @Column(name = "overall_confidence", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal overallConfidence;

    @Column(name = "extracted_fields", columnDefinition = "JSON")
    private String extractedFields;

    @Column(name = "property_type_extracted", length = 100)
    private String propertyTypeExtracted;

    @Column(name = "transaction_type_extracted", length = 50)
    private String transactionTypeExtracted;

    @Column(name = "bedrooms_extracted")
    private Integer bedroomsExtracted;

    @Column(name = "bathrooms_extracted", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal bathroomsExtracted;

    @Column(name = "price_extracted", columnDefinition = "DECIMAL(16,2)")
    private BigDecimal priceExtracted;

    @Column(name = "currency_extracted", length = 10)
    private String currencyExtracted;

    @Column(name = "location_extracted", columnDefinition = "JSON")
    private String locationExtracted;

    @Column(name = "validation_issues", columnDefinition = "JSON")
    private String validationIssues;

    @Column(name = "is_duplicate", nullable = false)
    @Builder.Default
    private Boolean isDuplicate = false;

    @Column(name = "duplicate_of_listing_id")
    private Long duplicateOfListingId;

    @Column(name = "duplicate_confidence", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal duplicateConfidence;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    @Builder.Default
    private ExtractionStatus status = ExtractionStatus.EXTRACTED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum ExtractionStatus {
        EXTRACTED,
        VALIDATED,
        PENDING_REVIEW,
        REJECTED
    }
}

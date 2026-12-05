package com.househunt.model.entity.hh;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.househunt.model.enums.hh.MessageType;
import com.househunt.model.enums.hh.ProcessingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "hh_incoming_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncomingMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id", nullable = false)
    @JsonIgnore
    private AcquisitionSource source;

    @Column(name = "source_message_id", nullable = false, length = 255)
    private String sourceMessageId;

    @Column(name = "sender_phone_e164", length = 20)
    private String senderPhoneE164;

    @Column(name = "message_text", columnDefinition = "TEXT")
    private String messageText;

    @Column(name = "message_timestamp")
    private LocalDateTime messageTimestamp;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "classification_status", length = 20)
    @Builder.Default
    private ClassificationStatus classificationStatus = ClassificationStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", length = 30)
    private MessageType messageType;

    @Column(name = "classification_confidence", columnDefinition = "DECIMAL(5,2)")
    private java.math.BigDecimal classificationConfidence;

    @Column(name = "classification_details", columnDefinition = "JSON")
    private String classificationDetails;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false, length = 30)
    @Builder.Default
    private ProcessingStatus processingStatus = ProcessingStatus.PENDING;

    @Column(name = "is_property_ad", nullable = false)
    @Builder.Default
    private Boolean isPropertyAd = false;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "incomingMessage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MessageAttachment> attachments;

    @JsonIgnore
    @OneToMany(mappedBy = "incomingMessage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ListingExtractionResult> extractionResults;

    public enum ClassificationStatus {
        PENDING,
        CLASSIFIED,
        FAILED
    }
}

package com.househunt.model.entity.hh;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_listing_source_links")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ListingSourceLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_id", nullable = false)
    private Long propertyId;

    @Column(name = "incoming_message_id", nullable = false)
    private Long incomingMessageId;

    @Column(name = "extraction_result_id")
    private Long extractionResultId;

    @Column(name = "link_confidence", columnDefinition = "DECIMAL(5,2)")
    private BigDecimal linkConfidence;

    @Column(name = "linked_at")
    private LocalDateTime linkedAt;
}

package com.househunt.model.entity.hh;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "hh_ai_sources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcquisitionSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_name", nullable = false, length = 200)
    private String sourceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 50)
    private SourceType sourceType;

    @Column(name = "whatsapp_number", length = 20)
    private String whatsappNumber;

    @Column(name = "group_identifier", length = 100)
    private String groupIdentifier;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "config_json", columnDefinition = "TEXT")
    private String configJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "source", fetch = FetchType.LAZY)
    private List<IncomingMessage> incomingMessages;

    public enum SourceType {
        WHATSAPP_GROUP,
        WHATSAPP_CHANNEL,
        WHATSAPP_DM,
        AGENT_SUBMISSION,
        MANUAL_FORWARD
    }
}

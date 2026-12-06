package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A reusable, branded message template with {{variable}} placeholders.
 */
@Entity
@Table(name = "whatsapp_message_templates", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wa_template_key_lang", columnNames = { "template_key", "language" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppMessageTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_key", length = 100, nullable = false)
    private String templateKey;

    @Column(name = "template_name", length = 150)
    private String templateName;

    @Column(name = "language", length = 10)
    @Builder.Default
    private String language = "en";

    @Column(name = "category", length = 30)
    @Builder.Default
    private String category = "UTILITY";

    @Column(name = "body", columnDefinition = "TEXT", nullable = false)
    private String body;

    @Column(name = "variables", columnDefinition = "JSON")
    private String variables;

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
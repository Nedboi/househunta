package com.househunt.model.entity.hh;

import com.househunt.model.entity.Agent;
import com.househunt.model.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_agent_acquisitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentAcquisition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private Agent agent;

    @Column(name = "whatsapp_number_e164", nullable = false, length = 20)
    private String whatsappNumberE164;

    @Column(name = "username", unique = true, length = 100)
    private String username;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "company_name", length = 200)
    private String companyName;

    @Column(name = "email", length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "acquisition_source", length = 20)
    @Builder.Default
    private AcquisitionOrigin acquisitionSource = AcquisitionOrigin.WHATSAPP;

    @Column(name = "first_seen_at")
    private LocalDateTime firstSeenAt;

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 30)
    @Builder.Default
    private AccountStatus accountStatus = AccountStatus.PROVISIONED;

    @Column(name = "activation_token", unique = true, length = 255)
    private String activationToken;

    @Column(name = "activation_expires_at")
    private LocalDateTime activationExpiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "invited_via", length = 20)
    @Builder.Default
    private InvitedVia invitedVia = InvitedVia.ADMIN_QUEUE;

    @Column(name = "invitation_sent_at")
    private LocalDateTime invitationSentAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public enum AcquisitionOrigin {
        WHATSAPP,
        MANUAL,
        IMPORT
    }

    public enum AccountStatus {
        PROVISIONED,
        PENDING_ACTIVATION,
        ACTIVATED,
        REJECTED
    }

    public enum InvitedVia {
        WHATSAPP,
        EMAIL,
        ADMIN_QUEUE
    }
}

package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "login_attempts", indexes = {
        @Index(name = "idx_login_attempts_user", columnList = "user_id"),
        @Index(name = "idx_login_attempts_email", columnList = "email"),
        @Index(name = "idx_login_attempts_ip", columnList = "ip_address"),
        @Index(name = "idx_login_attempts_time", columnList = "attempted_at"),
        @Index(name = "idx_login_attempts_success", columnList = "success, attempted_at"),
        @Index(name = "idx_login_attempts_brute_force", columnList = "email, ip_address, success, attempted_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_login_attempts_user"))
    private User user;

    @Column(nullable = false)
    private String email;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(nullable = false)
    @Builder.Default
    private Boolean success = false;

    @Column(name = "failure_reason", length = 100)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "attempted_at", nullable = false, updatable = false)
    private LocalDateTime attemptedAt;

    public LoginAttempt(String email, String ipAddress, String userAgent, Boolean success, String failureReason) {
        this.email = email;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.success = success;
        this.failureReason = failureReason;
    }

    public LoginAttempt(User user, String email, String ipAddress, String userAgent, Boolean success,
            String failureReason) {
        this.user = user;
        this.email = email;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.success = success;
        this.failureReason = failureReason;
    }
}
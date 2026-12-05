package com.househunt.service;

import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * SECURITY FIX SEC-03: Login attempt tracking and account lockout service
 * Prevents brute force attacks by tracking failed login attempts and locking
 * accounts
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginAttemptService {

    private final UserRepository userRepository;

    @Value("${security.max-login-attempts:5}")
    private int maxLoginAttempts;

    @Value("${security.lockout-duration-minutes:30}")
    private int lockoutDurationMinutes;

    /**
     * Check if account is locked due to too many failed login attempts
     */
    public boolean isAccountLocked(User user) {
        if (user.getLockedUntil() == null) {
            return false;
        }

        if (user.getLockedUntil().isBefore(LocalDateTime.now())) {
            // Lock has expired, reset attempts
            return false;
        }

        return true;
    }

    /**
     * Record a failed login attempt and lock account if threshold exceeded
     */
    @Transactional
    public void recordFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() + 1 : 1;
        user.setFailedLoginAttempts(attempts);
        user.setLastFailedLoginAt(LocalDateTime.now());

        if (attempts >= maxLoginAttempts) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
            log.warn("Account locked for user {} after {} failed login attempts", user.getId(), attempts);
        }

        userRepository.save(user);
    }

    /**
     * Reset failed login attempts on successful login
     */
    @Transactional
    public void onSuccessfulLogin(User user) {
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastFailedLoginAt(null);
        userRepository.save(user);
        log.debug("Reset login attempts for user {}", user.getId());
    }

    /**
     * Manually unlock an account (admin function)
     */
    @Transactional
    public void unlockAccount(User user) {
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        log.info("Account unlocked for user {}", user.getId());
    }

    /**
     * Get remaining attempts before lockout
     */
    public int getRemainingAttempts(User user) {
        int attempts = user.getFailedLoginAttempts() != null ? user.getFailedLoginAttempts() : 0;
        return Math.max(0, maxLoginAttempts - attempts);
    }
}
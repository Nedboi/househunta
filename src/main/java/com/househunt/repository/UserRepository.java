package com.househunt.repository;

import com.househunt.model.entity.User;
import com.househunt.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByWhatsappNumber(String whatsappNumber);

    boolean existsByEmail(String email);

    List<User> findByRole(UserRole role);

    List<User> findByIsActiveTrue();

    long countByIsActiveTrueAndIsDeletedFalse();

    long countByRole(String role);

    long countByCreatedAtAfter(java.time.LocalDateTime date);

    org.springframework.data.domain.Page<User> findAllByIsDeletedFalse(
            org.springframework.data.domain.Pageable pageable);
}

package com.househunt.repository;

import com.househunt.model.entity.WhatsAppCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsAppCredentialRepository extends JpaRepository<WhatsAppCredential, Long> {

    Optional<WhatsAppCredential> findTop1ByOrderByIdAsc();
}
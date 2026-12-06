package com.househunt.repository;

import com.househunt.model.entity.WhatsAppContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsAppContactRepository extends JpaRepository<WhatsAppContact, Long> {

    Optional<WhatsAppContact> findByUserId(Long userId);

    Optional<WhatsAppContact> findByWhatsappNumber(String whatsappNumber);

    boolean existsByUserId(Long userId);
}
package com.househunt.repository;

import com.househunt.model.entity.WhatsAppMessageTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WhatsAppMessageTemplateRepository extends JpaRepository<WhatsAppMessageTemplate, Long> {

    Optional<WhatsAppMessageTemplate> findByTemplateKeyAndLanguage(String templateKey, String language);

    boolean existsByTemplateKeyAndLanguage(String templateKey, String language);
}
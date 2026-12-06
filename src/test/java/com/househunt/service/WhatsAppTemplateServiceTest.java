package com.househunt.service;

import com.househunt.repository.WhatsAppMessageTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WhatsAppTemplateServiceTest {

    @Mock
    private WhatsAppMessageTemplateRepository templateRepository;

    @InjectMocks
    private WhatsAppTemplateService templateService;

    @Test
    void rendersVariablesFromDefaults() {
        when(templateRepository.existsByTemplateKeyAndLanguage("welcome", "en")).thenReturn(false);
        when(templateRepository.findByTemplateKeyAndLanguage("welcome", "en")).thenReturn(Optional.empty());

        String body = templateService.render("welcome", Map.of("name", "Ada", "platform_url", "https://househunta.com.ng"));

        assertNotNull(body);
        assertTrue(body.contains("Ada"));
        assertTrue(body.contains("https://househunta.com.ng"));
        assertFalse(body.contains("{{name}}"));
    }

    @Test
    void unknownTemplateReturnsNull() {
        when(templateRepository.findByTemplateKeyAndLanguage("nope", "en")).thenReturn(Optional.empty());
        assertNull(templateService.render("nope", Map.of()));
    }
}
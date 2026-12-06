package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.User;
import com.househunt.model.enums.WhatsAppNotificationType;
import com.househunt.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WhatsAppNotificationServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private WhatsAppContactRepository contactRepository;
    @Mock private UserNotificationPreferenceRepository preferenceRepository;
    @Mock private WhatsAppNotificationRepository notificationRepository;
    @Mock private WhatsAppNotificationQueueRepository queueRepository;
    @Mock private WhatsAppTemplateService templateService;
    @Mock private WhatsAppRecipientRouter recipientRouter;
    @Mock private PropertyRepository propertyRepository;
    @Mock private TenantProfileRepository tenantProfileRepository;
    @Mock private LandlordProfileRepository landlordProfileRepository;
    @Mock private ObjectMapper objectMapper;
    @Mock private WhatsAppAdminSettingsService adminSettingsService;

    @InjectMocks
    private WhatsAppNotificationService service;

    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "whatsappEnabled", true);
        ReflectionTestUtils.setField(service, "platformUrl", "https://househunta.com.ng");
        user = User.builder().id(1L).email("a@b.com").whatsappNumber("2348012345678")
                .whatsappOptIn(true).whatsappOptOut(false).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(contactRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(preferenceRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(adminSettingsService.isEventEnabled(any())).thenReturn(true);
        when(notificationRepository.existsByEventId(anyString())).thenReturn(false);
        when(queueRepository.existsByEventId(anyString())).thenReturn(false);
        when(tenantProfileRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(landlordProfileRepository.findByUserId(1L)).thenReturn(Optional.empty());
    }

    @Test
    void queuesWhenOptedIn() {
        boolean queued = service.notify(WhatsAppNotificationType.WELCOME, 1L, "welcome", Map.of(), null, null, null);
        assertTrue(queued);
        verify(queueRepository, times(1)).save(any());
    }

    @Test
    void suppressesWhenOptedOut() {
        user.setWhatsappOptOut(true);
        boolean queued = service.notify(WhatsAppNotificationType.WELCOME, 1L, "welcome", Map.of(), null, null, null);
        assertFalse(queued);
        verify(queueRepository, never()).save(any());
    }

    @Test
    void suppressesWhenPreferenceDisabled() {
        com.househunt.model.entity.UserNotificationPreference pref =
                com.househunt.model.entity.UserNotificationPreference.builder()
                        .user(user).whatsappEnabled(false).build();
        when(preferenceRepository.findByUserId(1L)).thenReturn(Optional.of(pref));
        boolean queued = service.notify(WhatsAppNotificationType.WELCOME, 1L, "welcome", Map.of(), null, null, null);
        assertFalse(queued);
        verify(queueRepository, never()).save(any());
    }

    @Test
    void deduplicatesExistingEvent() {
        when(notificationRepository.existsByEventId(anyString())).thenReturn(true);
        boolean queued = service.notify(WhatsAppNotificationType.WELCOME, 1L, "welcome", Map.of(), null, null, null);
        assertFalse(queued);
        verify(queueRepository, never()).save(any());
    }
}
package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.WhatsAppNotification;
import com.househunt.model.enums.WhatsAppDeliveryStatus;
import com.househunt.model.enums.WhatsAppNotificationType;
import com.househunt.repository.WhatsAppContactRepository;
import com.househunt.repository.WhatsAppNotificationQueueRepository;
import com.househunt.repository.WhatsAppNotificationRepository;
import com.househunt.service.WhatsAppAdminSettingsService;
import com.househunt.service.WhatsAppNotificationQueueProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin WhatsApp management: analytics, message history, retry and global
 * event-type switches. ADMIN role only (enforced in SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/admin/whatsapp")
@RequiredArgsConstructor
public class WhatsAppAdminController {

    private final WhatsAppNotificationRepository notificationRepository;
    private final WhatsAppNotificationQueueRepository queueRepository;
    private final WhatsAppContactRepository contactRepository;
    private final WhatsAppAdminSettingsService settingsService;
    private final WhatsAppNotificationQueueProcessor queueProcessor;
    private final com.househunt.service.WhatsAppCredentialService credentialService;

    @GetMapping("/analytics")
    public ApiResponse<Map<String, Object>> analytics() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalMessages", notificationRepository.count());
        out.put("sent", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.SENT));
        out.put("delivered", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.DELIVERED));
        out.put("read", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.READ));
        out.put("failed", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.FAILED));
        out.put("pending", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.QUEUED)
                + notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.PENDING));
        out.put("suppressed", notificationRepository.countByDeliveryStatus(WhatsAppDeliveryStatus.SUPPRESSED));
        out.put("queuedJobs", queueRepository.count());
        out.put("totalWhatsappUsers", contactRepository.count());
        out.put("activeWhatsappContacts", contactRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getWhatsappVerified())
                        && Boolean.TRUE.equals(c.getWhatsappNotificationsEnabled())).count());
        out.put("disabledEvents", settingsService.disabledEvents());
        return ApiResponse.success(out);
    }

    @GetMapping("/messages")
    public ApiResponse<List<WhatsAppNotification>> messages(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        Specification<WhatsAppNotification> spec = (root, q, cb) -> cb.conjunction();
        List<org.springframework.data.jpa.domain.Specification<WhatsAppNotification>> parts = new ArrayList<>();

        if (status != null && !status.isBlank()) {
            WhatsAppDeliveryStatus s = WhatsAppDeliveryStatus.valueOf(status);
            parts.add((root, q, cb) -> cb.equal(root.get("deliveryStatus"), s));
        }
        if (type != null && !type.isBlank()) {
            WhatsAppNotificationType t = WhatsAppNotificationType.valueOf(type);
            parts.add((root, q, cb) -> cb.equal(root.get("notificationType"), t));
        }
        if (phone != null && !phone.isBlank()) {
            parts.add((root, q, cb) -> cb.like(root.get("recipientPhone"), "%" + phone + "%"));
        }
        if (from != null && !from.isBlank()) {
            LocalDateTime f = LocalDateTime.parse(from + "T00:00:00");
            parts.add((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), f));
        }
        if (to != null && !to.isBlank()) {
            LocalDateTime t = LocalDateTime.parse(to + "T23:59:59");
            parts.add((root, q, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), t));
        }
        spec = parts.stream().reduce(spec, Specification::and);

        return ApiResponse.success(notificationRepository.findAll(spec,
                Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @PostMapping("/messages/{id}/retry")
    public ApiResponse<Map<String, Object>> retry(@PathVariable Long id) {
        WhatsAppNotification n = notificationRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Notification not found"));
        queueProcessor.retry(n);
        return ApiResponse.success(Map.of("retried", true, "id", id));
    }

    @PutMapping("/settings")
    public ApiResponse<Map<String, Object>> settings(@RequestBody Map<String, Boolean> body) {
        body.forEach((key, enabled) -> {
            try {
                settingsService.setEventEnabled(WhatsAppNotificationType.valueOf(key), enabled);
            } catch (IllegalArgumentException ignored) {
            }
        });
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("disabledEvents", settingsService.disabledEvents());
        return ApiResponse.success(out);
    }

    /** Get WhatsApp Cloud credentials (secrets masked). */
    @GetMapping("/credentials")
    public ApiResponse<com.househunt.dto.whatsapp.WhatsAppCredentialDto> credentials() {
        return ApiResponse.success(credentialService.toDto());
    }

    /** Save WhatsApp Cloud credentials. Blank/masked secrets are preserved. */
    @PutMapping("/credentials")
    public ApiResponse<com.househunt.dto.whatsapp.WhatsAppCredentialDto> saveCredentials(
            @RequestBody com.househunt.dto.whatsapp.WhatsAppCredentialDto dto) {
        return ApiResponse.success(credentialService.save(dto));
    }
}
package com.househunt.controller.hh;

import com.househunt.dto.hh.WhatsAppWebhookPayload;
import com.househunt.model.entity.hh.AcquisitionSource;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.entity.hh.MessageAttachment;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.repository.hh.AcquisitionSourceRepository;
import com.househunt.repository.hh.IncomingMessageRepository;
import com.househunt.repository.hh.MessageAttachmentRepository;
import com.househunt.service.hh.AiOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/hh-intelligence/whatsapp")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppIntakeController {

    private final AcquisitionSourceRepository sourceRepository;
    private final IncomingMessageRepository messageRepository;
    private final MessageAttachmentRepository attachmentRepository;
    private final AiOrchestrator orchestrator;

    @PostMapping("/webhook/{sourceId}")
    public ResponseEntity<?> receiveWebhook(
            @PathVariable String sourceId,
            @RequestBody WhatsAppWebhookPayload payload,
            @RequestHeader("X-Hub-Signature-256") Optional<String> signature) {

        Optional<AcquisitionSource> sourceOpt = sourceRepository.findById(Long.parseLong(sourceId));
        if (sourceOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Source not found");
        }
        AcquisitionSource source = sourceOpt.get();

        if (!source.getIsActive()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Source is inactive");
        }

        IncomingMessage message = IncomingMessage.builder()
                .source(source)
                .sourceMessageId(payload.getSourceMessageId())
                .senderPhoneE164(normalizePhone(payload.getSenderPhone()))
                .messageText(payload.getMessageText())
                .messageTimestamp(payload.getMessageTimestamp() != null ? payload.getMessageTimestamp() : LocalDateTime.now())
                .receivedAt(LocalDateTime.now())
                .classificationStatus(IncomingMessage.ClassificationStatus.PENDING)
                .processingStatus(ProcessingStatus.PENDING)
                .isPropertyAd(false)
                .build();

        try {
            message = messageRepository.save(message);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Duplicate message: " + payload.getSourceMessageId());
        }

        if (payload.getAttachments() != null) {
            List<MessageAttachment> attachments = new ArrayList<>();
            for (WhatsAppWebhookPayload.AttachmentPayload att : payload.getAttachments()) {
                MessageAttachment attachment = MessageAttachment.builder()
                        .incomingMessage(message)
                        .attachmentType(resolveAttachmentType(att.getType()))
                        .fileUrl(att.getUrl())
                        .fileSizeBytes(att.getFileSizeBytes())
                        .mimeType(att.getMimeType())
                        .sha256Hash(att.getSha256Hash())
                        .displayOrder(attachments.size())
                        .build();
                attachments.add(attachment);
            }
            attachmentRepository.saveAll(attachments);
        }

        orchestrator.enqueueClassificationJob(message.getId());

        return ResponseEntity.ok().body("{\"message\": \"Message received\", \"messageId\": " + message.getId() + "}");
    }

    @PostMapping("/webhook/manual")
    public ResponseEntity<?> receiveManualForward(@RequestBody WhatsAppWebhookPayload payload) {
        return receiveWebhook("1", payload, Optional.empty());
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) return null;
        String cleaned = phone.replaceAll("[^0-9]", "");
        if (cleaned.startsWith("234") && cleaned.length() == 14) {
            return "+" + cleaned;
        }
        if (cleaned.startsWith("0") && cleaned.length() == 11) {
            return "+234" + cleaned.substring(1);
        }
        if (cleaned.startsWith("234") && cleaned.length() == 13) {
            return "+" + cleaned;
        }
        return phone;
    }

    private MessageAttachment.AttachmentType resolveAttachmentType(String type) {
        if (type == null) return MessageAttachment.AttachmentType.IMAGE;
        return switch (type.toLowerCase()) {
            case "video" -> MessageAttachment.AttachmentType.VIDEO;
            case "document", "pdf", "doc", "docx" -> MessageAttachment.AttachmentType.DOCUMENT;
            default -> MessageAttachment.AttachmentType.IMAGE;
        };
    }
}

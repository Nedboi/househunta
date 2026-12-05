package com.househunt.dto.hh;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhatsAppWebhookPayload {
    private String sourceId;
    private String sourceMessageId;
    private String senderPhone;
    private String messageText;
    private LocalDateTime messageTimestamp;
    private List<AttachmentPayload> attachments;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentPayload {
        private String url;
        private String mimeType;
        private Long fileSizeBytes;
        private String sha256Hash;
        private String type;
    }
}

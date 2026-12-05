package com.househunt.service.hh;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.hh.ClassificationResult;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.enums.hh.MessageType;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.repository.hh.IncomingMessageRepository;
import com.househunt.repository.hh.AiProcessingJobRepository;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.model.entity.hh.AiWorkerLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageClassificationWorker {

    private final AiClientService aiClientService;
    private final IncomingMessageRepository messageRepository;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final ObjectMapper objectMapper;

    public void process(IncomingMessage message, AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            Map<String, String> variables = new HashMap<>();
            variables.put("message_text", message.getMessageText() != null ? message.getMessageText() : "N/A");
            variables.put("source_group", message.getSource().getDisplayName() != null ? message.getSource().getDisplayName() : "Unknown");

            ClassificationResult result = aiClientService.callAiProviderForStructuredOutput(
                    "message_classification", variables, ClassificationResult.class);

            message.setMessageType(resolveMessageType(result.getMessageType()));
            message.setClassificationConfidence(result.getConfidence() != null ? result.getConfidence() : BigDecimal.ZERO);
            message.setClassificationDetails(toJsonString(result));
            message.setIsPropertyAd(result.getIsPropertyAd() != null ? result.getIsPropertyAd() : false);

            if (result.getIsPropertyAd()) {
                message.setClassificationStatus(IncomingMessage.ClassificationStatus.CLASSIFIED);
                message.setProcessingStatus(ProcessingStatus.CLASSIFIED);
            } else {
                message.setClassificationStatus(IncomingMessage.ClassificationStatus.CLASSIFIED);
                message.setProcessingStatus(ProcessingStatus.REJECTED);
                message.setRejectionReason(result.getReason() != null ? result.getReason() : "Non-property message");
            }

            messageRepository.save(message);

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("MessageClassificationWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("Classified as " + result.getMessageType() + " (confidence: " + result.getConfidence() + "%)")
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

        } catch (Exception e) {
            log.error("Classification failed for message {}: {}", message.getId(), e.getMessage(), e);
            message.setClassificationStatus(IncomingMessage.ClassificationStatus.FAILED);
            message.setProcessingStatus(ProcessingStatus.FAILED);
            messageRepository.save(message);

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("MessageClassificationWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

            throw new RuntimeException("Classification failed", e);
        }
    }

    private MessageType resolveMessageType(String type) {
        if (type == null) return MessageType.NON_PROPERTY;
        try {
            return MessageType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            if (type.toLowerCase().contains("rent")) return MessageType.RENTAL;
            if (type.toLowerCase().contains("sale") || type.toLowerCase().contains("sell")) return MessageType.SALE;
            if (type.toLowerCase().contains("short")) return MessageType.SHORTLET;
            if (type.toLowerCase().contains("commercial")) return MessageType.COMMERCIAL;
            if (type.toLowerCase().contains("land")) return MessageType.LAND;
            if (type.toLowerCase().contains("develop")) return MessageType.DEVELOPMENT;
            if (type.toLowerCase().contains("management")) return MessageType.PROPERTY_MANAGEMENT;
            return MessageType.NON_PROPERTY;
        }
    }

    private String toJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}

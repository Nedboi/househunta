package com.househunt.service.hh;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.hh.ExtractionResult;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.entity.hh.ListingExtractionResult;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.repository.hh.AiProcessingJobRepository;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.repository.hh.IncomingMessageRepository;
import com.househunt.repository.hh.ListingExtractionResultRepository;
import com.househunt.model.entity.hh.AiWorkerLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyExtractionWorker {

    private final AiClientService aiClientService;
    private final IncomingMessageRepository messageRepository;
    private final ListingExtractionResultRepository extractionResultRepository;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final ObjectMapper objectMapper;
    @Autowired
    private ObjectProvider<AiOrchestrator> orchestratorProvider;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            IncomingMessage message = messageRepository.findById(job.getIncomingMessageId())
                    .orElseThrow(() -> new RuntimeException("Message not found: " + job.getIncomingMessageId()));

            message.setProcessingStatus(ProcessingStatus.PROCESSING);
            messageRepository.save(message);

            Map<String, String> variables = new HashMap<>();
            variables.put("message_text", message.getMessageText() != null ? message.getMessageText() : "N/A");
            variables.put("sender_phone", message.getSenderPhoneE164() != null ? message.getSenderPhoneE164() : "N/A");
            variables.put("source_group", message.getSource().getDisplayName() != null ? message.getSource().getDisplayName() : "Unknown");
            variables.put("timestamp", message.getMessageTimestamp() != null ? message.getMessageTimestamp().toString() : "N/A");

            ExtractionResult result = aiClientService.callAiProviderForStructuredOutput(
                    "property_extraction", variables, ExtractionResult.class);

            ListingExtractionResult extractionResult = ListingExtractionResult.builder()
                    .incomingMessageId(message.getId())
                    .agentAcquisitionId(job.getAgentAcquisitionId())
                    .aiProviderUsed("OpenAI")
                    .confidenceScore(result.getOverallConfidence() != null ? result.getOverallConfidence() : BigDecimal.ZERO)
                    .overallConfidence(result.getOverallConfidence() != null ? result.getOverallConfidence() : BigDecimal.ZERO)
                    .extractedFields(toJsonString(result))
                    .propertyTypeExtracted(result.getProperty() != null ? result.getProperty().getPropertyType() : null)
                    .transactionTypeExtracted(result.getProperty() != null ? result.getProperty().getTransactionType() : null)
                    .bedroomsExtracted(result.getProperty() != null ? result.getProperty().getBedrooms() : null)
                    .bathroomsExtracted(result.getProperty() != null ? result.getProperty().getBathrooms() : null)
                    .priceExtracted(result.getFinancial() != null ? result.getFinancial().getPrice() : null)
                    .currencyExtracted(result.getFinancial() != null ? result.getFinancial().getCurrency() : "NGN")
                    .locationExtracted(result.getLocation() != null ? toJsonString(result.getLocation()) : null)
                    .status(ListingExtractionResult.ExtractionStatus.EXTRACTED)
                    .build();

            extractionResult = extractionResultRepository.save(extractionResult);

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("PropertyExtractionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("Extracted property: " + result.getProperty().getTitle() +
                            " (confidence: " + result.getOverallConfidence() + "%)")
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

            message.setProcessingStatus(ProcessingStatus.EXTRACTION_DONE);
            messageRepository.save(message);

            orchestratorProvider.getObject().enqueueDuplicateCheckJob(extractionResult.getId());

        } catch (Exception e) {
            log.error("Extraction failed for job {}: {}", job.getId(), e.getMessage(), e);
            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("PropertyExtractionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("Extraction failed", e);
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

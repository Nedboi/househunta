package com.househunt.service.hh;

import com.househunt.dto.hh.ExtractionResult;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.entity.hh.ListingExtractionResult;
import com.househunt.repository.hh.AiWorkerLogRepository;
import com.househunt.repository.hh.IncomingMessageRepository;
import com.househunt.repository.hh.ListingExtractionResultRepository;
import com.househunt.repository.hh.ListingSourceLinkRepository;
import com.househunt.repository.PropertyRepository;
import com.househunt.repository.hh.AiSettingRepository;
import com.househunt.repository.hh.AiProcessingJobRepository;
import com.househunt.model.entity.hh.AiWorkerLog;
import com.househunt.model.entity.Property;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DuplicateDetectionWorker {

    private final ListingExtractionResultRepository extractionResultRepository;
    private final PropertyRepository propertyRepository;
    private final ListingSourceLinkRepository sourceLinkRepository;
    private final AiSettingRepository aiSettingRepository;
    private final IncomingMessageRepository messageRepository;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final ObjectMapper objectMapper;
    @Autowired
    private ObjectProvider<AiOrchestrator> orchestratorProvider;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            ListingExtractionResult extraction = extractionResultRepository.findById(job.getExtractionResultId())
                    .orElseThrow(() -> new RuntimeException("Extraction result not found: " + job.getExtractionResultId()));

            IncomingMessage message = messageRepository.findById(extraction.getIncomingMessageId())
                    .orElseThrow(() -> new RuntimeException("Message not found"));

            String thresholdStr = aiSettingRepository.getSettingValue("duplicate_detection_threshold", "0.80");
            BigDecimal threshold = new BigDecimal(thresholdStr);

            boolean isDuplicate = false;
            Long existingPropertyId = null;
            BigDecimal confidence = BigDecimal.ZERO;

            List<Property> existingProperties = propertyRepository.findAllActiveAndAvailable();

            for (Property existing : existingProperties) {
                BigDecimal similarity = calculateSimilarity(extraction, existing, message);
                if (similarity.compareTo(threshold) >= 0 && similarity.compareTo(confidence) > 0) {
                    isDuplicate = true;
                    existingPropertyId = existing.getId();
                    confidence = similarity;
                }
            }

            extraction.setIsDuplicate(isDuplicate);
            extraction.setDuplicateConfidence(confidence);
            extraction.setDuplicateOfListingId(existingPropertyId);
            extractionResultRepository.save(extraction);

            if (isDuplicate) {
                log.info("Duplicate detected: extraction {} matches property {}",
                        extraction.getId(), existingPropertyId);
            }

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("DuplicateDetectionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("Duplicate check: " + (isDuplicate ? "DUPLICATE (confidence " + confidence + ")" : "UNIQUE"))
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

            orchestratorProvider.getObject().enqueueValidationJob(extraction.getId());

        } catch (Exception e) {
            log.error("Duplicate detection failed for job {}: {}", job.getId(), e.getMessage(), e);
            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("DuplicateDetectionWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("Duplicate detection failed", e);
        }
    }

    private BigDecimal calculateSimilarity(ListingExtractionResult extraction, Property existing, IncomingMessage message) {
        int matches = 0;
        int total = 0;

        try {
            ExtractionResult er = objectMapper.readValue(extraction.getExtractedFields(), ExtractionResult.class);

            if (er.getLocation() != null && er.getLocation().getCity() != null) {
                total++;
                if (er.getLocation().getCity().equalsIgnoreCase(existing.getCity())) matches++;
            }
            if (er.getLocation() != null && er.getLocation().getState() != null) {
                total++;
                if (er.getLocation().getState().equalsIgnoreCase(existing.getState())) matches++;
            }

            if (er.getProperty() != null && er.getProperty().getBedrooms() != null) {
                total++;
                if (er.getProperty().getBedrooms().equals(existing.getBedrooms())) matches++;
            }

            if (er.getFinancial() != null && er.getFinancial().getPrice() != null) {
                total++;
                if (er.getFinancial().getPrice().compareTo(existing.getRentAmount()) == 0) matches++;
            }

            String agentPhone = er.getAgent() != null ? er.getAgent().getPhone() : null;
            if (agentPhone != null && message.getSenderPhoneE164() != null) {
                total++;
                if (agentPhone.equals(message.getSenderPhoneE164())) matches++;
            }

        } catch (Exception e) {
            log.debug("Could not calculate detailed similarity: {}", e.getMessage());
        }

        if (total == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf((double) matches / total);
    }

}

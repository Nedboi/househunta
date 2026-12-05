package com.househunt.service.hh;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.hh.ExtractionResult;
import com.househunt.dto.hh.ValidationResult;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.ListingExtractionResult;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.repository.hh.*;
import com.househunt.model.entity.hh.AiWorkerLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataValidationWorker {

    private final ListingExtractionResultRepository extractionResultRepository;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final IncomingMessageRepository messageRepository;
    private final ObjectMapper objectMapper;
    @Autowired
    private ObjectProvider<AiOrchestrator> orchestratorProvider;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            ListingExtractionResult extraction = extractionResultRepository.findById(job.getExtractionResultId())
                    .orElseThrow(() -> new RuntimeException("Extraction result not found: " + job.getExtractionResultId()));

            ExtractionResult er = objectMapper.readValue(extraction.getExtractedFields(), ExtractionResult.class);

            ValidationResult validation = validateExtraction(er, extraction);

            List<String> issues = new ArrayList<>();
            if (!validation.getErrors().isEmpty()) {
                issues.addAll(validation.getErrors());
            }
            if (!validation.getWarnings().isEmpty()) {
                issues.addAll(validation.getWarnings());
            }

            extraction.setValidationIssues(objectMapper.writeValueAsString(issues));

            if (validation.isRequiresAdminReview() || !validation.getErrors().isEmpty()
                    || extraction.getOverallConfidence().compareTo(java.math.BigDecimal.valueOf(0.50)) < 0) {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.PENDING_REVIEW);
            } else if (!validation.getErrors().isEmpty()) {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.REJECTED);
            } else {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.VALIDATED);
            }

            extractionResultRepository.save(extraction);

            messageRepository.findById(extraction.getIncomingMessageId()).ifPresent(msg -> {
                msg.setProcessingStatus(ProcessingStatus.VALIDATED);
                messageRepository.save(msg);
            });

            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("DataValidationWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.SUCCESS)
                    .message("Validation: " + validation.getErrors().size() + " errors, " +
                            validation.getWarnings().size() + " warnings, review=" + validation.isRequiresAdminReview())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());

            if (extraction.getStatus() == ListingExtractionResult.ExtractionStatus.VALIDATED) {
                orchestratorProvider.getObject().enqueuePublishJob(extraction.getId());
            }

        } catch (Exception e) {
            log.error("Validation failed for job {}: {}", job.getId(), e.getMessage(), e);
            workerLogRepository.save(AiWorkerLog.builder()
                    .workerName("DataValidationWorker")
                    .jobId(job.getId())
                    .status(AiWorkerLog.LogStatus.FAILURE)
                    .message(e.getMessage())
                    .executionTimeMs((int) (System.currentTimeMillis() - startTime))
                    .build());
            throw new RuntimeException("Validation failed", e);
        }
    }

    private ValidationResult validateExtraction(ExtractionResult er, ListingExtractionResult extraction) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> flags = new ArrayList<>();
        boolean requiresAdminReview = false;

        if (er.getProperty() == null) {
            errors.add("Property information missing");
        } else {
            if (er.getProperty().getTitle() == null || er.getProperty().getTitle().isBlank()) {
                warnings.add("Property title missing");
            }
            if (er.getProperty().getPropertyType() == null) {
                warnings.add("Property type not specified");
            }
            if (er.getProperty().getBedrooms() == null || er.getProperty().getBedrooms() < 0) {
                warnings.add("Bedroom count not specified");
            }
            if (er.getProperty().getBathrooms() == null || er.getProperty().getBathrooms().compareTo(java.math.BigDecimal.ZERO) < 0) {
                warnings.add("Bathroom count not specified");
            }
        }

        if (er.getFinancial() == null || er.getFinancial().getPrice() == null) {
            errors.add("Asking price is required");
            requiresAdminReview = true;
        } else {
            if (er.getFinancial().getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                errors.add("Price must be greater than zero");
                requiresAdminReview = true;
            }
        }

        if (er.getLocation() == null) {
            errors.add("Location information missing");
            requiresAdminReview = true;
        } else {
            if (er.getLocation().getCity() == null || er.getLocation().getCity().isBlank()) {
                errors.add("City is required");
                requiresAdminReview = true;
            }
            if (er.getLocation().getState() == null || er.getLocation().getState().isBlank()) {
                errors.add("State is required");
                requiresAdminReview = true;
            }
        }

        if (extraction.getIsDuplicate() != null && extraction.getIsDuplicate()) {
            flags.add("Marked as duplicate of property " + extraction.getDuplicateOfListingId());
        }

        if (er.getProperty() != null && er.getProperty().getTransactionType() != null && er.getProperty().getTransactionType().toLowerCase().contains("fake")) {
            flags.add("Suspicious transaction type detected");
            requiresAdminReview = true;
        }

        return ValidationResult.builder()
                .passed(errors.isEmpty())
                .errors(errors)
                .warnings(warnings)
                .flags(flags)
                .requiresAdminReview(requiresAdminReview)
                .build();
    }
}

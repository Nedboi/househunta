package com.househunt.controller.hh;

import com.househunt.model.entity.hh.AcquisitionSource;
import com.househunt.model.entity.hh.AgentAcquisition;
import com.househunt.model.entity.hh.AiProcessingJob;
import com.househunt.model.entity.hh.AiWorkerLog;
import com.househunt.model.entity.hh.IncomingMessage;
import com.househunt.model.entity.hh.ListingExtractionResult;
import com.househunt.model.entity.hh.SeoArticle;
import com.househunt.model.entity.hh.SocialPost;
import com.househunt.model.enums.hh.JobStatus;
import com.househunt.model.enums.hh.ProcessingStatus;
import com.househunt.repository.hh.*;
import com.househunt.service.hh.AiOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/hh-intelligence")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class HhIntelligenceController {

    private final IncomingMessageRepository messageRepository;
    private final ListingExtractionResultRepository extractionResultRepository;
    private final AgentAcquisitionRepository agentAcquisitionRepository;
    private final AiProcessingJobRepository jobRepository;
    private final AiWorkerLogRepository workerLogRepository;
    private final AcquisitionSourceRepository sourceRepository;
    private final SocialPostRepository socialPostRepository;
    private final SeoArticleRepository seoArticleRepository;
    private final ListingSourceLinkRepository sourceLinkRepository;
    private final AiSettingRepository aiSettingRepository;
    private final AiOrchestrator orchestrator;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMessagesReceived", messageRepository.countAllMessages());
        stats.put("totalPropertyAdsDetected", messageRepository.countPropertyAds());
        stats.put("totalListingsImported", extractionResultRepository.countByStatusNotRejected(ListingExtractionResult.ExtractionStatus.REJECTED));
        stats.put("totalPublishedListings", sourceLinkRepository.countDistinctPropertyIds());
        stats.put("totalPendingApproval", extractionResultRepository.countPendingReview(ListingExtractionResult.ExtractionStatus.PENDING_REVIEW));
        stats.put("totalRejected", messageRepository.countByRejectionReasonNotNull());
        stats.put("totalDuplicates", extractionResultRepository.countDuplicates());
        stats.put("totalAgentsAutoRegistered", agentAcquisitionRepository.count());
        stats.put("totalSeoArticles", seoArticleRepository.count());
        stats.put("totalSocialPostsPublished", socialPostRepository.countByStatusPublished());
        stats.put("totalFailedJobs", jobRepository.countByStatus(JobStatus.FAILED));
        stats.put("queueStatus", getQueueStatus());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/sources")
    public ResponseEntity<List<Map<String, Object>>> getSources() {
        List<AcquisitionSource> sources = sourceRepository.findAll();
        List<Map<String, Object>> result = sources.stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.getId(),
                        "name", s.getSourceName(),
                        "type", s.getSourceType().name(),
                        "whatsappNumber", s.getWhatsappNumber(),
                        "isActive", s.getIsActive(),
                        "createdAt", s.getCreatedAt()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sources")
    public ResponseEntity<AcquisitionSource> createSource(@RequestBody AcquisitionSource source) {
        source.setCreatedAt(LocalDateTime.now());
        source.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(sourceRepository.save(source));
    }

    @PutMapping("/sources/{id}")
    public ResponseEntity<AcquisitionSource> updateSource(@PathVariable Long id, @RequestBody AcquisitionSource source) {
        AcquisitionSource existing = sourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Source not found"));
        existing.setSourceName(source.getSourceName());
        existing.setSourceType(source.getSourceType());
        existing.setWhatsappNumber(source.getWhatsappNumber());
        existing.setGroupIdentifier(source.getGroupIdentifier());
        existing.setDisplayName(source.getDisplayName());
        existing.setIsActive(source.getIsActive());
        existing.setConfigJson(source.getConfigJson());
        existing.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(sourceRepository.save(existing));
    }

    @GetMapping("/messages")
    public ResponseEntity<List<Map<String, Object>>> getMessages(
            @RequestParam(required = false) ProcessingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        List<IncomingMessage> messages;

        if (status != null) {
            messages = messageRepository.findByProcessingStatus(status, pageable).getContent();
        } else {
            messages = messageRepository.findAll(pageable).getContent();
        }

        List<Map<String, Object>> result = messages.stream()
                .map(this::messageToMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity<Map<String, Object>> getMessageDetail(@PathVariable Long id) {
        IncomingMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        return ResponseEntity.ok(messageToMap(message));
    }

    @PostMapping("/messages/{id}/approve")
    public ResponseEntity<?> approveMessage(@PathVariable Long id) {
        IncomingMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getIsPropertyAd()) {
            throw new IllegalStateException("Message is not a property advertisement");
        }

        message.setProcessingStatus(ProcessingStatus.VALIDATED);
        messageRepository.save(message);

        // Find or create extraction result and trigger publishing
        Optional<ListingExtractionResult> extractionOpt = extractionResultRepository
                .findByIncomingMessageId(id).stream().findFirst();
        if (extractionOpt.isPresent()) {
            ListingExtractionResult extraction = extractionOpt.get();
            extraction.setStatus(ListingExtractionResult.ExtractionStatus.VALIDATED);
            extractionResultRepository.save(extraction);
            orchestrator.enqueuePublishJob(extraction.getId());
        }

        return ResponseEntity.ok(Map.of("status", "approved"));
    }

    @PostMapping("/messages/{id}/reject")
    public ResponseEntity<?> rejectMessage(@PathVariable Long id,
                                            @RequestParam String reason) {
        IncomingMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setProcessingStatus(ProcessingStatus.REJECTED);
        message.setRejectionReason(reason);
        messageRepository.save(message);
        return ResponseEntity.ok(Map.of("status", "rejected"));
    }

    @PostMapping("/messages/{id}/reprocess")
    public ResponseEntity<?> reprocessMessage(@PathVariable Long id) {
        IncomingMessage message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setProcessingStatus(ProcessingStatus.PENDING);
        message.setClassificationStatus(IncomingMessage.ClassificationStatus.PENDING);
        messageRepository.save(message);
        orchestrator.enqueueClassificationJob(message.getId());
        return ResponseEntity.ok(Map.of("status", "reprocessing"));
    }

    @PostMapping("/messages/{id}/merge")
    public ResponseEntity<?> mergeMessages(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long targetId = body.get("targetMessageId");
        IncomingMessage source = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Source message not found"));
        messageRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("Target message not found"));

        source.setProcessingStatus(ProcessingStatus.REJECTED);
        source.setRejectionReason("Merged into message " + targetId);
        messageRepository.save(source);

        return ResponseEntity.ok(Map.of("status", "merged", "targetId", targetId));
    }

    @GetMapping("/extractions")
    public ResponseEntity<List<Map<String, Object>>> getExtractions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<ListingExtractionResult> extractions = extractionResultRepository.findAll(pageable).getContent();
        List<Map<String, Object>> result = extractions.stream()
                .map(this::extractionToMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/extractions/{id}")
    public ResponseEntity<Map<String, Object>> getExtractionDetail(@PathVariable Long id) {
        ListingExtractionResult extraction = extractionResultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Extraction not found"));
        return ResponseEntity.ok(extractionToMap(extraction));
    }

    @GetMapping("/agents")
    public ResponseEntity<List<Map<String, Object>>> getAgentAcquisitions() {
        List<AgentAcquisition> acquisitions = agentAcquisitionRepository.findAll();
        List<Map<String, Object>> result = acquisitions.stream()
                .map(a -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", a.getId());
                    m.put("whatsappNumber", a.getWhatsappNumberE164());
                    m.put("username", a.getUsername());
                    m.put("firstName", a.getFirstName());
                    m.put("lastName", a.getLastName());
                    m.put("companyName", a.getCompanyName());
                    m.put("email", a.getEmail());
                    m.put("accountStatus", a.getAccountStatus().name());
                    m.put("userId", a.getUser() != null ? a.getUser().getId() : null);
                    m.put("agentId", a.getAgent() != null ? a.getAgent().getId() : null);
                    m.put("firstSeenAt", a.getFirstSeenAt());
                    m.put("invitedVia", a.getInvitedVia().name());
                    return m;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/agents/{id}/activate")
    public ResponseEntity<?> activateAgent(@PathVariable Long id) {
        AgentAcquisition acquisition = agentAcquisitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent acquisition not found"));
        acquisition.setAccountStatus(AgentAcquisition.AccountStatus.ACTIVATED);
        agentAcquisitionRepository.save(acquisition);
        return ResponseEntity.ok(Map.of("status", "activated"));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<Map<String, Object>>> getJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<AiProcessingJob> jobs = jobRepository.findAll(pageable).getContent();
        List<Map<String, Object>> result = jobs.stream()
                .map(j -> Map.<String, Object>of(
                        "id", j.getId(),
                        "jobType", j.getJobType(),
                        "status", j.getStatus().name(),
                        "priority", j.getPriority(),
                        "attemptCount", j.getAttemptCount(),
                        "maxAttempts", j.getMaxAttempts(),
                        "errorMessage", j.getErrorMessage(),
                        "scheduledAt", j.getScheduledAt(),
                        "startedAt", j.getStartedAt(),
                        "completedAt", j.getCompletedAt()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/jobs/{id}/retry")
    public ResponseEntity<?> retryJob(@PathVariable Long id) {
        orchestrator.retryJob(id);
        return ResponseEntity.ok(Map.of("status", "retry_queued"));
    }

    @GetMapping("/workers")
    public ResponseEntity<List<Map<String, Object>>> getWorkerStatus() {
        List<Map<String, Object>> workers = new ArrayList<>();
        String[] workerNames = {"MessageClassificationWorker", "AgentOnboardingWorker",
                "PropertyExtractionWorker", "DuplicateDetectionWorker",
                "DataValidationWorker", "ListingPublishingAgent",
                "SeoIntelligenceWorker", "SocialMediaDistributionWorker"};

        for (String workerName : workerNames) {
            List<AiWorkerLog> recentLogs = workerLogRepository
                    .findByWorkerNameAndCreatedAtAfter(workerName, LocalDateTime.now().minusHours(24));

            long successJobs = recentLogs.stream()
                    .filter(l -> l.getStatus() == AiWorkerLog.LogStatus.SUCCESS)
                    .count();
            long failedJobs = recentLogs.stream()
                    .filter(l -> l.getStatus() == AiWorkerLog.LogStatus.FAILURE)
                    .count();

            Map<String, Object> worker = new HashMap<>();
            worker.put("name", workerName);
            worker.put("description", getWorkerDescription(workerName));
            worker.put("status", "ACTIVE");
            worker.put("jobsCompleted", successJobs);
            worker.put("failedJobs", failedJobs);
            worker.put("averageProcessingTimeMs", recentLogs.stream()
                    .mapToInt(AiWorkerLog::getExecutionTimeMs)
                    .average().orElse(0.0));
            worker.put("currentQueue", jobRepository.countByJobType(workerName));
            worker.put("lastExecution", recentLogs.stream()
                    .map(AiWorkerLog::getCreatedAt)
                    .max(Comparator.naturalOrder())
                    .orElse(null));

            workers.add(worker);
        }

        return ResponseEntity.ok(workers);
    }

    @PostMapping("/workers/{name}/pause")
    public ResponseEntity<?> pauseWorker(@PathVariable String name) {
        return ResponseEntity.ok(Map.of("status", "Worker pause is managed via job queue"));
    }

    @PostMapping("/workers/{name}/resume")
    public ResponseEntity<?> resumeWorker(@PathVariable String name) {
        return ResponseEntity.ok(Map.of("status", "Worker resumed"));
    }

    @GetMapping("/social-posts")
    public ResponseEntity<List<Map<String, Object>>> getSocialPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<SocialPost> posts = socialPostRepository.findAll(pageable).getContent();
        List<Map<String, Object>> result = posts.stream()
                .map(p -> Map.<String, Object>of(
                        "id", p.getId(),
                        "propertyId", p.getPropertyId(),
                        "platform", p.getPlatform().name(),
                        "status", p.getStatus().name(),
                        "scheduledAt", p.getScheduledAt(),
                        "posted", p.getPosted(),
                        "externalPostId", p.getExternalPostId(),
                        "caption", p.getCaption() != null ? p.getCaption().substring(0, Math.min(p.getCaption().length(), 100)) : ""
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/seo-articles")
    public ResponseEntity<List<Map<String, Object>>> getSeoArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<SeoArticle> articles = seoArticleRepository.findAll(pageable).getContent();
        List<Map<String, Object>> result = articles.stream()
                .map(a -> Map.<String, Object>of(
                        "id", a.getId(),
                        "title", a.getTitle(),
                        "slug", a.getSlug(),
                        "propertyId", a.getPropertyId(),
                        "status", a.getStatus().name(),
                        "createdAt", a.getCreatedAt(),
                        "publishedAt", a.getPublishedAt()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/logs")
    public ResponseEntity<List<Map<String, Object>>> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<AiWorkerLog> logs = workerLogRepository.findAll(pageable).getContent();
        List<Map<String, Object>> result = logs.stream()
                .map(l -> Map.<String, Object>of(
                        "id", l.getId(),
                        "workerName", l.getWorkerName(),
                        "jobId", l.getJobId(),
                        "status", l.getStatus().name(),
                        "message", l.getMessage(),
                        "executionTimeMs", l.getExecutionTimeMs(),
                        "createdAt", l.getCreatedAt()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/settings")
    public ResponseEntity<List<Map<String, Object>>> getSettings() {
        List<Map<String, Object>> result = new ArrayList<>();
        aiSettingRepository.findAll().forEach(s -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", s.getId());
            item.put("settingKey", s.getSettingKey());
            item.put("settingValue", s.getSettingValue());
            item.put("settingType", s.getSettingType());
            item.put("description", s.getDescription());
            item.put("category", s.getCategory());
            result.add(item);
        });
        return ResponseEntity.ok(result);
    }

    @PutMapping("/settings/{key}")
    public ResponseEntity<?> updateSetting(@PathVariable String key, @RequestBody Map<String, String> body) {
        Optional<com.househunt.model.entity.hh.AiSetting> settingOpt = aiSettingRepository.findBySettingKey(key);
        if (settingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        com.househunt.model.entity.hh.AiSetting setting = settingOpt.get();
        setting.setSettingValue(body.get("settingValue"));
        aiSettingRepository.save(setting);
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    private Map<String, Object> messageToMap(IncomingMessage m) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", m.getId());
        map.put("sourceId", m.getSource() != null ? m.getSource().getId() : null);
        map.put("sourceName", m.getSource() != null ? m.getSource().getDisplayName() : null);
        map.put("sourceMessageId", m.getSourceMessageId());
        map.put("senderPhone", m.getSenderPhoneE164());
        map.put("messageText", m.getMessageText());
        map.put("messageTimestamp", m.getMessageTimestamp());
        map.put("receivedAt", m.getReceivedAt());
        map.put("messageType", m.getMessageType() != null ? m.getMessageType().name() : null);
        map.put("classificationConfidence", m.getClassificationConfidence());
        map.put("processingStatus", m.getProcessingStatus().name());
        map.put("isPropertyAd", m.getIsPropertyAd());
        map.put("rejectionReason", m.getRejectionReason());
        return map;
    }

    private Map<String, Object> extractionToMap(ListingExtractionResult e) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", e.getId());
        map.put("incomingMessageId", e.getIncomingMessageId());
        map.put("agentAcquisitionId", e.getAgentAcquisitionId());
        map.put("confidenceScore", e.getConfidenceScore());
        map.put("overallConfidence", e.getOverallConfidence());
        map.put("extractedFields", e.getExtractedFields());
        map.put("propertyType", e.getPropertyTypeExtracted());
        map.put("transactionType", e.getTransactionTypeExtracted());
        map.put("bedrooms", e.getBedroomsExtracted());
        map.put("price", e.getPriceExtracted());
        map.put("currency", e.getCurrencyExtracted());
        map.put("isDuplicate", e.getIsDuplicate());
        map.put("status", e.getStatus().name());
        return map;
    }

    private String getWorkerDescription(String name) {
        return switch (name) {
            case "MessageClassificationWorker" -> "Classifies incoming WhatsApp messages as property ads or non-property";
            case "AgentOnboardingWorker" -> "Identifies or auto-registers agents from WhatsApp numbers";
            case "PropertyExtractionWorker" -> "Extracts structured property data from WhatsApp ad text";
            case "DuplicateDetectionWorker" -> "Detects and links duplicate property listings";
            case "DataValidationWorker" -> "Validates extracted property data quality";
            case "ListingPublishingAgent" -> "Publishes validated listings to HouseHunta platform";
            case "SeoIntelligenceWorker" -> "Generates SEO metadata and articles for listings";
            case "SocialMediaDistributionWorker" -> "Creates and publishes social media content for listings";
            default -> "HH Intelligence Worker";
        };
    }

    private Map<String, Object> getQueueStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("pending", jobRepository.countByStatus(JobStatus.PENDING));
        status.put("processing", jobRepository.countByStatus(JobStatus.PROCESSING));
        status.put("completed", jobRepository.countByStatus(JobStatus.COMPLETED));
        status.put("failed", jobRepository.countByStatus(JobStatus.FAILED));
        return status;
    }
}

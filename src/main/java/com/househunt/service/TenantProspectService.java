package com.househunt.service;

import com.househunt.dto.acquisition.RentalIntentResult;
import com.househunt.model.entity.*;
import com.househunt.model.enums.*;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates the User Acquisition Agent: comment ingestion, dedup, rental
 * intent classification, lead scoring, campaign attribution and review.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantProspectService {

    private final TenantProspectRepository prospectRepository;
    private final TenantProspectActivityRepository activityRepository;
    private final AcquisitionNeighbourhoodRepository neighbourhoodRepository;
    private final AcquisitionCampaignRepository campaignRepository;
    private final AcquisitionAgentActivityLogRepository activityLogRepository;
    private final RentalIntentClassifier classifier;
    private final ProspectLeadScoringService scoringService;

    @Value("${acquisition.prospects.retention-days:365}")
    private int retentionDays;

    @Transactional
    public TenantProspect ingest(TenantProspect p) {
        if (p.getSourcePlatform() != null && p.getSourceCommentId() != null
                && prospectRepository.existsBySourcePlatformAndSourceCommentId(p.getSourcePlatform(), p.getSourceCommentId())) {
            TenantProspect existing = prospectRepository
                    .findBySourcePlatformAndSourceCommentId(p.getSourcePlatform(), p.getSourceCommentId()).get();
            activity(existing.getId(), "DUPLICATE", "Duplicate comment from same platform/comment id.");
            return existing;
        }

        if (p.getDiscoveryDate() == null)
            p.setDiscoveryDate(LocalDate.now());

        RentalIntentResult c = classifier.classify(p.getCommentText(), neighbourhoodNames());
        p.setIntentCategory(c.getIntent());
        p.setConfidence(c.getConfidence());
        p.setReason(c.getReason());
        if (p.getCity() == null) p.setCity(c.getCity());
        if (p.getNeighbourhood() == null) p.setNeighbourhood(c.getNeighbourhood());
        if (p.getPropertyType() == null) p.setPropertyType(c.getPropertyType());
        if (p.getBedrooms() == null) p.setBedrooms(c.getBedrooms());
        if (p.getBudget() == null) p.setBudget(c.getBudget());
        if (p.getUrgency() == null) p.setUrgency(c.getUrgency());
        if (p.getRentalTimeframe() == null) p.setRentalTimeframe(c.getTimeframe());

        p.setLeadScore(scoringService.score(p));
        if (p.getCampaignId() == null) p.setCampaignId(resolveCampaign(p.getCity(), p.getPropertyType()));
        if (p.getDataRetentionExpiry() == null)
            p.setDataRetentionExpiry(LocalDate.now().plusDays(retentionDays));
        if (p.getReviewStatus() == null) p.setReviewStatus(ProspectReviewStatus.PENDING);
        if (p.getOutreachPermission() == null) p.setOutreachPermission(false);

        TenantProspect saved = prospectRepository.save(p);
        activity(saved.getId(), "DISCOVERED",
                "Classified as " + saved.getIntentCategory() + " (score " + saved.getLeadScore() + ").");
        activityLog("INFO", "Prospect discovered: " + saved.getIntentCategory() + " score=" + saved.getLeadScore());
        return saved;
    }

    @Transactional
    public TenantProspect importComment(Map<String, Object> body) {
        TenantProspect p = new TenantProspect();
        p.setPublicUsername(str(body.get("publicUsername")));
        p.setDisplayName(str(body.get("displayName")));
        p.setSourcePlatform(str(body.get("sourcePlatform")));
        p.setSourceVideoUrl(str(body.get("sourceVideoUrl")));
        p.setSourceCommentId(str(body.get("sourceCommentId")));
        p.setCommentText(str(body.get("commentText")));
        return ingest(p);
    }

    @Transactional
    public TenantProspect review(Long id, ProspectReviewStatus status, String note, Long userId,
                                 Map<String, Object> corrections) {
        TenantProspect p = prospectRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Prospect not found"));
        if (corrections != null) {
            if (corrections.get("neighbourhood") != null) p.setNeighbourhood(str(corrections.get("neighbourhood")));
            if (corrections.get("propertyType") != null) p.setPropertyType(str(corrections.get("propertyType")));
            if (corrections.get("budget") != null) p.setBudget(new java.math.BigDecimal(corrections.get("budget").toString()));
            if (corrections.get("bedrooms") != null) p.setBedrooms(((Number) corrections.get("bedrooms")).intValue());
            if (corrections.containsKey("outreachPermission"))
                p.setOutreachPermission(Boolean.TRUE.equals(corrections.get("outreachPermission")));
            p.setLeadScore(scoringService.score(p));
        }
        p.setReviewStatus(status);
        TenantProspect saved = prospectRepository.save(p);
        activity(id, "REVIEW_" + status, note != null ? note : "Reviewed by admin " + userId);
        return saved;
    }

    @Transactional
    public void recordActivity(Long id, String type, String note) {
        activity(id, type, note);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        List<TenantProspect> all = prospectRepository.findAll();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalProspects", all.size());
        out.put("today", all.stream().filter(p -> LocalDate.now().equals(p.getDiscoveryDate())).count());
        LocalDate week = LocalDate.now().minusDays(7);
        LocalDate month = LocalDate.now().minusDays(30);
        out.put("thisWeek", all.stream().filter(p -> p.getDiscoveryDate() != null && !p.getDiscoveryDate().isBefore(week)).count());
        out.put("thisMonth", all.stream().filter(p -> p.getDiscoveryDate() != null && !p.getDiscoveryDate().isBefore(month)).count());
        out.put("hot", all.stream().filter(p -> p.getIntentCategory() == RentalIntent.HOT_LEAD).count());
        out.put("warm", all.stream().filter(p -> p.getIntentCategory() == RentalIntent.WARM_LEAD).count());
        out.put("cold", all.stream().filter(p -> p.getIntentCategory() == RentalIntent.COLD_LEAD).count());
        out.put("qualified", all.stream().filter(p -> p.getReviewStatus() == ProspectReviewStatus.QUALIFIED).count());
        out.put("awaitingReview", all.stream().filter(p -> p.getReviewStatus() == ProspectReviewStatus.PENDING).count());
        out.put("eligibleForEngagement", all.stream().filter(p -> Boolean.TRUE.equals(p.getOutreachPermission())).count());
        out.put("byCity", all.stream().filter(p -> p.getCity() != null).collect(Collectors.groupingBy(p -> p.getCity().name(), Collectors.counting())));
        out.put("byNeighbourhood", all.stream().filter(p -> p.getNeighbourhood() != null).collect(Collectors.groupingBy(TenantProspect::getNeighbourhood, Collectors.counting())));
        out.put("byPropertyType", all.stream().filter(p -> p.getPropertyType() != null).collect(Collectors.groupingBy(TenantProspect::getPropertyType, Collectors.counting())));
        out.put("byBudget", all.stream().filter(p -> p.getBudget() != null).collect(Collectors.groupingBy(p -> p.getBudget().toPlainString(), Collectors.counting())));
        return out;
    }

    public List<String> neighbourhoodNames() {
        return neighbourhoodRepository.findByIsActiveTrueOrderByCityAscNameAsc().stream()
                .map(AcquisitionNeighbourhood::getName).collect(Collectors.toList());
    }

    private Long resolveCampaign(AcquisitionCity city, String propertyType) {
        List<AcquisitionCampaign> active = campaignRepository.findByIsActiveTrueOrderByNameAsc();
        for (AcquisitionCampaign c : active) {
            if (city != null && c.getCity() == city) return c.getId();
        }
        if (propertyType != null) {
            String pt = propertyType.toLowerCase();
            for (AcquisitionCampaign c : active) {
                String n = c.getName() == null ? "" : c.getName().toLowerCase();
                if (n.contains("self-contained") && pt.contains("self contain")) return c.getId();
                if (n.contains("one-bedroom") && pt.contains("1 bedroom")) return c.getId();
                if (n.contains("two-bedroom") && pt.contains("2 bedroom")) return c.getId();
            }
        }
        return null;
    }

    private void activity(Long prospectId, String type, String note) {
        try {
            activityRepository.save(TenantProspectActivity.builder()
                    .prospectId(prospectId).type(type).note(note).build());
        } catch (Exception e) {
            log.debug("Activity failed: {}", e.getMessage());
        }
    }

    private void activityLog(String level, String message) {
        try {
            activityLogRepository.save(AcquisitionAgentActivityLog.builder().level(level).message(message).build());
        } catch (Exception e) {
            log.debug("Log failed: {}", e.getMessage());
        }
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
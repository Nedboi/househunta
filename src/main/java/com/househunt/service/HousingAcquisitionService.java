package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.acquisition.HousingClassificationResult;
import com.househunt.model.entity.*;
import com.househunt.model.enums.*;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates the Housing Acquisition Agent: ingestion, dedup, classification,
 * query generation, job execution, verification and stats.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HousingAcquisitionService {

    private final HousingPropertyLeadRepository leadRepository;
    private final HousingAdvertiserRepository advertiserRepository;
    private final HousingSourceRecordRepository sourceRecordRepository;
    private final HousingVerificationRepository verificationRepository;
    private final HousingDiscoveryJobRepository jobRepository;
    private final AcquisitionNeighbourhoodRepository neighbourhoodRepository;
    private final AcquisitionAgentActivityLogRepository activityLogRepository;
    private final HousingAiClassifier classifier;
    private final HousingSearchQueryGenerator queryGenerator;
    private final HousingDuplicateDetector duplicateDetector;
    private final HousingCsvExportService csvExportService;
    private final ObjectMapper objectMapper;

    // ---------------- Ingestion ----------------

    @Transactional
    public HousingPropertyLead ingest(HousingPropertyLead lead) {
        if (lead.getAdvertisementUrl() == null || lead.getAdvertisementUrl().isBlank())
            throw new IllegalArgumentException("advertisementUrl is required");

        Optional<HousingPropertyLead> existing = duplicateDetector.findExisting(lead.getAdvertisementUrl());
        if (existing.isPresent()) {
            HousingPropertyLead e = existing.get();
            e.setDuplicateStatus(HousingDuplicateStatus.DUPLICATE);
            leadRepository.save(e);
            activityLog("INFO", "Duplicate advertisement ignored: " + lead.getAdvertisementUrl());
            return e;
        }

        if (lead.getDiscoveryDate() == null)
            lead.setDiscoveryDate(LocalDate.now());

        lead.setDuplicateStatus(duplicateDetector.detect(lead));

        if (lead.getAiCategory() == null) {
            String text = (lead.getPropertyTitle() == null ? "" : lead.getPropertyTitle()) + " "
                    + (lead.getPropertyDescription() == null ? "" : lead.getPropertyDescription());
            HousingClassificationResult c = classifier.classify(text, neighbourhoodNames());
            lead.setAiCategory(c.getCategory());
            lead.setAiConfidence(c.getConfidence());
            lead.setAiReason(c.getReason());
            if (lead.getPropertyType() == null) lead.setPropertyType(c.getPropertyType());
            if (lead.getBedrooms() == null) lead.setBedrooms(c.getBedrooms());
            if (lead.getAskingRent() == null) lead.setAskingRent(c.getBudget());
            if (lead.getNeighbourhood() == null) lead.setNeighbourhood(c.getNeighbourhood());
        }

        HousingPropertyLead saved = leadRepository.save(lead);
        sourceRecordRepository.save(HousingSourceRecord.builder()
                .leadId(saved.getId()).fieldName("advertisement_url")
                .sourceUrl(saved.getAdvertisementUrl()).build());
        activityLog("INFO", "Ingested property lead: " + saved.getAdvertisementUrl());
        return saved;
    }

    @Transactional
    public HousingPropertyLead importLead(Map<String, Object> body) {
        HousingPropertyLead lead = new HousingPropertyLead();
        lead.setAdvertisementUrl(str(body.get("advertisementUrl")));
        lead.setPropertyTitle(str(body.get("propertyTitle")));
        lead.setPropertyDescription(str(body.get("propertyDescription")));
        lead.setNeighbourhood(str(body.get("neighbourhood")));
        lead.setLga(str(body.get("lga")));
        lead.setPropertyType(str(body.get("propertyType")));
        if (body.get("bedrooms") != null) lead.setBedrooms((Integer) body.get("bedrooms"));
        if (body.get("bathrooms") != null) lead.setBathrooms((Integer) body.get("bathrooms"));
        if (body.get("askingRent") != null) lead.setAskingRent(new java.math.BigDecimal(body.get("askingRent").toString()));
        lead.setPaymentFrequency(str(body.get("paymentFrequency")));
        lead.setOtherCharges(str(body.get("otherCharges")));
        lead.setSourcePlatform(str(body.get("sourcePlatform")));
        if (body.get("publicationDate") != null) lead.setPublicationDate(LocalDate.parse(body.get("publicationDate").toString()));
        return ingest(lead);
    }

    // ---------------- Jobs ----------------

    @Transactional
    public HousingDiscoveryJob createJob(String name, Integer windowDays, Integer maxResults, Integer maxQueries) {
        HousingDiscoveryJob job = HousingDiscoveryJob.builder()
                .name(name != null ? name : "Manual discovery")
                .searchWindowDays(windowDays != null ? windowDays : 30)
                .maxResultsPerSource(maxResults != null ? maxResults : 50)
                .maxQueries(maxQueries != null ? maxQueries : 100)
                .status("PENDING")
                .build();
        return jobRepository.save(job);
    }

    @Transactional
    public HousingDiscoveryJob runJob(HousingDiscoveryJob job) {
        job.setStatus("RUNNING");
        job.setStartedAt(LocalDateTime.now());
        jobRepository.save(job);
        try {
            List<AcquisitionNeighbourhood> neighbourhoods = neighbourhoodRepository.findByIsActiveTrueOrderByCityAscNameAsc();
            List<String> queries = queryGenerator.generateAll(neighbourhoods);
            if (queries.size() > job.getMaxQueries())
                queries = queries.subList(0, job.getMaxQueries());
            job.setProcessed(queries.size());
            job.setCreatedCount(0);
            job.setStatus("COMPLETED");
            job.setMessage("Generated " + queries.size() + " queries across " + neighbourhoods.size()
                    + " neighbourhoods. Import results via /leads/import (automated collection requires an authorised source/worker).");
            activityLog("INFO", job.getMessage());
        } catch (Exception e) {
            job.setStatus("FAILED");
            job.setMessage(e.getMessage());
            activityLog("ERROR", "Discovery job failed: " + e.getMessage());
        }
        job.setFinishedAt(LocalDateTime.now());
        return jobRepository.save(job);
    }

    @Transactional
    public HousingPropertyLead verify(Long leadId, HousingVerificationStatus status, String note, Long userId) {
        HousingPropertyLead lead = leadRepository.findById(leadId).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Lead not found"));
        lead.setVerificationStatus(status);
        HousingPropertyLead saved = leadRepository.save(lead);
        verificationRepository.save(HousingVerification.builder()
                .leadId(leadId).status(status).note(note).reviewedBy(userId).build());
        activityLog("INFO", "Lead " + leadId + " verified as " + status);
        return saved;
    }

    // ---------------- Stats ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        List<HousingPropertyLead> all = leadRepository.findAll();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalProperties", all.size());
        out.put("newToday", all.stream().filter(l -> LocalDate.now().equals(l.getDiscoveryDate())).count());
        LocalDate from = LocalDate.now().minusDays(30);
        out.put("last30Days", all.stream().filter(l -> l.getDiscoveryDate() != null && !l.getDiscoveryDate().isBefore(from)).count());
        out.put("advertisers", advertiserRepository.count());
        out.put("duplicates", all.stream().filter(l -> l.getDuplicateStatus() == HousingDuplicateStatus.DUPLICATE).count());
        out.put("awaitingVerification", all.stream().filter(l -> l.getVerificationStatus() == HousingVerificationStatus.PENDING).count());
        out.put("byCategory", all.stream().collect(Collectors.groupingBy(l -> l.getAiCategory() == null ? "UNKNOWN" : l.getAiCategory().name(), Collectors.counting())));
        out.put("byNeighbourhood", all.stream().filter(l -> l.getNeighbourhood() != null).collect(Collectors.groupingBy(HousingPropertyLead::getNeighbourhood, Collectors.counting())));
        out.put("byLga", all.stream().filter(l -> l.getLga() != null).collect(Collectors.groupingBy(HousingPropertyLead::getLga, Collectors.counting())));
        out.put("byBedrooms", all.stream().filter(l -> l.getBedrooms() != null).collect(Collectors.groupingBy(l -> l.getBedrooms().toString(), Collectors.counting())));
        return out;
    }

    public List<String> neighbourhoodNames() {
        return neighbourhoodRepository.findByIsActiveTrueOrderByCityAscNameAsc().stream()
                .map(AcquisitionNeighbourhood::getName).collect(Collectors.toList());
    }

    public void activityLog(String level, String message) {
        try {
            activityLogRepository.save(AcquisitionAgentActivityLog.builder().level(level).message(message).build());
        } catch (Exception e) {
            log.debug("Activity log failed: {}", e.getMessage());
        }
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
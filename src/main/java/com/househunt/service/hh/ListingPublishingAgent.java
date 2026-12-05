package com.househunt.service.hh;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.hh.ExtractionResult;
import com.househunt.dto.location.LocationRequest;
import com.househunt.dto.location.LocationResponse;
import com.househunt.dto.location.PropertyLocationsRequest;
import com.househunt.model.entity.Agent;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.hh.*;
import com.househunt.model.enums.PropertyType;
import com.househunt.repository.*;
import com.househunt.repository.hh.*;
import com.househunt.service.LocationService;
import com.househunt.service.PropertyAlertService;
import com.househunt.service.PropertyImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListingPublishingAgent {

    private final ListingExtractionResultRepository extractionResultRepository;
    private final AgentAcquisitionRepository agentAcquisitionRepository;
    private final AgentRepository agentRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyLocationRepository propertyLocationRepository;
    private final LocationRepository locationRepository;
    private final LocationService locationService;
    private final PropertyImageService propertyImageService;
    private final PropertyAlertService propertyAlertService;
    private final AiSettingRepository aiSettingRepository;
    private final ListingSourceLinkRepository listingSourceLinkRepository;
    private final ObjectMapper objectMapper;
    @Autowired
    private ObjectProvider<AiOrchestrator> orchestratorProvider;

    public void process(AiProcessingJob job) {
        long startTime = System.currentTimeMillis();
        try {
            ListingExtractionResult extraction = extractionResultRepository.findById(job.getExtractionResultId())
                    .orElseThrow(() -> new RuntimeException("Extraction result not found: " + job.getExtractionResultId()));

            if (extraction.getIsDuplicate() != null && extraction.getIsDuplicate()) {
                log.info("Skipping publishing for duplicate extraction result {}", extraction.getId());
                return;
            }

            if (extraction.getStatus() != ListingExtractionResult.ExtractionStatus.VALIDATED) {
                log.warn("Extraction result {} not validated, status: {}", extraction.getId(), extraction.getStatus());
                return;
            }

            ExtractionResult er = objectMapper.readValue(extraction.getExtractedFields(), ExtractionResult.class);

            AgentAcquisition acquisition = agentAcquisitionRepository.findById(extraction.getAgentAcquisitionId())
                    .orElseThrow(() -> new RuntimeException("Agent acquisition not found"));

            Agent agent = acquisition.getAgent();
            if (agent == null) {
                agent = agentRepository.findByUserId(acquisition.getUser().getId()).orElse(null);
            }
            if (agent == null) {
                log.warn("No agent found for acquisition {}, skipping publish", acquisition.getId());
                return;
            }

            String publishingMode = aiSettingRepository.getSettingValue("publishing_mode", "HYBRID");
            BigDecimal confidence = extraction.getOverallConfidence() != null ? extraction.getOverallConfidence() : BigDecimal.ZERO;
            BigDecimal autoThreshold = new BigDecimal(aiSettingRepository.getSettingValue("confidence_threshold_auto_publish", "0.85"));
            BigDecimal reviewThreshold = new BigDecimal(aiSettingRepository.getSettingValue("confidence_threshold_review", "0.50"));

            if ("APPROVAL_REQUIRED".equals(publishingMode)) {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.PENDING_REVIEW);
                extractionResultRepository.save(extraction);
                log.info("Publishing deferred for approval: extraction {}", extraction.getId());
                return;
            }

            if ("HYBRID".equals(publishingMode) && confidence.compareTo(autoThreshold) < 0) {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.PENDING_REVIEW);
                extractionResultRepository.save(extraction);
                log.info("Confidence {} below auto-publish threshold, sent for review: extraction {}",
                        confidence, extraction.getId());
                return;
            }

            if (confidence.compareTo(reviewThreshold) < 0) {
                extraction.setStatus(ListingExtractionResult.ExtractionStatus.PENDING_REVIEW);
                extractionResultRepository.save(extraction);
                log.warn("Confidence {} too low for publishing, sent for review: extraction {}",
                        confidence, extraction.getId());
                return;
            }

            Property property = createPropertyFromExtraction(er, agent.getUser(), acquisition);

            if (er.getMedia() != null && er.getMedia().getImageUrls() != null
                    || (er.getProperty() != null && er.getProperty().getTitle() != null)) {
                List<String> imageUrls = er.getMedia() != null ? er.getMedia().getImageUrls() : Collections.emptyList();
                if (er.getProperty() != null && er.getProperty().getTitle() != null && er.getMedia() != null) {
                    imageUrls = er.getMedia().getImageUrls();
                }
                int order = 0;
                for (String imageUrl : imageUrls) {
                    if (imageUrl != null && !imageUrl.isBlank()) {
                        try {
                            propertyImageService.addImage(property.getId(), imageUrl, order, order == 0);
                            order++;
                        } catch (Exception e) {
                            log.warn("Failed to add image {}: {}", imageUrl, e.getMessage());
                        }
                    }
                }
            }

            setPropertyLocation(property, er.getLocation(), extraction.getIncomingMessageId());

            ListingSourceLink sourceLink = ListingSourceLink.builder()
                    .propertyId(property.getId())
                    .incomingMessageId(extraction.getIncomingMessageId())
                    .extractionResultId(extraction.getId())
                    .linkConfidence(confidence)
                    .linkedAt(java.time.LocalDateTime.now())
                    .build();
            listingSourceLinkRepository.save(sourceLink);

            generateUniqueId(property);

            extraction.setStatus(ListingExtractionResult.ExtractionStatus.VALIDATED);
            extractionResultRepository.save(extraction);

            try {
                propertyAlertService.processNewPropertyAlert(property);
            } catch (Exception e) {
                log.warn("Failed to process property alerts: {}", e.getMessage());
            }

            orchestratorProvider.getObject().enqueueSeoJob(property.getId());
            orchestratorProvider.getObject().enqueueSocialJob(property.getId());

        } catch (Exception e) {
            log.error("Publishing failed for job {}: {}", job.getId(), e.getMessage(), e);
            throw new RuntimeException("Publishing failed", e);
        }
    }

    private Property createPropertyFromExtraction(ExtractionResult er,
                                                    com.househunt.model.entity.User landlord,
                                                    AgentAcquisition acquisition) {
        ExtractionResult.PropertyFields pf = er.getProperty();

        PropertyType propertyType = PropertyType.OTHER;
        if (pf.getPropertyType() != null) {
            try {
                propertyType = PropertyType.valueOf(pf.getPropertyType().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Unknown property type: {}", pf.getPropertyType());
            }
        }

        String title = generateSeoTitle(er, pf);
        String slug = generateSlug(title);

        BigDecimal rentAmount = er.getFinancial() != null ? er.getFinancial().getPrice() : BigDecimal.ZERO;

        Property property = Property.builder()
                .landlord(landlord)
                .title(title)
                .description(er.getProperty().getTitle() != null ? er.getRawText() : "")
                .propertyType(propertyType)
                .addressLine1(er.getLocation() != null ? er.getLocation().getStreet() : "")
                .addressLine2(er.getLocation() != null ? er.getLocation().getStreet() : "")
                .city(er.getLocation() != null ? er.getLocation().getCity() : "Unknown")
                .state(er.getLocation() != null ? er.getLocation().getState() : "Unknown")
                .zipCode(er.getLocation() != null && er.getLocation().getStreet() != null ? "00000" : "00000")
                .latitude(er.getLocation() != null ? er.getLocation().getLatitude() : null)
                .longitude(er.getLocation() != null ? er.getLocation().getLongitude() : null)
                .bedrooms(pf.getBedrooms() != null ? pf.getBedrooms() : 0)
                .bathrooms(pf.getBathrooms() != null ? pf.getBathrooms() : BigDecimal.ONE)
                .squareFeet(pf.getBedrooms() != null ? pf.getBedrooms() * 500 : 0)
                .rentAmount(rentAmount)
                .depositAmount(rentAmount.compareTo(BigDecimal.ZERO) > 0 ? rentAmount.divide(BigDecimal.valueOf(2)) : BigDecimal.ZERO)
                .amenities(toJsonString(pf.getFacilities() != null ? pf.getFacilities() : new String[]{}))
                .hasParking(pf.getParking() != null ? pf.getParking() : false)
                .hasAc(pf.getFacilities() != null && Arrays.stream(pf.getFacilities()).anyMatch(f -> f.toLowerCase().contains("air")))
                .hasFurnished(pf.getFurnishingStatus() != null && pf.getFurnishingStatus().toLowerCase().contains("furnish"))
                .petFriendly(false)
                .isAvailable(true)
                .listingStatus(com.househunt.model.enums.ListingStatus.ACTIVE)
                .build();

        property = propertyRepository.save(property);
        return property;
    }

    private void setPropertyLocation(Property property, ExtractionResult.LocationFields loc, Long incomingMessageId) {
        if (loc == null || loc.getCity() == null) {
            log.warn("No location data for property {}", property.getId());
            return;
        }

        String state = loc.getState() != null ? loc.getState() : "Unknown";
        String city = loc.getCity();

        LocationResponse parentLocation = locationRepository.findByState(state).stream()
                .findFirst()
                .map(l -> LocationResponse.builder().id(l.getId()).build())
                .orElse(null);
        if (parentLocation == null) {
            try {
                parentLocation = locationService.createLocation(LocationRequest.builder()
                        .name(city)
                        .city(city)
                        .state(state)
                        .country("Nigeria")
                        .build());
            } catch (Exception e) {
                log.warn("Could not create location {}: {}", city, e.getMessage());
                return;
            }
        }

        LocationResponse childLocation = locationRepository
                .findByNameAndCityAndState(loc.getNeighbourhood() != null ? loc.getNeighbourhood() : city, city, state)
                .map(l -> LocationResponse.builder().id(l.getId()).build())
                .orElse(null);

        if (childLocation == null) {
            try {
                childLocation = locationService.createLocation(LocationRequest.builder()
                        .name(loc.getNeighbourhood() != null ? loc.getNeighbourhood() : city)
                        .city(city)
                        .state(state)
                        .country("Nigeria")
                        .parentId(parentLocation.getId())
                        .build());
            } catch (Exception e) {
                log.warn("Could not create child location: {}", e.getMessage());
            }
        }

        if (childLocation != null) {
            try {
                locationService.setPropertyLocations(property.getId(),
                        new PropertyLocationsRequest(List.of(childLocation.getId())));
            } catch (Exception e) {
                log.warn("Could not set property locations: {}", e.getMessage());
            }
        }
    }

    private String generateSeoTitle(ExtractionResult er, ExtractionResult.PropertyFields pf) {
        StringBuilder sb = new StringBuilder();
        if (pf.getBedrooms() != null) {
            sb.append(pf.getBedrooms()).append("-Bed ");
        }
        if (pf.getPropertyType() != null) {
            sb.append(pf.getPropertyType()).append(" ");
        }
        String txn = pf.getTransactionType();
        if (txn != null) {
            String txnLower = txn.toLowerCase();
            if (txnLower.contains("rent")) sb.append("for Rent");
            else if (txnLower.contains("sale") || txnLower.contains("sell")) sb.append("for Sale");
            else if (txnLower.contains("short")) sb.append("Short-let");
            else sb.append("for ").append(txn);
        }
        if (er.getLocation() != null && er.getLocation().getCity() != null) {
            sb.append(" in ").append(er.getLocation().getCity());
        }
        if (er.getLocation() != null && er.getLocation().getNeighbourhood() != null) {
            sb.append(" - ").append(er.getLocation().getNeighbourhood());
        }
        return sb.toString().trim();
    }

    private String generateSlug(String title) {
        String slug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        slug = slug + "-" + System.currentTimeMillis();
        return slug.length() > 250 ? slug.substring(0, 250) : slug;
    }

    private void generateUniqueId(Property property) {
        String ref = "HHAI-" + property.getId() + "-" + LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        property.setDescription(property.getDescription() != null ?
                property.getDescription() + "\n\nRef: " + ref : ref);
    }

    private String toJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }
}

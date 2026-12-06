package com.househunt.service;

import com.househunt.model.entity.HousingExportReport;
import com.househunt.model.entity.HousingPropertyLead;
import com.househunt.repository.HousingExportReportRepository;
import com.househunt.repository.HousingPropertyLeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Generates downloadable CSV reports (A–E) and records each export.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HousingCsvExportService {

    private final HousingPropertyLeadRepository leadRepository;
    private final HousingExportReportRepository exportRepository;

    private static final String[] COLUMNS = {
            "discovery_date", "publication_date", "source_platform", "advertiser_username",
            "advertiser_display_name", "advertiser_business_name", "property_title",
            "property_description", "neighbourhood", "lga", "property_type", "bedrooms",
            "asking_rent", "payment_frequency", "additional_charges", "advertisement_url",
            "permitted_business_contact", "contact_source", "verification_status", "duplicate_status"
    };

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public String exportDaily(Long userId) {
        return write("A_DAILY", leadRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .filter(l -> l.getDiscoveryDate() != null && l.getDiscoveryDate().equals(LocalDate.now()))
                .collect(Collectors.toList()), userId);
    }

    public String exportLast30(Long userId) {
        LocalDate from = LocalDate.now().minusDays(30);
        return write("B_LAST30", leadRepository.findAll().stream()
                .filter(l -> l.getDiscoveryDate() != null && !l.getDiscoveryDate().isBefore(from))
                .collect(Collectors.toList()), userId);
    }

    public String exportByNeighbourhood(Long userId) {
        return write("C_BY_NEIGHBOURHOOD", leadRepository.findTop100ByOrderByCreatedAtDesc(), userId);
    }

    public String exportAwaitingVerification(Long userId) {
        return write("E_AWAITING_VERIFICATION", leadRepository.findAll().stream()
                .filter(l -> l.getVerificationStatus() == com.househunt.model.enums.HousingVerificationStatus.PENDING)
                .collect(Collectors.toList()), userId);
    }

    public String exportAll(Long userId) {
        return write("ALL", leadRepository.findAll(), userId);
    }

    private String write(String reportType, List<HousingPropertyLead> leads, Long userId) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", COLUMNS)).append("\n");
        for (HousingPropertyLead l : leads) {
            sb.append(toCsvRow(l)).append("\n");
        }
        try {
            Path dir = Paths.get("exports");
            Files.createDirectories(dir);
            Path file = dir.resolve("housing-" + reportType.toLowerCase() + "-" + LocalDateTime.now().format(TS) + ".csv");
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            exportRepository.save(HousingExportReport.builder()
                    .reportType(reportType)
                    .filePath(file.toString())
                    .rowCount(leads.size())
                    .createdBy(userId)
                    .build());
            log.info("Wrote {} rows to {}", leads.size(), file);
            return file.toString();
        } catch (IOException e) {
            log.error("Failed to write CSV: {}", e.getMessage());
            throw new RuntimeException("Failed to generate CSV", e);
        }
    }

    private String toCsvRow(HousingPropertyLead l) {
        String[] vals = {
                str(l.getDiscoveryDate()), str(l.getPublicationDate()), str(l.getSourcePlatform()),
                "", "", "", str(l.getPropertyTitle()), str(l.getPropertyDescription()),
                str(l.getNeighbourhood()), str(l.getLga()), str(l.getPropertyType()),
                str(l.getBedrooms()), str(l.getAskingRent()), str(l.getPaymentFrequency()),
                str(l.getOtherCharges()), str(l.getAdvertisementUrl()), "", "",
                str(l.getVerificationStatus()), str(l.getDuplicateStatus())
        };
        for (int i = 0; i < vals.length; i++) {
            vals[i] = csv(vals[i]);
        }
        return String.join(",", vals);
    }

    private String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private String csv(String s) {
        if (s == null)
            return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
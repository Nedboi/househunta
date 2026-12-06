package com.househunt.service;

import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.AcquisitionCity;
import com.househunt.model.enums.ProspectReviewStatus;
import com.househunt.model.enums.RentalIntent;
import com.househunt.repository.TenantProspectExportRepository;
import com.househunt.repository.TenantProspectRepository;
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

/** Generates user-acquisition CSV reports A–I and records each export. */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantProspectCsvExportService {

    private final TenantProspectRepository prospectRepository;
    private final TenantProspectExportRepository exportRepository;

    private static final String[] COLUMNS = {
            "discovery_date", "source_platform", "username_if_authorised", "display_name_if_authorised",
            "original_comment_if_permitted", "source_video_url", "city", "neighbourhood", "property_type",
            "bedroom_requirement", "budget", "rental_timeframe", "urgency", "intent_category", "intent_score",
            "classification_reason", "human_review_status", "outreach_permission", "campaign_id"
    };
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public String export(String type, Long userId) {
        List<TenantProspect> all = prospectRepository.findAll();
        String reportType;
        List<TenantProspect> rows;
        switch (type.toUpperCase()) {
            case "A", "DAILY" -> { reportType = "A_DAILY"; rows = filterDate(all, LocalDate.now()); }
            case "B", "HOT" -> { reportType = "B_HOT"; rows = filterIntent(all, RentalIntent.HOT_LEAD); }
            case "C", "WARM" -> { reportType = "C_WARM"; rows = filterIntent(all, RentalIntent.WARM_LEAD); }
            case "D", "LAGOS" -> { reportType = "D_LAGOS"; rows = filterCity(all, AcquisitionCity.LAGOS); }
            case "E", "ABUJA" -> { reportType = "E_ABUJA"; rows = filterCity(all, AcquisitionCity.ABUJA); }
            case "F", "PH" -> { reportType = "F_PORT_HARCOURT"; rows = filterCity(all, AcquisitionCity.PORT_HARCOURT); }
            case "H", "QUALIFIED" -> { reportType = "H_QUALIFIED"; rows = all.stream()
                    .filter(p -> p.getReviewStatus() == ProspectReviewStatus.QUALIFIED).collect(Collectors.toList()); }
            case "I", "CAMPAIGN" -> { reportType = "I_CAMPAIGN"; rows = all; }
            default -> { reportType = "G_BY_NEIGHBOURHOOD"; rows = all; }
        }
        return write(reportType, rows, userId);
    }

    private List<TenantProspect> filterDate(List<TenantProspect> all, LocalDate d) {
        return all.stream().filter(p -> d.equals(p.getDiscoveryDate())).collect(Collectors.toList());
    }

    private List<TenantProspect> filterIntent(List<TenantProspect> all, RentalIntent i) {
        return all.stream().filter(p -> p.getIntentCategory() == i).collect(Collectors.toList());
    }

    private List<TenantProspect> filterCity(List<TenantProspect> all, AcquisitionCity c) {
        return all.stream().filter(p -> p.getCity() == c).collect(Collectors.toList());
    }

    private String write(String reportType, List<TenantProspect> rows, Long userId) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", COLUMNS)).append("\n");
        for (TenantProspect p : rows) sb.append(row(p)).append("\n");
        try {
            Path dir = Paths.get("exports");
            Files.createDirectories(dir);
            Path file = dir.resolve("prospects-" + reportType.toLowerCase() + "-" + LocalDateTime.now().format(TS) + ".csv");
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            exportRepository.save(com.househunt.model.entity.TenantProspectExport.builder()
                    .reportType(reportType).filePath(file.toString()).rowCount(rows.size()).createdBy(userId).build());
            log.info("Wrote {} prospect rows to {}", rows.size(), file);
            return file.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate CSV", e);
        }
    }

    private String row(TenantProspect p) {
        String[] v = {
                str(p.getDiscoveryDate()), str(p.getSourcePlatform()), str(p.getPublicUsername()),
                str(p.getDisplayName()), str(p.getCommentText()), str(p.getSourceVideoUrl()),
                str(p.getCity()), str(p.getNeighbourhood()), str(p.getPropertyType()), str(p.getBedrooms()),
                str(p.getBudget()), str(p.getRentalTimeframe()), str(p.getUrgency()),
                str(p.getIntentCategory()), str(p.getLeadScore()), str(p.getReason()),
                str(p.getReviewStatus()), str(p.getOutreachPermission()), str(p.getCampaignId())
        };
        for (int i = 0; i < v.length; i++) v[i] = csv(v[i]);
        return String.join(",", v);
    }

    private String str(Object o) { return o == null ? "" : String.valueOf(o); }

    private String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}
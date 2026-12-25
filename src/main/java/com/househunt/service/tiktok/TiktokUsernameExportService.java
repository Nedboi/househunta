package com.househunt.service.tiktok;

import com.househunt.model.entity.tiktok.TiktokDiscoveryTarget;
import com.househunt.model.enums.tiktok.DiscoveryTargetType;
import com.househunt.repository.tiktok.TiktokDiscoveryTargetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Exports the TikTok handle (username) discovery targets to a CSV file
 * in the project root.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TiktokUsernameExportService {

    private final TiktokDiscoveryTargetRepository targetRepository;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public String exportUsernames() {
        List<TiktokDiscoveryTarget> targets = new ArrayList<>();
        for (TiktokDiscoveryTarget t : targetRepository.findAll()) {
            if (t.getTargetType() == DiscoveryTargetType.USERNAME) {
                targets.add(t);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("id,target_type,username,provider,status,region_code,videos_found\n");
        for (TiktokDiscoveryTarget t : targets) {
            sb.append(t.getId()).append(',')
                    .append(t.getTargetType()).append(',')
                    .append(csv(t.getTargetValue())).append(',')
                    .append(t.getProvider()).append(',')
                    .append(t.getStatus()).append(',')
                    .append(t.getRegionCode()).append(',')
                    .append(t.getVideosFound() == null ? 0 : t.getVideosFound()).append('\n');
        }

        try {
            Path file = Paths.get("tiktok-usernames-" + LocalDateTime.now().format(TS) + ".csv");
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
            log.info("Exported {} TikTok usernames to {}", targets.size(), file.toAbsolutePath());
            return file.toAbsolutePath().toString();
        } catch (Exception e) {
            log.error("Failed to export TikTok usernames to CSV: {}", e.getMessage(), e);
            throw new RuntimeException("CSV export failed", e);
        }
    }

    private String csv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

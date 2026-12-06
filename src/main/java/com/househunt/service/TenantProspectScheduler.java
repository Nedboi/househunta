package com.househunt.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Daily user-acquisition CSV generation. */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(prefix = "acquisition.prospects", name = "scheduling.enabled", matchIfMissing = true)
public class TenantProspectScheduler {

    private final TenantProspectCsvExportService csvExportService;

    @Scheduled(cron = "${acquisition.prospects.cron:0 30 6 * * *}")
    public void dailyExport() {
        log.info("Generating daily tenant prospect CSV");
        try {
            csvExportService.export("A", null);
        } catch (Exception e) {
            log.error("Daily prospect export failed: {}", e.getMessage());
        }
    }
}
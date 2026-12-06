package com.househunt.service;

import com.househunt.model.entity.HousingDiscoveryJob;
import com.househunt.repository.HousingDiscoveryJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Daily scheduled discovery + CSV generation. Runs independently of any IDE.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(prefix = "acquisition.housing", name = "scheduling.enabled", matchIfMissing = true)
public class HousingAcquisitionScheduler {

    private final HousingAcquisitionService acquisitionService;
    private final HousingDiscoveryJobRepository jobRepository;
    private final HousingCsvExportService csvExportService;

    @Scheduled(cron = "${acquisition.housing.cron:0 0 6 * * *}")
    public void dailyDiscovery() {
        log.info("Starting scheduled housing discovery");
        HousingDiscoveryJob job = acquisitionService.createJob("Scheduled daily discovery", 30, 50, 100);
        jobRepository.save(job);
        acquisitionService.runJob(job);
        try {
            csvExportService.exportDaily(null);
        } catch (Exception e) {
            log.error("Daily CSV export failed: {}", e.getMessage());
        }
    }
}
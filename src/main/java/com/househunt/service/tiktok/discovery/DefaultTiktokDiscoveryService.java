package com.househunt.service.tiktok.discovery;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.tiktok.TiktokDiscoveryTarget;
import com.househunt.model.enums.tiktok.DiscoveryProvider;
import com.househunt.model.enums.tiktok.DiscoveryStatus;
import com.househunt.model.enums.tiktok.DiscoveryTargetType;
import com.househunt.repository.tiktok.TiktokDiscoveryTargetRepository;
import com.househunt.service.tiktok.TiktokMediaAcquisitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link TiktokDiscoveryService}.
 *
 * Discovers TikTok metadata via the TikTok Research API when configured, with
 * manual URL intake as the always-available fallback. Discovery results are
 * stored as TiktokDiscoveryTarget records and can later be handed to the
 * downloader service -- but discovery itself performs NO media download.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultTiktokDiscoveryService implements TiktokDiscoveryService {

    private final TiktokDiscoveryTargetRepository targetRepository;
    private final TiktokResearchApiClient researchApiClient;
    private final TiktokMediaAcquisitionService downloadService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public TiktokDiscoveryTarget discoverByUsername(String username, String regionCode,
                                                    LocalDate dateFrom, LocalDate dateTo) {
        if (researchApiClient.isAvailable()) {
            return researchDiscovery(DiscoveryTargetType.USERNAME, username, regionCode,
                    dateFrom, dateTo, Map.of("username", username));
        }
        return manualDiscovery(DiscoveryTargetType.USERNAME, username, DiscoveryProvider.MANUAL,
                regionCode, dateFrom, dateTo,
                "Research API unavailable; registered as manual intake for later download");
    }

    @Override
    @Transactional
    public TiktokDiscoveryTarget discoverByHashtag(String hashtag, String regionCode,
                                                   LocalDate dateFrom, LocalDate dateTo) {
        if (researchApiClient.isAvailable()) {
            return researchDiscovery(DiscoveryTargetType.HASHTAG, hashtag, regionCode,
                    dateFrom, dateTo, Map.of("hashtag_name", hashtag));
        }
        return manualDiscovery(DiscoveryTargetType.HASHTAG, hashtag, DiscoveryProvider.MANUAL,
                regionCode, dateFrom, dateTo,
                "Research API unavailable; registered as manual intake for later download");
    }

    @Override
    @Transactional
    public TiktokDiscoveryTarget discoverByKeyword(String keyword, String regionCode,
                                                   LocalDate dateFrom, LocalDate dateTo) {
        if (researchApiClient.isAvailable()) {
            return researchDiscovery(DiscoveryTargetType.KEYWORD, keyword, regionCode,
                    dateFrom, dateTo, Map.of("keyword", keyword));
        }
        return manualDiscovery(DiscoveryTargetType.KEYWORD, keyword, DiscoveryProvider.MANUAL,
                regionCode, dateFrom, dateTo,
                "Research API unavailable; registered as manual intake for later download");
    }

    @Override
    @Transactional
    public TiktokDiscoveryTarget registerManualUrl(String url, String context) {
        Optional<TiktokDiscoveryTarget> existing = targetRepository.findByTargetTypeAndTargetValueAndProvider(
                DiscoveryTargetType.URL, url, DiscoveryProvider.MANUAL);
        if (existing.isPresent()) {
            return existing.get();
        }
        TiktokDiscoveryTarget target = TiktokDiscoveryTarget.builder()
                .targetType(DiscoveryTargetType.URL)
                .targetValue(url)
                .provider(DiscoveryProvider.MANUAL)
                .status(DiscoveryStatus.PENDING)
                .errorMessage(context)
                .build();
        return targetRepository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public TiktokDiscoveryTarget getDiscovery(Long id) {
        return targetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Discovery target not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TiktokDiscoveryTarget> list(DiscoveryStatus status, Pageable pageable) {
        if (status == null) {
            return targetRepository.findAll(pageable);
        }
        return targetRepository.findByStatusOrderByCreatedAtAsc(status, pageable);
    }

    @Override
    public boolean isResearchApiAvailable() {
        return researchApiClient.isAvailable();
    }

    @Override
    public List<String> availableProviders() {
        List<String> providers = new ArrayList<>();
        providers.add("MANUAL");
        if (researchApiClient.isAvailable()) {
            providers.add("RESEARCH_API");
        }
        return providers;
    }

    @Override
    @Transactional
    public Map<String, Object> researchVideoQuery(Map<String, Object> query) {
        if (!researchApiClient.isAvailable()) {
            throw new IllegalStateException("TikTok Research API is not configured.");
        }
        return researchApiClient.queryVideos(query);
    }

    @Override
    @Transactional
    @Scheduled(fixedDelay = 10000)
    public void processPendingDiscoveries() {
        List<TiktokDiscoveryTarget> pending = targetRepository.findByStatusOrderByCreatedAtAsc(
                DiscoveryStatus.PENDING, org.springframework.data.domain.PageRequest.of(0, 10))
                .getContent();
        for (TiktokDiscoveryTarget target : pending) {
            try {
                runDiscovery(target);
            } catch (Exception e) {
                log.error("Discovery target {} failed: {}", target.getId(), e.getMessage(), e);
                target.setStatus(DiscoveryStatus.FAILED);
                target.setErrorMessage(e.getMessage());
                target.setResearchedAt(LocalDateTime.now());
                targetRepository.save(target);
            }
        }
    }

    private void runDiscovery(TiktokDiscoveryTarget target) {
        target.setStatus(DiscoveryStatus.PROCESSING);
        targetRepository.save(target);
        switch (target.getTargetType()) {
            case USERNAME, HASHTAG, KEYWORD -> researchDiscovery(
                    target.getTargetType(), target.getTargetValue(),
                    target.getRegionCode(), target.getDateFrom(), target.getDateTo(),
                    Map.of("query_value", target.getTargetValue()));
            case URL, MANUAL -> {
                target.setStatus(DiscoveryStatus.COMPLETED);
                target.setResearchedAt(LocalDateTime.now());
                targetRepository.save(target);
            }
        }
    }

    private TiktokDiscoveryTarget researchDiscovery(DiscoveryTargetType type, String value,
                                                    String regionCode, LocalDate dateFrom,
                                                    LocalDate dateTo,
                                                    Map<String, Object> apiQuery) {
        Optional<TiktokDiscoveryTarget> existing = targetRepository.findByTargetTypeAndTargetValueAndProvider(
                type, value, DiscoveryProvider.RESEARCH_API);
        if (existing.isPresent() && existing.get().getStatus() == DiscoveryStatus.COMPLETED) {
            return existing.get();
        }

        TiktokDiscoveryTarget target = TiktokDiscoveryTarget.builder()
                .targetType(type)
                .targetValue(value)
                .provider(DiscoveryProvider.RESEARCH_API)
                .regionCode(regionCode)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .status(DiscoveryStatus.PROCESSING)
                .build();
        target = targetRepository.save(target);

        try {
            Map<String, Object> query = new LinkedHashMap<>(apiQuery);
            if (dateFrom != null) query.put("start_date", dateFrom.toString());
            if (dateTo != null) query.put("end_date", dateTo.toString());
            if (regionCode != null) query.put("region_code", regionCode);
            query.put("max_count", 100);

            Map<String, Object> response = researchApiClient.queryVideos(query);

            List<Object> videos = extractVideos(response);
            Integer found = videos == null ? 0 : videos.size();
            Boolean hasMore = false;
            if (response.containsKey("has_more")) {
                hasMore = Boolean.TRUE.equals(response.get("has_more"));
            }
            String nextCursor = null;
            if (response.containsKey("cursor")) {
                nextCursor = String.valueOf(response.get("cursor"));
            }

            target.setVideosFound(found);
            target.setHasMore(hasMore);
            target.setNextCursor(nextCursor);
            target.setStatus(DiscoveryStatus.COMPLETED);
            target.setResearchedAt(LocalDateTime.now());
            target.setErrorMessage(null);

            if (videos != null) {
                for (Object v : videos) {
                    if (v instanceof Map) {
                        Object idValue = ((Map<?, ?>) v).get("id");
                        String videoId = idValue == null ? "" : String.valueOf(idValue);
                        if (!videoId.isBlank()) {
                            registerManualUrl("https://www.tiktok.com/video/" + videoId,
                                    "Discovered via Research API: " + value);
                        }
                    }
                }
            }

            return targetRepository.save(target);
        } catch (Exception e) {
            log.error("Research API discovery failed for {}={}: {}", type, value, e.getMessage(), e);
            target.setStatus(DiscoveryStatus.FAILED);
            target.setErrorMessage(e.getMessage());
            target.setResearchedAt(LocalDateTime.now());
            return targetRepository.save(target);
        }
    }

    private TiktokDiscoveryTarget manualDiscovery(DiscoveryTargetType type, String value,
                                                  DiscoveryProvider provider,
                                                  String regionCode, LocalDate dateFrom,
                                                  LocalDate dateTo, String note) {
        Optional<TiktokDiscoveryTarget> existing = targetRepository.findByTargetTypeAndTargetValueAndProvider(
                type, value, provider);
        if (existing.isPresent()) {
            return existing.get();
        }
        TiktokDiscoveryTarget target = TiktokDiscoveryTarget.builder()
                .targetType(type)
                .targetValue(value)
                .provider(provider)
                .regionCode(regionCode)
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .status(DiscoveryStatus.PENDING)
                .errorMessage(note)
                .build();
        return targetRepository.save(target);
    }

    @SuppressWarnings("unchecked")
    private List<Object> extractVideos(Map<String, Object> response) {
        Object videos = response.get("videos");
        if (videos instanceof List) {
            return (List<Object>) videos;
        }
        Object data = response.get("data");
        if (data instanceof Map) {
            Object v = ((Map<?, ?>) data).get("videos");
            if (v instanceof List) return (List<Object>) v;
        }
        return Collections.emptyList();
    }
}


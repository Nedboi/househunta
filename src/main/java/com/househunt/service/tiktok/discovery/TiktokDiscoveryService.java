package com.househunt.service.tiktok.discovery;

import com.househunt.model.entity.tiktok.TiktokDiscoveryTarget;
import com.househunt.model.enums.tiktok.DiscoveryProvider;
import com.househunt.model.enums.tiktok.DiscoveryStatus;
import com.househunt.model.enums.tiktok.DiscoveryTargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * TikTok Discovery Service (metadata discovery only - NO media downloading).
 *
 * Discovers TikTok videos/profiles via authorised providers. The TikTok Research
 * API is the preferred provider but requires an approved Research API account
 * which may not be commercially available to HouseHunta. Manual URL intake is
 * always supported as a fallback.
 *
 * Discovery is intentionally kept separate from downloading
 * ({@link com.househunt.service.tiktok.TiktokMediaAcquisitionService}).
 */
public interface TiktokDiscoveryService {

    /**
     * Research a username or hashtag via the TikTok Research API (or manual
     * fallback) and store discovered video metadata targets.
     * Returns the discovery target record.
     */
    TiktokDiscoveryTarget discoverByUsername(String username, String regionCode,
                                             LocalDate dateFrom, LocalDate dateTo);

    TiktokDiscoveryTarget discoverByHashtag(String hashtag, String regionCode,
                                            LocalDate dateFrom, LocalDate dateTo);

    TiktokDiscoveryTarget discoverByKeyword(String keyword, String regionCode,
                                            LocalDate dateFrom, LocalDate dateTo);

    /**
     * Register a manually-intake TikTok URL for later download (authorised intake).
     */
    TiktokDiscoveryTarget registerManualUrl(String url, String context);

    /**
     * Poll pending discovery targets and run them.
     */
    void processPendingDiscoveries();

    /**
     * Get discovery target status.
     */
    TiktokDiscoveryTarget getDiscovery(Long id);

    /**
     * List discovery targets paginated.
     */
    Page<TiktokDiscoveryTarget> list(DiscoveryStatus status, Pageable pageable);

    /**
     * Whether the Research API provider is configured/available.
     */
    boolean isResearchApiAvailable();

    /**
     * Available discovery providers.
     */
    List<String> availableProviders();

    /**
     * Raw Research API query (advanced). Returns raw JSON map.
     */
    Map<String, Object> researchVideoQuery(Map<String, Object> query);
}

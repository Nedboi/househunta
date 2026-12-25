package com.househunt.controller.tiktok;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.tiktok.TiktokDiscoveryTarget;
import com.househunt.model.enums.tiktok.DiscoveryStatus;
import com.househunt.service.tiktok.TiktokUsernameExportService;
import com.househunt.service.tiktok.discovery.TiktokDiscoveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tiktok/discovery")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "TikTok Discovery", description = "TikTok metadata discovery (Research API + manual intake), separate from downloading")
public class TiktokDiscoveryController {

    private final TiktokDiscoveryService discoveryService;
    private final TiktokUsernameExportService usernameExportService;

    @GetMapping("/export-usernames")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Export TikTok usernames to a CSV in the project root", description = "Writes tiktok-usernames-<timestamp>.csv in the working directory")
    public ResponseEntity<ApiResponse<String>> exportUsernames() {
        String path = usernameExportService.exportUsernames();
        return ResponseEntity.ok(ApiResponse.success("Username CSV exported", path));
    }

    @PostMapping("/username")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Discover by username", description = "Discover TikTok videos for a username via Research API or manual intake")
    public ResponseEntity<ApiResponse<TiktokDiscoveryTarget>> discoverByUsername(
            @RequestParam String username,
            @RequestParam(required = false) String regionCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        TiktokDiscoveryTarget target = discoveryService.discoverByUsername(username, regionCode, dateFrom, dateTo);
        return ResponseEntity.ok(ApiResponse.success("Discovery registered", target));
    }

    @PostMapping("/hashtag")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Discover by hashtag", description = "Discover TikTok videos for a hashtag")
    public ResponseEntity<ApiResponse<TiktokDiscoveryTarget>> discoverByHashtag(
            @RequestParam String hashtag,
            @RequestParam(required = false) String regionCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        TiktokDiscoveryTarget target = discoveryService.discoverByHashtag(hashtag, regionCode, dateFrom, dateTo);
        return ResponseEntity.ok(ApiResponse.success("Discovery registered", target));
    }

    @PostMapping("/keyword")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Discover by keyword", description = "Discover TikTok videos matching a keyword")
    public ResponseEntity<ApiResponse<TiktokDiscoveryTarget>> discoverByKeyword(
            @RequestParam String keyword,
            @RequestParam(required = false) String regionCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        TiktokDiscoveryTarget target = discoveryService.discoverByKeyword(keyword, regionCode, dateFrom, dateTo);
        return ResponseEntity.ok(ApiResponse.success("Discovery registered", target));
    }

    @PostMapping("/manual")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Register manual URL", description = "Register a manually-intake TikTok URL for later authorised download")
    public ResponseEntity<ApiResponse<TiktokDiscoveryTarget>> registerManualUrl(
            @RequestParam String url,
            @RequestParam(required = false) String context) {
        TiktokDiscoveryTarget target = discoveryService.registerManualUrl(url, context);
        return ResponseEntity.ok(ApiResponse.success("Manual URL registered", target));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Get discovery target", description = "Get a discovery target by id")
    public ResponseEntity<ApiResponse<TiktokDiscoveryTarget>> getDiscovery(@PathVariable Long id) {
        TiktokDiscoveryTarget target = discoveryService.getDiscovery(id);
        return ResponseEntity.ok(ApiResponse.success("Discovery target", target));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "List discovery targets", description = "List discovery targets, optionally filtered by status")
    public ResponseEntity<ApiResponse<Page<TiktokDiscoveryTarget>>> list(
            @RequestParam(required = false) DiscoveryStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TiktokDiscoveryTarget> page = discoveryService.list(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("Discovery targets", page));
    }

    @PostMapping("/research")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Raw Research API query", description = "Execute a raw TikTok Research API video query (requires Research API access)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> researchVideoQuery(@RequestBody Map<String, Object> query) {
        Map<String, Object> result = discoveryService.researchVideoQuery(query);
        return ResponseEntity.ok(ApiResponse.success("Research API result", result));
    }

    @GetMapping("/providers")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Available discovery providers", description = "Returns the discovery providers available on this host")
    public ResponseEntity<ApiResponse<List<String>>> availableProviders() {
        List<String> providers = discoveryService.availableProviders();
        return ResponseEntity.ok(ApiResponse.success("Providers", providers));
    }

    @GetMapping("/research-available")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','SUPER_ADMIN')")
    @Operation(summary = "Research API availability", description = "Returns whether the TikTok Research API is configured/available")
    public ResponseEntity<ApiResponse<Boolean>> researchAvailable() {
        return ResponseEntity.ok(ApiResponse.success("Research API available", discoveryService.isResearchApiAvailable()));
    }
}


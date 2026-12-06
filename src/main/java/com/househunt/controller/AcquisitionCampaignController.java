package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.AcquisitionCampaign;
import com.househunt.repository.AcquisitionCampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Admin campaign management for user acquisition. */
@RestController
@RequestMapping("/api/v1/admin/acquisition/campaigns")
@RequiredArgsConstructor
public class AcquisitionCampaignController {

    private final AcquisitionCampaignRepository campaignRepository;

    @GetMapping
    public ApiResponse<List<AcquisitionCampaign>> list() {
        return ApiResponse.success(campaignRepository.findByIsActiveTrueOrderByNameAsc());
    }

    @PostMapping
    public ApiResponse<AcquisitionCampaign> create(@RequestBody AcquisitionCampaign c) {
        return ApiResponse.success(campaignRepository.save(c));
    }

    @PutMapping("/{id}")
    public ApiResponse<AcquisitionCampaign> update(@PathVariable Long id, @RequestBody AcquisitionCampaign c) {
        AcquisitionCampaign e = campaignRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Campaign not found"));
        e.setName(c.getName());
        e.setCity(c.getCity());
        e.setUtmSource(c.getUtmSource());
        e.setUtmMedium(c.getUtmMedium());
        e.setUtmCampaign(c.getUtmCampaign());
        e.setLandingPageUrl(c.getLandingPageUrl());
        e.setIsActive(c.getIsActive());
        return ApiResponse.success(campaignRepository.save(e));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> delete(@PathVariable Long id) {
        campaignRepository.deleteById(id);
        return ApiResponse.success(Map.of("deleted", true));
    }
}
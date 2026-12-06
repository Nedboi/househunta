package com.househunt.service;

import com.househunt.model.entity.HousingPropertyLead;
import com.househunt.model.enums.HousingDuplicateStatus;
import com.househunt.repository.HousingPropertyLeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Detects duplicate and reposted property advertisements using the original
 * URL and description similarity within the same neighbourhood/price.
 */
@Service
@RequiredArgsConstructor
public class HousingDuplicateDetector {

    private final HousingPropertyLeadRepository leadRepository;

    public Optional<HousingPropertyLead> findExisting(String advertisementUrl) {
        if (advertisementUrl == null || advertisementUrl.isBlank())
            return Optional.empty();
        return leadRepository.findByAdvertisementUrl(advertisementUrl);
    }

    public HousingDuplicateStatus detect(HousingPropertyLead lead) {
        if (findExisting(lead.getAdvertisementUrl()).isPresent())
            return HousingDuplicateStatus.DUPLICATE;
        if (lead.getNeighbourhood() != null && lead.getAskingRent() != null) {
            List<HousingPropertyLead> candidates =
                    leadRepository.findByNeighbourhoodAndAskingRent(lead.getNeighbourhood(), lead.getAskingRent());
            for (HousingPropertyLead c : candidates) {
                if (similarity(lead.getPropertyDescription(), c.getPropertyDescription()) >= 0.6)
                    return HousingDuplicateStatus.REPOSTED;
            }
        }
        return HousingDuplicateStatus.UNIQUE;
    }

    private double similarity(String a, String b) {
        if (a == null || b == null)
            return 0;
        Set<String> sa = new HashSet<>(Arrays.asList(a.toLowerCase().split("\\W+")));
        Set<String> sb = new HashSet<>(Arrays.asList(b.toLowerCase().split("\\W+")));
        sa.remove(""); sb.remove("");
        if (sa.isEmpty() || sb.isEmpty())
            return 0;
        Set<String> inter = new HashSet<>(sa);
        inter.retainAll(sb);
        Set<String> union = new HashSet<>(sa);
        union.addAll(sb);
        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }
}
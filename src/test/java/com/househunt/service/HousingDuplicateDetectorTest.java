package com.househunt.service;

import com.househunt.model.entity.HousingPropertyLead;
import com.househunt.model.enums.HousingDuplicateStatus;
import com.househunt.repository.HousingPropertyLeadRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class HousingDuplicateDetectorTest {

    @Mock private HousingPropertyLeadRepository leadRepository;
    @InjectMocks private HousingDuplicateDetector detector;

    private HousingPropertyLead lead(String url, String desc) {
        return HousingPropertyLead.builder().advertisementUrl(url).propertyDescription(desc)
                .neighbourhood("Yaba").askingRent(new BigDecimal("500000")).build();
    }

    @Test
    void duplicateByUrl() {
        when(leadRepository.findByAdvertisementUrl("u1")).thenReturn(Optional.of(lead("u1", "x")));
        assertEquals(HousingDuplicateStatus.DUPLICATE, detector.detect(lead("u1", "x")));
    }

    @Test
    void repostedBySimilarity() {
        when(leadRepository.findByAdvertisementUrl("u2")).thenReturn(Optional.empty());
        HousingPropertyLead existing = lead("u2", "beautiful newly built 2 bedroom apartment in yaba");
        when(leadRepository.findByNeighbourhoodAndAskingRent("Yaba", new BigDecimal("500000")))
                .thenReturn(List.of(existing));
        HousingPropertyLead incoming = lead("u3", "beautiful newly built 2 bedroom apartment in yaba now");
        assertEquals(HousingDuplicateStatus.REPOSTED, detector.detect(incoming));
    }

    @Test
    void unique() {
        when(leadRepository.findByAdvertisementUrl("u4")).thenReturn(Optional.empty());
        when(leadRepository.findByNeighbourhoodAndAskingRent("Yaba", new BigDecimal("500000")))
                .thenReturn(List.of());
        assertEquals(HousingDuplicateStatus.UNIQUE, detector.detect(lead("u4", "a totally different listing")));
    }
}
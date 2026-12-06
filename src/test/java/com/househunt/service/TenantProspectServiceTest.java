package com.househunt.service;

import com.househunt.dto.acquisition.RentalIntentResult;
import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.RentalIntent;
import com.househunt.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TenantProspectServiceTest {

    @Mock private TenantProspectRepository prospectRepository;
    @Mock private TenantProspectActivityRepository activityRepository;
    @Mock private AcquisitionNeighbourhoodRepository neighbourhoodRepository;
    @Mock private AcquisitionCampaignRepository campaignRepository;
    @Mock private AcquisitionAgentActivityLogRepository activityLogRepository;
    @Mock private RentalIntentClassifier classifier;
    @Mock private ProspectLeadScoringService scoringService;

    @InjectMocks private TenantProspectService service;

    private TenantProspect prospect(String comment) {
        return TenantProspect.builder().sourcePlatform("tiktok").sourceCommentId("c1")
                .commentText(comment).build();
    }

    @Test
    void newProspectIsClassifiedAndSaved() {
        when(prospectRepository.existsBySourcePlatformAndSourceCommentId("tiktok", "c1")).thenReturn(false);
        when(neighbourhoodRepository.findByIsActiveTrueOrderByCityAscNameAsc()).thenReturn(List.of());
        when(campaignRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of());
        when(classifier.classify(anyString(), anyList())).thenReturn(RentalIntentResult.builder()
                .intent(RentalIntent.HOT_LEAD).confidence(90).reason("ok").build());
        when(scoringService.score(any())).thenReturn(85);
        when(prospectRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        TenantProspect saved = service.ingest(prospect("I need a 2 bedroom in Lekki"));
        assertEquals(RentalIntent.HOT_LEAD, saved.getIntentCategory());
        assertEquals(85, saved.getLeadScore());
        verify(prospectRepository, times(1)).save(any());
    }

    @Test
    void duplicateCommentIsNotSavedAgain() {
        TenantProspect existing = prospect("x");
        existing.setId(9L);
        when(prospectRepository.existsBySourcePlatformAndSourceCommentId("tiktok", "c1")).thenReturn(true);
        when(prospectRepository.findBySourcePlatformAndSourceCommentId("tiktok", "c1")).thenReturn(Optional.of(existing));

        TenantProspect result = service.ingest(prospect("I need a 2 bedroom in Lekki"));
        assertEquals(9L, result.getId());
        verify(prospectRepository, never()).save(any());
    }
}
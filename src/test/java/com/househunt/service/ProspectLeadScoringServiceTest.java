package com.househunt.service;

import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.RentalIntent;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProspectLeadScoringServiceTest {

    private final ProspectLeadScoringService scoring = new ProspectLeadScoringService();

    @Test
    void highPriorityWhenAllSignalsPresent() {
        ReflectionTestUtils.setField(scoring, "wHot", 25);
        ReflectionTestUtils.setField(scoring, "wWarm", 10);
        ReflectionTestUtils.setField(scoring, "wNeighbourhood", 15);
        ReflectionTestUtils.setField(scoring, "wBudget", 15);
        ReflectionTestUtils.setField(scoring, "wPropertyType", 10);
        ReflectionTestUtils.setField(scoring, "wBedrooms", 10);
        ReflectionTestUtils.setField(scoring, "wUrgency", 10);
        ReflectionTestUtils.setField(scoring, "wTimeframe", 5);

        TenantProspect p = TenantProspect.builder()
                .intentCategory(RentalIntent.HOT_LEAD).neighbourhood("Lekki")
                .budget(new BigDecimal("1500000")).propertyType("Apartment").bedrooms(2)
                .urgency("HIGH").rentalTimeframe("YEARLY").build();
        int score = scoring.score(p);
        assertTrue(score >= 80, "expected high priority, got " + score);
        assertEquals("HIGH", scoring.band(score));
    }

    @Test
    void lowPriorityWhenNoSignals() {
        ReflectionTestUtils.setField(scoring, "wHot", 25);
        ReflectionTestUtils.setField(scoring, "wWarm", 10);
        ReflectionTestUtils.setField(scoring, "wNeighbourhood", 15);
        ReflectionTestUtils.setField(scoring, "wBudget", 15);
        ReflectionTestUtils.setField(scoring, "wPropertyType", 10);
        ReflectionTestUtils.setField(scoring, "wBedrooms", 10);
        ReflectionTestUtils.setField(scoring, "wUrgency", 10);
        ReflectionTestUtils.setField(scoring, "wTimeframe", 5);

        TenantProspect p = TenantProspect.builder().intentCategory(RentalIntent.NOT_A_LEAD).build();
        int score = scoring.score(p);
        assertTrue(score < 40, "expected low priority, got " + score);
        assertEquals("LOW", scoring.band(score));
    }
}
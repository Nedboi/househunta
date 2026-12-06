package com.househunt.service;

import com.househunt.dto.acquisition.HousingClassificationResult;
import com.househunt.model.enums.HousingListingCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HousingAiClassifierTest {

    private final HousingAiClassifier classifier = new HousingAiClassifier();
    private final List<String> areas = List.of("Lekki", "Surulere", "Yaba", "Ikeja", "Ogudu");

    @Test
    void hotLeadWithRequirements() {
        HousingClassificationResult r = classifier.classify(
                "I need a 2 bedroom apartment in Lekki, budget 1.5m", areas);
        assertEquals(HousingListingCategory.NEW_LISTING, r.getCategory());
        assertEquals(2, r.getBedrooms());
        assertEquals("Lekki", r.getNeighbourhood());
        assertEquals(0, new java.math.BigDecimal("1500000").compareTo(r.getBudget()));
        assertTrue(r.getConfidence() >= 70);
    }

    @Test
    void nigerianSelfContainTerminology() {
        HousingClassificationResult r = classifier.classify(
                "Looking for self contain in Surulere, 800k", areas);
        assertEquals("Self Contain", r.getPropertyType());
        assertEquals(0, new java.math.BigDecimal("800000").compareTo(r.getBudget()));
        assertEquals("Surulere", r.getNeighbourhood());
    }

    @Test
    void miniFlatUrgent() {
        HousingClassificationResult r = classifier.classify("Need a mini flat urgently in Yaba", areas);
        assertEquals("Mini Flat", r.getPropertyType());
        assertEquals("HIGH", r.getUrgency());
        assertEquals("Yaba", r.getNeighbourhood());
    }

    @Test
    void nairaAmount() {
        HousingClassificationResult r = classifier.classify("Budget ₦1,500,000 for a flat in Ikeja", areas);
        assertEquals(0, new java.math.BigDecimal("1500000").compareTo(r.getBudget()));
    }

    @Test
    void complimentIsNotALead() {
        HousingClassificationResult r = classifier.classify("Nice apartment, looks beautiful", areas);
        assertEquals(HousingListingCategory.INSUFFICIENT_INFORMATION, r.getCategory());
    }

    @Test
    void emojiOnlyIsNotALead() {
        HousingClassificationResult r = classifier.classify("🔥🔥🔥", areas);
        assertEquals(HousingListingCategory.INSUFFICIENT_INFORMATION, r.getCategory());
    }

    @Test
    void intentWithoutDetailIsPotential() {
        HousingClassificationResult r = classifier.classify("I am looking", areas);
        assertEquals(HousingListingCategory.POTENTIAL_NEW_LISTING, r.getCategory());
    }
}
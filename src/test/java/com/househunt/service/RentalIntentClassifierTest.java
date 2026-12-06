package com.househunt.service;

import com.househunt.dto.acquisition.RentalIntentResult;
import com.househunt.model.enums.AcquisitionCity;
import com.househunt.model.enums.RentalIntent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RentalIntentClassifierTest {

    private final RentalIntentClassifier classifier = new RentalIntentClassifier();
    private final List<String> areas = List.of("Lekki", "Surulere", "Yaba", "Ikeja");

    @Test
    void hotLeadBedroomsAndLocation() {
        RentalIntentResult r = classifier.classify("I need a 2-bedroom in Lekki", areas);
        assertEquals(RentalIntent.HOT_LEAD, r.getIntent());
        assertEquals(2, r.getBedrooms());
        assertEquals("Lekki", r.getNeighbourhood());
    }

    @Test
    void hotLeadSelfContainBudget() {
        RentalIntentResult r = classifier.classify("Looking for self contain in Surulere, budget 800k", areas);
        assertEquals(RentalIntent.HOT_LEAD, r.getIntent());
        assertEquals("Self Contain", r.getPropertyType());
        assertEquals(0, new java.math.BigDecimal("800000").compareTo(r.getBudget()));
    }

    @Test
    void hotLeadUrgent() {
        RentalIntentResult r = classifier.classify("Please I need accommodation urgently in Yaba", areas);
        assertEquals(RentalIntent.HOT_LEAD, r.getIntent());
        assertEquals("HIGH", r.getUrgency());
        assertEquals("Yaba", r.getNeighbourhood());
    }

    @Test
    void warmLeadQuestion() {
        RentalIntentResult r = classifier.classify("Please, how can I get an apartment in Ikeja?", areas);
        assertEquals(RentalIntent.WARM_LEAD, r.getIntent());
    }

    @Test
    void warmLeadAlsoLooking() {
        RentalIntentResult r = classifier.classify("I'm also looking for a house.", areas);
        assertEquals(RentalIntent.WARM_LEAD, r.getIntent());
    }

    @Test
    void warmLeadCityOnly() {
        RentalIntentResult r = classifier.classify("Any available apartment in Lagos?", areas);
        assertEquals(RentalIntent.WARM_LEAD, r.getIntent());
        assertEquals(AcquisitionCity.LAGOS, r.getCity());
    }

    @Test
    void coldLeadCompliment() {
        RentalIntentResult r = classifier.classify("Nice apartment.", areas);
        assertEquals(RentalIntent.COLD_LEAD, r.getIntent());
    }

    @Test
    void coldLeadPriceQuestion() {
        RentalIntentResult r = classifier.classify("How much is this?", areas);
        assertEquals(RentalIntent.COLD_LEAD, r.getIntent());
    }

    @Test
    void notALeadEmoji() {
        RentalIntentResult r = classifier.classify("🔥🔥🔥", areas);
        assertEquals(RentalIntent.NOT_A_LEAD, r.getIntent());
    }

    @Test
    void budgetMillionWithLocation() {
        RentalIntentResult r = classifier.classify("My budget is 1.5m, looking for an apartment in Ikeja", areas);
        assertEquals(RentalIntent.HOT_LEAD, r.getIntent());
        assertEquals(0, new java.math.BigDecimal("1500000").compareTo(r.getBudget()));
        assertEquals("Ikeja", r.getNeighbourhood());
    }
}
package com.househunt.service;

import com.househunt.model.entity.AcquisitionNeighbourhood;
import com.househunt.model.enums.AcquisitionCity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HousingSearchQueryGeneratorTest {

    private final HousingSearchQueryGenerator generator = new HousingSearchQueryGenerator();

    @Test
    void generatesNeighbourhoodQueries() {
        AcquisitionNeighbourhood n = AcquisitionNeighbourhood.builder()
                .name("Surulere").city(AcquisitionCity.LAGOS).build();
        List<String> q = generator.generate(n);
        assertTrue(q.contains("Houses for rent Surulere"));
        assertTrue(q.contains("Apartment for rent Surulere"));
        assertTrue(q.contains("Self contain for rent Surulere"));
        assertTrue(q.contains("2 bedroom apartment for rent Surulere"));
    }

    @Test
    void includesAliasVariations() {
        AcquisitionNeighbourhood n = AcquisitionNeighbourhood.builder()
                .name("Lekki Phase 1").city(AcquisitionCity.LAGOS).aliases("[\"Lekki 1\"]").build();
        List<String> q = generator.generate(n);
        assertTrue(q.contains("Houses for rent Lekki 1"));
    }
}
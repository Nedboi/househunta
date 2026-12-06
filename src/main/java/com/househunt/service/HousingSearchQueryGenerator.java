package com.househunt.service;

import com.househunt.model.entity.AcquisitionNeighbourhood;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Generates neighbourhood-specific rental search queries using Nigerian
 * rental terminology and alternative spellings.
 */
@Service
public class HousingSearchQueryGenerator {

    private static final String[] TEMPLATES = {
            "Houses for rent %s",
            "Apartment for rent %s",
            "Flat for rent %s",
            "Self contain for rent %s",
            "1 bedroom apartment for rent %s",
            "2 bedroom apartment for rent %s",
            "3 bedroom apartment for rent %s"
    };

    public List<String> generate(AcquisitionNeighbourhood n) {
        Set<String> queries = new LinkedHashSet<>();
        for (String t : TEMPLATES) {
            queries.add(String.format(t, n.getName()));
        }
        // alias-based variations
        List<String> aliases = parseAliases(n.getAliases());
        for (String alias : aliases) {
            queries.add(String.format(TEMPLATES[0], alias));
            queries.add(String.format(TEMPLATES[1], alias));
        }
        return new ArrayList<>(queries);
    }

    public List<String> generateAll(List<AcquisitionNeighbourhood> neighbourhoods) {
        List<String> all = new ArrayList<>();
        for (AcquisitionNeighbourhood n : neighbourhoods) {
            all.addAll(generate(n));
        }
        return all;
    }

    private List<String> parseAliases(String json) {
        List<String> out = new ArrayList<>();
        if (json == null || json.isBlank())
            return out;
        String cleaned = json.replaceAll("[\\[\\]\"]", "");
        for (String s : cleaned.split(",")) {
            if (!s.isBlank())
                out.add(s.trim());
        }
        return out;
    }
}
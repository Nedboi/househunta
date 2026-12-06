package com.househunt.service;

import com.househunt.dto.acquisition.HousingClassificationResult;
import com.househunt.model.enums.HousingListingCategory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Nigerian-rental-aware classifier. Deterministic (no external provider) so it
 * works offline; the HouseHunta AI provider configuration can be layered on top.
 */
@Service
public class HousingAiClassifier {

    private static final Pattern MILLION = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:m|mm|million)\\b");
    private static final Pattern THOUSAND = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*k\\b");
    private static final Pattern NAIRA = Pattern.compile("₦\\s*([\\d,]+(?:\\.\\d+)?)");
    private static final Pattern PLAIN = Pattern.compile("(\\d{4,}(?:,[\\d]{3})*)");
    private static final Pattern BEDS = Pattern.compile("(\\d+)[\\s-]*(?:bed|beds|bedroom|bedrooms)\\b");

    private static final String[] STRONG_INTENT = {
            "looking", "need", "wanted", "want", "searching", "any available", "who has",
            "help me", "house hunting", "to rent", "for rent", "accommodation", "need a place"
    };
    private static final String[] PROPERTY_NOUNS = {
            "self contain", "selfcon", "mini flat", "room and parlour", "apartment", "flat", "duplex", "house", "studio"
    };
    private static final String[] COLD = { "how much", "nice", "beautiful", "love", "wow", "gorgeous", "fine" };

    public HousingClassificationResult classify(String text, List<String> neighbourhoods) {
        String t = text == null ? "" : text.toLowerCase(Locale.ROOT);
        HousingClassificationResult r = new HousingClassificationResult();

        r.setPropertyType(detectPropertyType(t));
        r.setBedrooms(detectBedrooms(t));
        r.setBudget(detectBudget(t));
        r.setNeighbourhood(detectNeighbourhood(t, neighbourhoods));
        r.setUrgency(detectUrgency(t));
        r.setTimeframe(detectTimeframe(t));

        boolean strongIntent = containsAny(t, STRONG_INTENT);
        boolean hasRequirement = r.getNeighbourhood() != null || r.getBudget() != null || r.getBedrooms() != null;
        boolean intent = strongIntent || (containsAny(t, PROPERTY_NOUNS) && hasRequirement);
        boolean hasSignal = hasRequirement || r.getPropertyType() != null;
        boolean cold = containsAny(t, COLD);

        int signals = countSignals(r);
        if (intent && hasSignal) {
            r.setCategory(HousingListingCategory.NEW_LISTING);
            r.setConfidence(Math.min(98, 70 + signals * 8));
            r.setReason("Explicit rental intent with " + signals + " requirement(s): " + describe(r));
        } else if (intent) {
            r.setCategory(HousingListingCategory.POTENTIAL_NEW_LISTING);
            r.setConfidence(60);
            r.setReason("Rental interest expressed but limited requirement detail.");
        } else if (cold) {
            r.setCategory(HousingListingCategory.INSUFFICIENT_INFORMATION);
            r.setConfidence(45);
            r.setReason("General interest/compliment without a stated accommodation requirement.");
        } else {
            r.setCategory(HousingListingCategory.INSUFFICIENT_INFORMATION);
            r.setConfidence(35);
            r.setReason("No clear rental intent or requirement found.");
        }
        return r;
    }

    private String detectPropertyType(String t) {
        if (t.contains("self contain") || t.contains("selfcon")) return "Self Contain";
        if (t.contains("mini flat")) return "Mini Flat";
        if (t.contains("room and parlour")) return "Room and Parlour";
        if (t.contains("duplex")) return "Duplex";
        Matcher b = BEDS.matcher(t);
        if (b.find()) return b.group(1) + " Bedroom Apartment";
        if (t.contains("flat")) return "Flat";
        if (t.contains("apartment")) return "Apartment";
        if (t.contains("studio")) return "Studio";
        if (t.contains("house")) return "House";
        return null;
    }

    private Integer detectBedrooms(String t) {
        Matcher b = BEDS.matcher(t);
        return b.find() ? Integer.parseInt(b.group(1)) : null;
    }

    private BigDecimal detectBudget(String t) {
        Matcher m = MILLION.matcher(t);
        if (m.find()) return new BigDecimal(m.group(1)).multiply(new BigDecimal("1000000"));
        Matcher k = THOUSAND.matcher(t);
        if (k.find()) return new BigDecimal(k.group(1)).multiply(new BigDecimal("1000"));
        Matcher n = NAIRA.matcher(t);
        if (n.find()) return new BigDecimal(n.group(1).replaceAll(",", ""));
        Matcher p = PLAIN.matcher(t);
        if (p.find()) return new BigDecimal(p.group(1).replaceAll(",", ""));
        return null;
    }

    private String detectNeighbourhood(String t, List<String> neighbourhoods) {
        if (neighbourhoods == null)
            return null;
        for (String n : neighbourhoods) {
            if (n != null && t.contains(n.toLowerCase(Locale.ROOT)))
                return n;
        }
        return null;
    }

    private String detectUrgency(String t) {
        if (t.contains("urgent") || t.contains("urgently") || t.contains("asap") || t.contains("immediately"))
            return "HIGH";
        if (t.contains("next month") || t.contains("soon"))
            return "MEDIUM";
        return null;
    }

    private String detectTimeframe(String t) {
        if (t.contains("yearly") || t.contains("annual")) return "YEARLY";
        if (t.contains("monthly")) return "MONTHLY";
        if (t.contains("now") || t.contains("immediate")) return "IMMEDIATE";
        return null;
    }

    private int countSignals(HousingClassificationResult r) {
        int c = 0;
        if (r.getNeighbourhood() != null) c++;
        if (r.getBudget() != null) c++;
        if (r.getPropertyType() != null) c++;
        if (r.getBedrooms() != null) c++;
        return c;
    }

    private String describe(HousingClassificationResult r) {
        StringBuilder sb = new StringBuilder();
        if (r.getPropertyType() != null) sb.append(r.getPropertyType());
        if (r.getBedrooms() != null) sb.append(sb.length() > 0 ? " " : "").append(r.getBedrooms()).append(" bed");
        if (r.getNeighbourhood() != null) sb.append(sb.length() > 0 ? " in " : "").append(r.getNeighbourhood());
        if (r.getBudget() != null) sb.append(sb.length() > 0 ? ", budget " : "budget ").append("₦").append(r.getBudget());
        return sb.toString();
    }

    private boolean containsAny(String t, String[] needles) {
        for (String n : needles) {
            if (t.contains(n))
                return true;
        }
        return false;
    }
}
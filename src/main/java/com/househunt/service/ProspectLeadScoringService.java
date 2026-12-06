package com.househunt.service;

import com.househunt.model.entity.TenantProspect;
import com.househunt.model.enums.RentalIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Configurable 0–100 lead scoring. Weights are admin-tunable via properties.
 * Scores are internal prioritisation only, not proof of purchase intent.
 */
@Service
public class ProspectLeadScoringService {

    @Value("${acquisition.prospects.scoring.hot:25}") private int wHot;
    @Value("${acquisition.prospects.scoring.warm:10}") private int wWarm;
    @Value("${acquisition.prospects.scoring.neighbourhood:15}") private int wNeighbourhood;
    @Value("${acquisition.prospects.scoring.budget:15}") private int wBudget;
    @Value("${acquisition.prospects.scoring.propertyType:10}") private int wPropertyType;
    @Value("${acquisition.prospects.scoring.bedrooms:10}") private int wBedrooms;
    @Value("${acquisition.prospects.scoring.urgency:10}") private int wUrgency;
    @Value("${acquisition.prospects.scoring.timeframe:5}") private int wTimeframe;

    public int score(TenantProspect p) {
        int s = 0;
        if (p.getIntentCategory() == RentalIntent.HOT_LEAD) s += wHot;
        else if (p.getIntentCategory() == RentalIntent.WARM_LEAD) s += wWarm;
        if (p.getNeighbourhood() != null) s += wNeighbourhood;
        if (p.getBudget() != null) s += wBudget;
        if (p.getPropertyType() != null) s += wPropertyType;
        if (p.getBedrooms() != null) s += wBedrooms;
        if ("HIGH".equals(p.getUrgency())) s += wUrgency;
        else if ("MEDIUM".equals(p.getUrgency())) s += wUrgency / 2;
        if (p.getRentalTimeframe() != null) s += wTimeframe;
        return Math.max(0, Math.min(100, s));
    }

    public String band(int score) {
        if (score >= 80) return "HIGH";
        if (score >= 60) return "QUALIFIED";
        if (score >= 40) return "DEVELOPING";
        return "LOW";
    }
}
package com.househunt.model.scoring;

import com.househunt.model.entity.Property;
import com.househunt.model.entity.SocialProfile;
import com.househunt.model.entity.TenantProfile;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Enhanced ML-ready tenant scoring model
 * Implements weighted scoring with property-specific adjustments
 * 
 * Scoring Weights:
 * - Verification Status: 30%
 * - Response Time: 20%
 * - Rental History: 20%
 * - Profile Completeness: 15%
 * - Social Proof: 15%
 */
public class TenantScoringModel {

    // Configurable weights (can be adjusted via A/B testing)
    private static final double WEIGHT_VERIFICATION = 0.30;
    private static final double WEIGHT_RESPONSE_TIME = 0.20;
    private static final double WEIGHT_RENTAL_HISTORY = 0.20;
    private static final double WEIGHT_COMPLETENESS = 0.15;
    private static final double WEIGHT_SOCIAL_PROOF = 0.15;

    // Response time thresholds (in hours)
    private static final double EXCELLENT_RESPONSE_HOURS = 2.0;
    private static final double GOOD_RESPONSE_HOURS = 12.0;
    private static final double ACCEPTABLE_RESPONSE_HOURS = 48.0;

    // Rental history thresholds (in years)
    private static final double EXCELLENT_RENTAL_YEARS = 3.0;
    private static final double GOOD_RENTAL_YEARS = 1.0;
    private static final double MAX_RENTAL_YEARS = 10.0;

    /**
     * Calculate comprehensive tenant score for a specific property
     * 
     * @param tenant               Tenant profile
     * @param property             Property being matched
     * @param socialProfiles       Tenant's social profiles
     * @param avgResponseTimeHours Average response time in hours (null if unknown)
     * @return Score from 0.0 to 100.0
     */
    public static double calculateScore(TenantProfile tenant, Property property,
            List<SocialProfile> socialProfiles, Double avgResponseTimeHours) {

        // Hard filters - must pass all to be considered
        if (!passesHardFilters(tenant, property)) {
            return 0.0;
        }

        double score = 0.0;

        // 1. Verification Score (30%)
        score += calculateVerificationScore(tenant) * WEIGHT_VERIFICATION;

        // 2. Response Time Score (20%)
        score += calculateResponseTimeScore(avgResponseTimeHours) * WEIGHT_RESPONSE_TIME;

        // 3. Rental History Score (20%)
        score += calculateRentalHistoryScore(tenant) * WEIGHT_RENTAL_HISTORY;

        // 4. Profile Completeness Score (15%)
        score += calculateCompletenessScore(tenant) * WEIGHT_COMPLETENESS;

        // 5. Social Proof Score (15%)
        score += calculateSocialProofScore(socialProfiles) * WEIGHT_SOCIAL_PROOF;

        // Property-specific multiplier
        score *= calculatePropertyMatchMultiplier(tenant, property);

        // Normalize to 0-100 scale
        return Math.min(100.0, Math.max(0.0, score));
    }

    /**
     * MEDIUM-5 FIX: Calculate score with human-readable explanation
     * Returns both the score and a breakdown explanation for the user
     */
    public static ScoreWithExplanation calculateScoreWithExplanation(TenantProfile tenant, Property property,
            List<SocialProfile> socialProfiles, Double avgResponseTimeHours) {

        double score = calculateScore(tenant, property, socialProfiles, avgResponseTimeHours);
        String explanation = generateScoreExplanation(tenant, property, socialProfiles, avgResponseTimeHours, score);

        return ScoreWithExplanation.builder()
                .score(score)
                .explanation(explanation)
                .breakdown(calculateScoreWithBreakdown(tenant, property, socialProfiles, avgResponseTimeHours))
                .build();
    }

    /**
     * MEDIUM-5 FIX: Generate human-readable explanation of the score
     */
    private static String generateScoreExplanation(TenantProfile tenant, Property property,
            List<SocialProfile> socialProfiles, Double avgResponseTimeHours, double finalScore) {

        StringBuilder sb = new StringBuilder();

        if (finalScore >= 80) {
            sb.append("Excellent match! ");
        } else if (finalScore >= 60) {
            sb.append("Good match. ");
        } else if (finalScore >= 40) {
            sb.append("Moderate match. ");
        } else {
            sb.append("Low match score. ");
        }

        // Verification
        if (Boolean.TRUE.equals(tenant.getIsVerified())) {
            sb.append("✅ Verified tenant. ");
        } else {
            sb.append("⚠️ Not yet verified. ");
        }

        // Response time
        if (avgResponseTimeHours != null) {
            if (avgResponseTimeHours <= 2) {
                sb.append("✅ Very responsive. ");
            } else if (avgResponseTimeHours <= 12) {
                sb.append("✅ Responsive. ");
            } else if (avgResponseTimeHours <= 48) {
                sb.append("⚠️ Moderate response time. ");
            } else {
                sb.append("❌ Slow response time. ");
            }
        }

        // Budget alignment
        if (property != null && property.getRentAmount() != null) {
            Integer minBudget = tenant.getMinBudget();
            Integer maxBudget = tenant.getMaxBudget();
            int rent = property.getRentAmount().intValue();

            if (minBudget != null && maxBudget != null) {
                if (rent >= minBudget && rent <= maxBudget) {
                    sb.append("✅ Within budget. ");
                } else if (rent > maxBudget) {
                    sb.append("❌ Over budget. ");
                } else {
                    sb.append("⚠️ Below minimum budget. ");
                }
            }
        }

        // Profile completeness
        Integer completeness = tenant.getProfileCompletenessScore();
        if (completeness != null && completeness >= 80) {
            sb.append("✅ Complete profile. ");
        } else if (completeness != null && completeness >= 50) {
            sb.append("⚠️ Profile partially complete. ");
        } else {
            sb.append("❌ Incomplete profile. ");
        }

        // Social proof
        if (socialProfiles != null && !socialProfiles.isEmpty()) {
            sb.append("✅ Has social profiles. ");
        }

        return sb.toString().trim();
    }

    /**
     * MEDIUM-5 FIX: Score with explanation DTO
     */
    @lombok.Data
    @lombok.Builder
    public static class ScoreWithExplanation {
        private double score;
        private String explanation;
        private ScoreBreakdown breakdown;
    }

    /**
     * Hard filters - tenant must pass all to be eligible
     */
    private static boolean passesHardFilters(TenantProfile tenant, Property property) {
        // Must have a user account
        if (tenant.getUser() == null || !tenant.getUser().getIsActive()) {
            return false;
        }

        // Must not be soft-deleted
        if (Boolean.TRUE.equals(tenant.getIsDeleted())) {
            return false;
        }

        // Property-specific filters
        if (property != null) {
            // Budget check
            if (!matchesBudget(tenant, property)) {
                return false;
            }

            // Availability check
            if (!matchesAvailability(property)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Verification Score (0-100)
     * KYC/identity verification status
     */
    private static double calculateVerificationScore(TenantProfile tenant) {
        double score = 0.0;

        // Verified status (70 points)
        if (Boolean.TRUE.equals(tenant.getIsVerified())) {
            score += 70.0;
        }

        // Income verified (30 points)
        if (Boolean.TRUE.equals(tenant.getIncomeVerified())) {
            score += 30.0;
        }

        return score;
    }

    /**
     * Response Time Score (0-100)
     * Faster response = higher score
     * Rewards tenants who respond quickly to landlord messages
     */
    private static double calculateResponseTimeScore(Double avgResponseTimeHours) {
        if (avgResponseTimeHours == null) {
            // No data - give benefit of the doubt (neutral score)
            return 50.0;
        }

        if (avgResponseTimeHours <= EXCELLENT_RESPONSE_HOURS) {
            return 100.0;
        } else if (avgResponseTimeHours <= GOOD_RESPONSE_HOURS) {
            // Linear interpolation between 60-100
            double ratio = 1.0 - ((avgResponseTimeHours - EXCELLENT_RESPONSE_HOURS) /
                    (GOOD_RESPONSE_HOURS - EXCELLENT_RESPONSE_HOURS));
            return 60.0 + (40.0 * ratio);
        } else if (avgResponseTimeHours <= ACCEPTABLE_RESPONSE_HOURS) {
            // Linear interpolation between 20-60
            double ratio = 1.0 - ((avgResponseTimeHours - GOOD_RESPONSE_HOURS) /
                    (ACCEPTABLE_RESPONSE_HOURS - GOOD_RESPONSE_HOURS));
            return 20.0 + (40.0 * ratio);
        } else {
            // Very slow response
            return Math.max(0.0, 20.0 - (avgResponseTimeHours - ACCEPTABLE_RESPONSE_HOURS));
        }
    }

    /**
     * Rental History Score (0-100)
     * Longer positive rental history = higher score
     * Penalizes eviction history
     */
    private static double calculateRentalHistoryScore(TenantProfile tenant) {
        double score = 0.0;

        // Eviction history is a major penalty
        if (Boolean.TRUE.equals(tenant.getHasEvictionHistory())) {
            return 0.0; // Automatic disqualification from this component
        }

        // Rental history years
        Integer years = tenant.getRentalHistoryYears();
        if (years != null && years > 0) {
            // Cap at maximum for scoring purposes
            double effectiveYears = Math.min(years, MAX_RENTAL_YEARS);

            if (effectiveYears >= EXCELLENT_RENTAL_YEARS) {
                score = 100.0;
            } else if (effectiveYears >= GOOD_RENTAL_YEARS) {
                // Linear interpolation between 50-100
                double ratio = (effectiveYears - GOOD_RENTAL_YEARS) /
                        (EXCELLENT_RENTAL_YEARS - GOOD_RENTAL_YEARS);
                score = 50.0 + (50.0 * ratio);
            } else {
                // Some history but less than 1 year
                score = effectiveYears * 50.0;
            }
        }

        // Bonus for previous landlord contact provided
        if (tenant.getPreviousLandlordContact() != null &&
                !tenant.getPreviousLandlordContact().trim().isEmpty()) {
            score = Math.min(100.0, score + 15.0);
        }

        return score;
    }

    /**
     * Profile Completeness Score (0-100)
     * Uses existing profileCompletenessScore field
     */
    private static double calculateCompletenessScore(TenantProfile tenant) {
        Integer completeness = tenant.getProfileCompletenessScore();
        return completeness != null ? completeness : 0.0;
    }

    /**
     * Social Proof Score (0-100)
     * More verified social profiles = higher score
     */
    private static double calculateSocialProofScore(List<SocialProfile> socialProfiles) {
        if (socialProfiles == null || socialProfiles.isEmpty()) {
            return 0.0;
        }

        double score = 0.0;

        for (SocialProfile profile : socialProfiles) {
            // Base points for having a social profile
            score += 15.0;

            // Bonus for verified profiles
            if (Boolean.TRUE.equals(profile.getIsVerified())) {
                score += 10.0;
            }
        }

        // Cap at 100
        return Math.min(100.0, score);
    }

    /**
     * Property-specific match multiplier (0.8 - 1.2)
     * Adjusts score based on how well tenant matches specific property
     */
    private static double calculatePropertyMatchMultiplier(TenantProfile tenant, Property property) {
        if (property == null) {
            return 1.0; // No adjustment if no property context
        }

        double multiplier = 1.0;

        // Budget alignment bonus
        if (isBudgetWellAligned(tenant, property)) {
            multiplier += 0.1; // +10% for well-aligned budget
        }

        // Move-in date alignment
        if (isMoveInDateAligned(tenant, property)) {
            multiplier += 0.1; // +10% for aligned move-in dates
        }

        return Math.min(1.2, Math.max(0.8, multiplier));
    }

    /**
     * Check if tenant's budget is well-aligned with property rent
     * (within 20% of their preferred range)
     */
    private static boolean isBudgetWellAligned(TenantProfile tenant, Property property) {
        if (property.getRentAmount() == null) {
            return false;
        }

        Integer minBudget = tenant.getMinBudget();
        Integer maxBudget = tenant.getMaxBudget();

        if (minBudget == null || maxBudget == null) {
            return false;
        }

        int rent = property.getRentAmount().intValue();
        int tenantMidpoint = (minBudget + maxBudget) / 2;
        int tolerance = (maxBudget - minBudget) / 2;

        // Check if rent is within 20% of tenant's budget midpoint
        return Math.abs(rent - tenantMidpoint) <= tolerance * 1.2;
    }

    /**
     * Check if move-in dates are aligned
     */
    private static boolean isMoveInDateAligned(TenantProfile tenant, Property property) {
        if (tenant.getMoveInDate() == null || property.getAvailableFrom() == null) {
            return true; // No data = assume aligned
        }

        // Tenant wants to move in within 30 days of availability
        long daysDiff = Math.abs(
                java.time.temporal.ChronoUnit.DAYS.between(
                        tenant.getMoveInDate(), property.getAvailableFrom()));

        return daysDiff <= 30;
    }

    /**
     * Budget matching (hard filter)
     */
    private static boolean matchesBudget(TenantProfile tenant, Property property) {
        if (property.getRentAmount() == null) {
            return true;
        }

        // If tenant hasn't set budget, allow all
        if (tenant.getMinBudget() == null && tenant.getMaxBudget() == null) {
            return true;
        }

        int rent = property.getRentAmount().intValue();

        if (tenant.getMinBudget() != null && rent < tenant.getMinBudget()) {
            return false; // Property is too cheap
        }

        if (tenant.getMaxBudget() != null && rent > tenant.getMaxBudget()) {
            return false; // Property is too expensive
        }

        return true;
    }

    /**
     * Availability matching (hard filter)
     */
    private static boolean matchesAvailability(Property property) {
        if (property == null) {
            return true;
        }

        if (Boolean.FALSE.equals(property.getIsAvailable())) {
            return false;
        }

        if (property.getAvailableFrom() != null) {
            return !property.getAvailableFrom().isAfter(java.time.LocalDate.now());
        }

        return true;
    }

    /**
     * Score breakdown for transparency and debugging
     */
    @Data
    @Builder
    public static class ScoreBreakdown {
        private double verificationScore;
        private double responseTimeScore;
        private double rentalHistoryScore;
        private double completenessScore;
        private double socialProofScore;
        private double propertyMultiplier;
        private double finalScore;
    }

    /**
     * Calculate score with detailed breakdown
     */
    public static ScoreBreakdown calculateScoreWithBreakdown(TenantProfile tenant,
            Property property,
            List<SocialProfile> socialProfiles,
            Double avgResponseTimeHours) {

        double verificationScore = calculateVerificationScore(tenant);
        double responseTimeScore = calculateResponseTimeScore(avgResponseTimeHours);
        double rentalHistoryScore = calculateRentalHistoryScore(tenant);
        double completenessScore = calculateCompletenessScore(tenant);
        double socialProofScore = calculateSocialProofScore(socialProfiles);
        double propertyMultiplier = calculatePropertyMatchMultiplier(tenant, property);

        double weightedScore = (verificationScore * WEIGHT_VERIFICATION) +
                (responseTimeScore * WEIGHT_RESPONSE_TIME) +
                (rentalHistoryScore * WEIGHT_RENTAL_HISTORY) +
                (completenessScore * WEIGHT_COMPLETENESS) +
                (socialProofScore * WEIGHT_SOCIAL_PROOF);

        double finalScore = Math.min(100.0, Math.max(0.0, weightedScore * propertyMultiplier));

        return ScoreBreakdown.builder()
                .verificationScore(verificationScore)
                .responseTimeScore(responseTimeScore)
                .rentalHistoryScore(rentalHistoryScore)
                .completenessScore(completenessScore)
                .socialProofScore(socialProofScore)
                .propertyMultiplier(propertyMultiplier)
                .finalScore(finalScore)
                .build();
    }
}
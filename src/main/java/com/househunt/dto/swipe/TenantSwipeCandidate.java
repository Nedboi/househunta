package com.househunt.dto.swipe;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantSwipeCandidate {

    private Long tenantId;
    private Long userId;

    // PRIVACY: Only first name shown before match
    private String firstName;

    // PRIVACY: Last name hidden before match - set to null
    private String lastName;

    private String profileImageUrl;
    private Integer age;

    // PRIVACY: Bio hidden before match - set to null
    private String bio;

    // Verification status
    private Boolean isVerified;

    // PRIVACY: Income verification hidden before match - set to null
    private Boolean incomeVerified;

    // Preference matching fields (shown for filtering)
    private String maritalStatus;
    private String employmentType;
    private String educationLevel;

    // PRIVACY: Income range hidden before match - set to null
    private String incomeRange;

    // PRIVACY: Rental history hidden before match - set to null
    private Integer rentalHistoryYears;

    // PRIVACY: Eviction history hidden before match - set to null
    private Boolean hasEvictionHistory;

    // PRIVACY: Social profiles hidden before match - only count shown
    private List<SocialProfileDto> socialProfiles;
    private Integer socialProfileCount;

    // Profile completeness
    private Integer profileCompletenessScore;

    // Ranking score (calculated)
    private Double rankingScore;

    // Application timestamp
    private LocalDateTime appliedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SocialProfileDto {
        private String platform;
        // profileUrl hidden for privacy - only shown after match
        private Boolean isVerified;
    }
}
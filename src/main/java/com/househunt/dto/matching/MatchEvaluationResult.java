package com.househunt.dto.matching;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of evaluating a renter against a property's enabled criteria.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEvaluationResult {

    @Builder.Default
    private boolean eligible = false;

    @Builder.Default
    private List<String> mandatoryPassed = new ArrayList<>();

    @Builder.Default
    private List<String> mandatoryFailed = new ArrayList<>();

    @Builder.Default
    private List<String> optionalPassed = new ArrayList<>();

    @Builder.Default
    private List<String> optionalFailed = new ArrayList<>();

    private String notes;

    private Integer score;
}
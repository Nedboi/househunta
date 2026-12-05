package com.househunt.dto.hh;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    private boolean passed;
    private List<String> errors;
    private List<String> warnings;
    private List<String> flags;
    private boolean requiresAdminReview;
}

package com.househunt.dto.hh;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateCheckResult {
    private boolean isDuplicate;
    private Long existingPropertyId;
    private BigDecimal confidence;
    private String reason;
}

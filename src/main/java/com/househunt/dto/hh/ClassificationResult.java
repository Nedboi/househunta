package com.househunt.dto.hh;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassificationResult {
    private String messageType;
    private BigDecimal confidence;
    private Boolean isPropertyAd;
    private String reason;
    private Map<String, Object> details;
    private List<String> flags;
}

package com.househunt.dto.ai;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReasoningConfig {

    @Builder.Default
    private Boolean enabled = false;

    @Builder.Default
    private Integer effort = null;
}

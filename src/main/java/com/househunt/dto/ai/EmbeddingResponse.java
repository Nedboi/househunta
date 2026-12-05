package com.househunt.dto.ai;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmbeddingResponse {

    private List<Float> embedding;
    private Integer inputTokens;
    private String model;
}

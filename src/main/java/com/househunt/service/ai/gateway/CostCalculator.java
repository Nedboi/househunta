package com.househunt.service.ai.gateway;

import com.househunt.model.entity.ai.AiModel;
import com.househunt.repository.ai.AiModelRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Slf4j
@Service
public class CostCalculator {

    private final AiModelRepository modelRegistry;

    public CostCalculator(AiModelRepository modelRegistry) {
        this.modelRegistry = modelRegistry;
    }

    public Double calculateCost(String providerName, String modelIdentifier, Integer inputTokens, Integer outputTokens) {
        if (inputTokens == null && outputTokens == null) return 0.0;
        Optional<AiModel> model = modelRegistry.findByModelIdentifier(modelIdentifier);
        if (model.isEmpty()) return 0.0;
        AiModel m = model.get();
        if (Boolean.TRUE.equals(m.getIsFree())) return 0.0;

        BigDecimal inPrice = m.getInputPricePer1m() != null ? m.getInputPricePer1m() : BigDecimal.ZERO;
        BigDecimal outPrice = m.getOutputPricePer1m() != null ? m.getOutputPricePer1m() : BigDecimal.ZERO;

        BigDecimal inTokens = inputTokens != null ? BigDecimal.valueOf(inputTokens) : BigDecimal.ZERO;
        BigDecimal outTokens = outputTokens != null ? BigDecimal.valueOf(outputTokens) : BigDecimal.ZERO;

        BigDecimal cost = inPrice.multiply(inTokens).divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP)
                .add(outPrice.multiply(outTokens).divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP));
        return cost.doubleValue();
    }

    public Double round(Double value) {
        if (value == null) return 0.0;
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).doubleValue();
    }
}

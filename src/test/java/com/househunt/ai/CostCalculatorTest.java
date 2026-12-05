package com.househunt.ai;

import com.househunt.service.ai.gateway.CostCalculator;
import com.househunt.model.entity.ai.AiModel;
import com.househunt.repository.ai.AiModelRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cost Calculator Tests")
class CostCalculatorTest {

    @Mock
    private AiModelRepository modelRepository;

    @InjectMocks
    private CostCalculator costCalculator;

    @Test
    @DisplayName("free model costs zero")
    void freeModelZeroCost() {
        AiModel free = new AiModel();
        free.setIsFree(true);
        when(modelRepository.findByModelIdentifier("free-model")).thenReturn(Optional.of(free));
        Double cost = costCalculator.calculateCost("provider", "free-model", 1000, 1000);
        assertEquals(0.0, cost);
    }

    @Test
    @DisplayName("paid model cost calculation")
    void paidModelCost() {
        AiModel paid = new AiModel();
        paid.setIsFree(false);
        paid.setInputPricePer1m(BigDecimal.valueOf(1.50));
        paid.setOutputPricePer1m(BigDecimal.valueOf(3.00));
        when(modelRepository.findByModelIdentifier("paid-model")).thenReturn(Optional.of(paid));
        Double cost = costCalculator.calculateCost("provider", "paid-model", 1_000_000, 1_000_000);
        assertEquals(4.50, cost, 0.001);
    }

    @Test
    @DisplayName("unknown model returns zero cost")
    void unknownModelZeroCost() {
        when(modelRepository.findByModelIdentifier("unknown")).thenReturn(Optional.empty());
        assertEquals(0.0, costCalculator.calculateCost("provider", "unknown", 100, 100));
    }

    @Test
    @DisplayName("null tokens treated as zero")
    void nullTokensZero() {
        assertEquals(0.0, costCalculator.calculateCost("p", "m", null, null));
    }
}

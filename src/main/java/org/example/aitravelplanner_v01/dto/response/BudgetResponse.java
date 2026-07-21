package org.example.aitravelplanner_v01.dto.response;

import java.math.BigDecimal;

/**
 * Data Transfer Object representing financial budget details.
 */
public record BudgetResponse(
        Long id,
        BigDecimal totalBudget,
        BigDecimal estimatedCost,
        BigDecimal actualCost,
        String currency,
        Boolean isOverBudget
) {}

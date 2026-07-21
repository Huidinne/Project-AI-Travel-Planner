package org.example.aitravelplanner_v01.dto.response.ai;

import java.util.List;

/**
 * Data Transfer Object representing AI budget optimization advice.
 */
public record AiBudgetOptimizationResponse(
        Boolean isOverBudget,
        String analysis,
        List<String> recommendations
) {}

package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.response.BudgetResponse;
import org.example.aitravelplanner_v01.entity.Budget;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting {@link Budget} entity to DTO responses.
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface BudgetMapper {

    @Mapping(target = "isOverBudget", expression = "java(isOverBudget(budget))")
    BudgetResponse toBudgetResponse(Budget budget);

    /**
     * Helper method to determine if estimated cost exceeds total budget.
     *
     * @param budget the budget entity
     * @return true if estimated cost exceeds budget, false otherwise
     */
    default Boolean isOverBudget(Budget budget) {
        if (budget == null || budget.getTotalBudget() == null || budget.getEstimatedCost() == null) {
            return false;
        }
        return budget.getEstimatedCost().compareTo(budget.getTotalBudget()) > 0;
    }
}

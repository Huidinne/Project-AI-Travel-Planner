package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.BudgetResponse;
import org.example.aitravelplanner_v01.service.BudgetService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller exposing API endpoints for trip budget management.
 */
@RestController
@RequestMapping("/api/v1/trips/{tripId}/budget")
@RequiredArgsConstructor
@Tag(name = "Trip Budget Sub-Module", description = "Endpoints for retrieving and updating financial budget details")
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    @Operation(summary = "Get budget by trip ID", description = "Retrieves target total budget, calculated estimated costs, actual expenditures, and over-budget status")
    public ApiResponse<BudgetResponse> getBudgetByTripId(@PathVariable Long tripId) {
        BudgetResponse response = budgetService.getBudgetByTripId(tripId);
        return ApiResponse.success(response, "Budget details retrieved successfully", "/api/v1/trips/" + tripId + "/budget");
    }

    @PutMapping
    @Operation(summary = "Update budget settings", description = "Updates target budget limit or currency for a trip")
    public ApiResponse<BudgetResponse> updateBudget(
            @PathVariable Long tripId,
            @RequestParam(required = false) BigDecimal totalBudget,
            @RequestParam(required = false) String currency
    ) {
        BudgetResponse response = budgetService.updateBudget(tripId, totalBudget, currency);
        return ApiResponse.success(response, "Budget updated successfully", "/api/v1/trips/" + tripId + "/budget");
    }
}

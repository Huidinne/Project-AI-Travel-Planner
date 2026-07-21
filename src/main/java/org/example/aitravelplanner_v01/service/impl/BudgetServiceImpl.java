package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.BudgetResponse;
import org.example.aitravelplanner_v01.entity.Budget;
import org.example.aitravelplanner_v01.entity.TripActivity;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.BudgetMapper;
import org.example.aitravelplanner_v01.repository.BudgetRepository;
import org.example.aitravelplanner_v01.repository.TripDayRepository;
import org.example.aitravelplanner_v01.service.BudgetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementation of {@link BudgetService} managing financial calculations.
 */
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final TripDayRepository tripDayRepository;
    private final BudgetMapper budgetMapper;

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetByTripId(Long tripId) {
        Budget budget = budgetRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found for trip ID: " + tripId));
        return budgetMapper.toBudgetResponse(budget);
    }

    @Override
    @Transactional
    public BudgetResponse updateBudget(Long tripId, BigDecimal totalBudget, String currency) {
        Budget budget = budgetRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found for trip ID: " + tripId));

        if (totalBudget != null) {
            budget.setTotalBudget(totalBudget);
        }
        if (currency != null && !currency.isBlank()) {
            budget.setCurrency(currency);
        }

        Budget savedBudget = budgetRepository.save(budget);
        return budgetMapper.toBudgetResponse(savedBudget);
    }

    @Override
    @Transactional
    public void recalculateTripBudget(Long tripId) {
        Budget budget = budgetRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found for trip ID: " + tripId));

        List<TripDay> tripDays = tripDayRepository.findByTripIdOrderByDayIndexAsc(tripId);
        BigDecimal totalEstimatedCost = BigDecimal.ZERO;

        for (TripDay day : tripDays) {
            if (day.getActivities() != null) {
                for (TripActivity activity : day.getActivities()) {
                    if (activity.getEstimatedCost() != null) {
                        totalEstimatedCost = totalEstimatedCost.add(activity.getEstimatedCost());
                    }
                }
            }
        }

        budget.setEstimatedCost(totalEstimatedCost);
        budgetRepository.save(budget);
    }
}

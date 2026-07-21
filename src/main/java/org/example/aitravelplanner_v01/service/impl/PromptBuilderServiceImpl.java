package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.dto.request.TravelerPreferencesRequest;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.entity.TripDay;
import org.example.aitravelplanner_v01.service.PromptBuilderService;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;

/**
 * Implementation of {@link PromptBuilderService} crafting structured, provider-independent LLM prompts.
 */
@Service
public class PromptBuilderServiceImpl implements PromptBuilderService {

    @Override
    public String buildItineraryGenerationPrompt(Trip trip, TravelerPreferencesRequest preferences) {
        long totalDays = ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1;
        String currency = (trip.getBudget() != null) ? trip.getBudget().getCurrency() : "USD";
        String totalBudget = (trip.getBudget() != null) ? trip.getBudget().getTotalBudget().toString() : "Unspecified";

        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert AI Travel Planner assistant.\n\n");
        sb.append("### TASK INSTRUCTION\n");
        sb.append("Generate a detailed, day-by-day travel itinerary for the following trip specifications.\n\n");

        sb.append("### TRIP SPECIFICATIONS\n");
        sb.append("- **Trip Title**: ").append(trip.getTitle()).append("\n");
        sb.append("- **Duration**: ").append(totalDays).append(" Days (from ").append(trip.getStartDate()).append(" to ").append(trip.getEndDate()).append(")\n");
        sb.append("- **Total Budget Limit**: ").append(totalBudget).append(" ").append(currency).append("\n");
        if (trip.getDescription() != null && !trip.getDescription().isBlank()) {
            sb.append("- **Trip Overview/Notes**: ").append(trip.getDescription()).append("\n");
        }
        sb.append("\n");

        if (preferences != null) {
            sb.append("### TRAVELER PREFERENCES\n");
            if (preferences.pace() != null) {
                sb.append("- **Travel Pace**: ").append(preferences.pace()).append("\n");
            }
            if (preferences.interests() != null && !preferences.interests().isEmpty()) {
                sb.append("- **Interests/Tags**: ").append(String.join(", ", preferences.interests())).append("\n");
            }
            if (preferences.accommodationType() != null) {
                sb.append("- **Accommodation Preference**: ").append(preferences.accommodationType()).append("\n");
            }
            if (preferences.dietaryRestrictions() != null) {
                sb.append("- **Dietary Restrictions**: ").append(preferences.dietaryRestrictions()).append("\n");
            }
            if (preferences.transportationMode() != null) {
                sb.append("- **Transportation Mode**: ").append(preferences.transportationMode()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("### REQUIRED JSON OUTPUT FORMAT\n");
        sb.append("Respond with a valid JSON object strictly matching this schema:\n");
        sb.append("{\n");
        sb.append("  \"days\": [\n");
        sb.append("    {\n");
        sb.append("      \"dayIndex\": 1,\n");
        sb.append("      \"date\": \"").append(trip.getStartDate()).append("\",\n");
        sb.append("      \"title\": \"Day 1 Title\",\n");
        sb.append("      \"activities\": [\n");
        sb.append("        {\n");
        sb.append("          \"title\": \"Attraction/Activity Name\",\n");
        sb.append("          \"startTime\": \"09:00\",\n");
        sb.append("          \"endTime\": \"11:00\",\n");
        sb.append("          \"estimatedCost\": 25.00,\n");
        sb.append("          \"notes\": \"Tips and recommendations\"\n");
        sb.append("        }\n");
        sb.append("      ]\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n");

        return sb.toString();
    }

    @Override
    public String buildBudgetOptimizationPrompt(Trip trip, TravelerPreferencesRequest preferences) {
        String totalBudget = (trip.getBudget() != null) ? trip.getBudget().getTotalBudget().toString() : "0.00";
        String estimatedCost = (trip.getBudget() != null) ? trip.getBudget().getEstimatedCost().toString() : "0.00";
        String currency = (trip.getBudget() != null) ? trip.getBudget().getCurrency() : "USD";

        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert AI Travel Budget Advisor.\n\n");
        sb.append("### TASK INSTRUCTION\n");
        sb.append("Analyze the current travel budget breakdown and recommend cost-saving strategies.\n\n");

        sb.append("### FINANCIAL SUMMARY\n");
        sb.append("- **Trip Title**: ").append(trip.getTitle()).append("\n");
        sb.append("- **Total Budget Limit**: ").append(totalBudget).append(" ").append(currency).append("\n");
        sb.append("- **Current Estimated Cost**: ").append(estimatedCost).append(" ").append(currency).append("\n");
        sb.append("\n");

        sb.append("### ITINERARY BREAKDOWN\n");
        if (trip.getTripDays() != null) {
            for (TripDay day : trip.getTripDays()) {
                sb.append("Day ").append(day.getDayIndex()).append(" (").append(day.getDate()).append("):\n");
                if (day.getActivities() != null && !day.getActivities().isEmpty()) {
                    day.getActivities().forEach(act -> {
                        String name = (act.getDestination() != null) ? act.getDestination().getTitle() : act.getCustomTitle();
                        sb.append("  - ").append(name).append(": ").append(act.getEstimatedCost()).append(" ").append(currency).append("\n");
                    });
                } else {
                    sb.append("  - No activities scheduled.\n");
                }
            }
        }

        sb.append("\n### OUTPUT INSTRUCTIONS\n");
        sb.append("Provide a concise analysis including:\n");
        sb.append("1. Over-budget risk evaluation.\n");
        sb.append("2. Top 3 actionable cost reduction recommendations.\n");
        sb.append("3. Budget reallocation suggestions.\n");

        return sb.toString();
    }

    @Override
    public String buildRouteOptimizationPrompt(Trip trip) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert AI Geographic Route Optimizer.\n\n");
        sb.append("### TASK INSTRUCTION\n");
        sb.append("Analyze the daily activities in the itinerary and optimize sequence order to minimize travel distance.\n\n");

        sb.append("### DAILY LOCATIONS\n");
        if (trip.getTripDays() != null) {
            for (TripDay day : trip.getTripDays()) {
                sb.append("--- Day ").append(day.getDayIndex()).append(" (").append(day.getDate()).append(") ---\n");
                if (day.getActivities() != null && !day.getActivities().isEmpty()) {
                    day.getActivities().forEach(act -> {
                        String title = (act.getDestination() != null) ? act.getDestination().getTitle() : act.getCustomTitle();
                        String coords = (act.getDestination() != null && act.getDestination().getLatitude() != null)
                                ? " (Lat: " + act.getDestination().getLatitude() + ", Lng: " + act.getDestination().getLongitude() + ")"
                                : "";
                        sb.append("  - Activity ID ").append(act.getId()).append(": ").append(title).append(coords).append("\n");
                    });
                } else {
                    sb.append("  - No activities scheduled.\n");
                }
            }
        }

        sb.append("\n### OUTPUT INSTRUCTIONS\n");
        sb.append("Return an optimized sequence order for each day to eliminate backtracking and minimize transit times.\n");

        return sb.toString();
    }
}

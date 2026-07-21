package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.CityResponse;
import org.example.aitravelplanner_v01.service.CityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing public API endpoints for City metadata.
 */
@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
@Tag(name = "City Catalog Module", description = "Endpoints for retrieving city information")
public class CityController {

    private final CityService cityService;

    @GetMapping
    @Operation(summary = "Get cities", description = "Retrieves all cities, optionally filtered by parent country ID")
    public ApiResponse<List<CityResponse>> getCities(
            @Parameter(description = "Optional parent country ID filter")
            @RequestParam(required = false) Long countryId
    ) {
        List<CityResponse> cities = (countryId != null)
                ? cityService.getCitiesByCountryId(countryId)
                : cityService.getAllCities();
        return ApiResponse.success(cities, "Cities retrieved successfully", "/api/v1/cities");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get city by ID", description = "Retrieves city details by primary key ID")
    public ApiResponse<CityResponse> getCityById(@PathVariable Long id) {
        CityResponse city = cityService.getCityById(id);
        return ApiResponse.success(city, "City retrieved successfully", "/api/v1/cities/" + id);
    }
}

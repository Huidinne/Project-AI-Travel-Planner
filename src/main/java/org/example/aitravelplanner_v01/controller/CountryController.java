package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.response.CountryResponse;
import org.example.aitravelplanner_v01.service.CountryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing public API endpoints for Country metadata.
 */
@RestController
@RequestMapping("/api/v1/countries")
@RequiredArgsConstructor
@Tag(name = "Country Catalog Module", description = "Endpoints for retrieving country information")
public class CountryController {

    private final CountryService countryService;

    @GetMapping
    @Operation(summary = "Get all supported countries", description = "Retrieves a list of all countries in the system catalog")
    public ApiResponse<List<CountryResponse>> getAllCountries() {
        List<CountryResponse> countries = countryService.getAllCountries();
        return ApiResponse.success(countries, "Countries retrieved successfully", "/api/v1/countries");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get country by ID", description = "Retrieves country details by primary key ID")
    public ApiResponse<CountryResponse> getCountryById(@PathVariable Long id) {
        CountryResponse country = countryService.getCountryById(id);
        return ApiResponse.success(country, "Country retrieved successfully", "/api/v1/countries/" + id);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get country by ISO code", description = "Retrieves country details by country code e.g. VN")
    public ApiResponse<CountryResponse> getCountryByCode(@PathVariable String code) {
        CountryResponse country = countryService.getCountryByCode(code);
        return ApiResponse.success(country, "Country retrieved successfully", "/api/v1/countries/code/" + code);
    }
}

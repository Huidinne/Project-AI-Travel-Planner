package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.AssignRoleRequest;
import org.example.aitravelplanner_v01.dto.response.AdminUserResponse;
import org.example.aitravelplanner_v01.dto.response.CategoryResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;
import org.example.aitravelplanner_v01.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing admin-only management endpoints for users, destinations,
 * categories, reviews, and dashboard statistics.
 * All endpoints require ROLE_ADMIN authorization via both URL-level SecurityConfig
 * and method-level {@link PreAuthorize} annotations.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Module", description = "Administrative management endpoints (ROLE_ADMIN only)")
public class AdminController {

    private final AdminService adminService;

    // ========================================
    // User Management
    // ========================================

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all users", description = "Retrieves paginated list of all users with optional keyword search")
    public ApiResponse<Page<AdminUserResponse>> getAllUsers(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AdminUserResponse> users = adminService.getAllUsers(keyword, pageable);
        return ApiResponse.success(users, "Users retrieved successfully", "/api/v1/admin/users");
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user details", description = "Retrieves full admin-facing details for a specific user")
    public ApiResponse<AdminUserResponse> getUserById(@PathVariable Long userId) {
        AdminUserResponse user = adminService.getUserById(userId);
        return ApiResponse.success(user, "User retrieved successfully", "/api/v1/admin/users/" + userId);
    }

    @PatchMapping("/users/{userId}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Suspend a user", description = "Suspends a user account preventing further login")
    public ApiResponse<AdminUserResponse> suspendUser(@PathVariable Long userId) {
        AdminUserResponse user = adminService.suspendUser(userId);
        return ApiResponse.success(user, "User suspended successfully", "/api/v1/admin/users/" + userId + "/suspend");
    }

    @PatchMapping("/users/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate a user", description = "Reactivates a previously suspended user account")
    public ApiResponse<AdminUserResponse> activateUser(@PathVariable Long userId) {
        AdminUserResponse user = adminService.activateUser(userId);
        return ApiResponse.success(user, "User activated successfully", "/api/v1/admin/users/" + userId + "/activate");
    }

    @PutMapping("/users/assign-roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign roles to a user", description = "Replaces a user's existing roles with the specified set")
    public ApiResponse<AdminUserResponse> assignRoles(@Valid @RequestBody AssignRoleRequest request) {
        AdminUserResponse user = adminService.assignRoles(request);
        return ApiResponse.success(user, "Roles assigned successfully", "/api/v1/admin/users/assign-roles");
    }

    // ========================================
    // Destination Management
    // ========================================

    @GetMapping("/destinations")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all destinations", description = "Retrieves paginated list of all destinations with optional keyword search")
    public ApiResponse<Page<DestinationSummaryResponse>> getAllDestinations(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<DestinationSummaryResponse> destinations = adminService.getAllDestinations(keyword, pageable);
        return ApiResponse.success(destinations, "Destinations retrieved successfully", "/api/v1/admin/destinations");
    }

    @DeleteMapping("/destinations/{destinationId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a destination", description = "Permanently deletes a destination and its associated data")
    public ApiResponse<Void> deleteDestination(@PathVariable Long destinationId) {
        adminService.deleteDestination(destinationId);
        return ApiResponse.success(null, "Destination deleted successfully", "/api/v1/admin/destinations/" + destinationId);
    }

    @PostMapping("/destinations")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a destination", description = "Creates a new tourist destination")
    public ApiResponse<DestinationSummaryResponse> createDestination(
            @RequestParam String title,
            @RequestParam String shortDescription,
            @RequestParam(required = false) String detailedDescription,
            @RequestParam java.math.BigDecimal averagePrice,
            @RequestParam Long cityId,
            @RequestParam Long categoryId,
            @RequestParam(required = false) String primaryImageUrl) {
        DestinationSummaryResponse dest = adminService.createDestination(title, shortDescription, detailedDescription, averagePrice, cityId, categoryId, primaryImageUrl);
        return ApiResponse.success(dest, "Destination created successfully", "/api/v1/admin/destinations");
    }

    @PutMapping("/destinations/{destinationId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a destination", description = "Updates an existing destination")
    public ApiResponse<DestinationSummaryResponse> updateDestination(
            @PathVariable Long destinationId,
            @RequestParam String title,
            @RequestParam String shortDescription,
            @RequestParam(required = false) String detailedDescription,
            @RequestParam java.math.BigDecimal averagePrice,
            @RequestParam Long cityId,
            @RequestParam Long categoryId,
            @RequestParam(required = false) String primaryImageUrl) {
        DestinationSummaryResponse dest = adminService.updateDestination(destinationId, title, shortDescription, detailedDescription, averagePrice, cityId, categoryId, primaryImageUrl);
        return ApiResponse.success(dest, "Destination updated successfully", "/api/v1/admin/destinations/" + destinationId);
    }

    // ========================================
    // Category Management
    // ========================================

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a category", description = "Creates a new taxonomy category")
    public ApiResponse<CategoryResponse> createCategory(
            @RequestParam String name,
            @RequestParam String slug,
            @RequestParam(required = false) String iconUrl) {
        CategoryResponse category = adminService.createCategory(name, slug, iconUrl);
        return ApiResponse.success(category, "Category created successfully", "/api/v1/admin/categories");
    }

    @PutMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a category", description = "Updates an existing category's name, slug, and icon URL")
    public ApiResponse<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String slug,
            @RequestParam(required = false) String iconUrl) {
        CategoryResponse category = adminService.updateCategory(categoryId, name, slug, iconUrl);
        return ApiResponse.success(category, "Category updated successfully", "/api/v1/admin/categories/" + categoryId);
    }

    @DeleteMapping("/categories/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a category", description = "Permanently deletes a taxonomy category")
    public ApiResponse<Void> deleteCategory(@PathVariable Long categoryId) {
        adminService.deleteCategory(categoryId);
        return ApiResponse.success(null, "Category deleted successfully", "/api/v1/admin/categories/" + categoryId);
    }

    // ========================================
    // Review Moderation
    // ========================================

    @GetMapping("/reviews")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all reviews", description = "Retrieves paginated list of all platform reviews for moderation")
    public ApiResponse<Page<ReviewResponse>> getAllReviews(@PageableDefault(size = 20) Pageable pageable) {
        Page<ReviewResponse> reviews = adminService.getAllReviews(pageable);
        return ApiResponse.success(reviews, "Reviews retrieved successfully", "/api/v1/admin/reviews");
    }

    @DeleteMapping("/reviews/{reviewId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a review", description = "Permanently deletes a review as an admin moderation action")
    public ApiResponse<Void> deleteReview(@PathVariable Long reviewId) {
        adminService.deleteReview(reviewId);
        return ApiResponse.success(null, "Review deleted successfully", "/api/v1/admin/reviews/" + reviewId);
    }

    // ========================================
    // Dashboard
    // ========================================

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get admin dashboard statistics", description = "Retrieves aggregated platform statistics for the admin dashboard")
    public ApiResponse<StatisticsResponse> getDashboardStatistics() {
        StatisticsResponse stats = adminService.getDashboardStatistics();
        return ApiResponse.success(stats, "Dashboard statistics retrieved successfully", "/api/v1/admin/dashboard");
    }
}

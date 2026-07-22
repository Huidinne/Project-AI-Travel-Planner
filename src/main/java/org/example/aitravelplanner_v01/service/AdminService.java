package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.AssignRoleRequest;
import org.example.aitravelplanner_v01.dto.response.AdminUserResponse;
import org.example.aitravelplanner_v01.dto.response.CategoryResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface specifying administrative operations restricted to users with ROLE_ADMIN.
 * Provides user management, destination curation, category management, review moderation,
 * role assignment, and dashboard analytics access.
 */
public interface AdminService {

    // ========================
    // User Management
    // ========================

    /**
     * Retrieves a paginated list of all registered users.
     *
     * @param keyword  optional search term for email/name filtering
     * @param pageable pagination parameters
     * @return paginated list of admin user detail responses
     */
    Page<AdminUserResponse> getAllUsers(String keyword, Pageable pageable);

    /**
     * Retrieves the full admin-facing details of a specific user.
     *
     * @param userId the user ID
     * @return admin user detail response
     */
    AdminUserResponse getUserById(Long userId);

    /**
     * Suspends a user by setting their active status to false. Prevents further authentication.
     *
     * @param userId the user ID to suspend
     * @return updated admin user detail response
     */
    AdminUserResponse suspendUser(Long userId);

    /**
     * Reactivates a previously suspended user.
     *
     * @param userId the user ID to reactivate
     * @return updated admin user detail response
     */
    AdminUserResponse activateUser(Long userId);

    /**
     * Assigns one or more roles to a user, replacing any existing role assignments.
     *
     * @param request the role assignment parameters containing userId and roleNames
     * @return updated admin user detail response
     */
    AdminUserResponse assignRoles(AssignRoleRequest request);

    // ========================
    // Destination Management
    // ========================

    /**
     * Retrieves a paginated list of all destinations for admin management.
     *
     * @param keyword  optional search term
     * @param pageable pagination parameters
     * @return paginated destination summaries
     */
    Page<DestinationSummaryResponse> getAllDestinations(String keyword, Pageable pageable);

    /**
     * Deletes a destination by its ID. Cascades to associated reviews.
     *
     * @param destinationId the destination ID
     */
    void deleteDestination(Long destinationId);

    /**
     * Creates a new destination.
     */
    DestinationSummaryResponse createDestination(String title, String shortDescription, String detailedDescription, java.math.BigDecimal averagePrice, Long cityId, Long categoryId, String primaryImageUrl);

    /**
     * Updates an existing destination.
     */
    DestinationSummaryResponse updateDestination(Long id, String title, String shortDescription, String detailedDescription, java.math.BigDecimal averagePrice, Long cityId, Long categoryId, String primaryImageUrl);

    // ========================
    // Category Management
    // ========================

    /**
     * Creates a new taxonomy category.
     *
     * @param name    the category display name
     * @param slug    the URL slug
     * @param iconUrl the optional icon URL
     * @return created category response
     */
    CategoryResponse createCategory(String name, String slug, String iconUrl);

    /**
     * Updates an existing category's display name, slug, and icon URL.
     *
     * @param categoryId the category ID
     * @param name       updated name
     * @param slug       updated slug
     * @param iconUrl    updated icon URL
     * @return updated category response
     */
    CategoryResponse updateCategory(Long categoryId, String name, String slug, String iconUrl);

    /**
     * Deletes a category by its ID.
     *
     * @param categoryId the category ID
     */
    void deleteCategory(Long categoryId);

    // ========================
    // Review Moderation
    // ========================

    /**
     * Retrieves a paginated list of all platform reviews for admin moderation.
     *
     * @param pageable pagination parameters
     * @return paginated review responses
     */
    Page<ReviewResponse> getAllReviews(Pageable pageable);

    /**
     * Deletes a review by its ID as an admin moderation action.
     * Automatically updates the destination's average rating.
     *
     * @param reviewId the review ID
     */
    void deleteReview(Long reviewId);

    // ========================
    // Dashboard
    // ========================

    /**
     * Retrieves aggregated platform statistics for the admin dashboard.
     *
     * @return dashboard statistics response
     */
    StatisticsResponse getDashboardStatistics();
}

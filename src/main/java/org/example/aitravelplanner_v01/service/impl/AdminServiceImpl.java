package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.request.AssignRoleRequest;
import org.example.aitravelplanner_v01.dto.response.AdminUserResponse;
import org.example.aitravelplanner_v01.dto.response.CategoryResponse;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.dto.response.ReviewResponse;
import org.example.aitravelplanner_v01.dto.response.stats.StatisticsResponse;
import org.example.aitravelplanner_v01.entity.*;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.CategoryMapper;
import org.example.aitravelplanner_v01.mapper.DestinationMapper;
import org.example.aitravelplanner_v01.mapper.ReviewMapper;
import org.example.aitravelplanner_v01.repository.*;
import org.example.aitravelplanner_v01.service.AdminService;
import org.example.aitravelplanner_v01.service.StatisticsService;
import org.example.aitravelplanner_v01.config.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of {@link AdminService} providing administrative operations
 * for user management, destination curation, category administration, review moderation,
 * role assignment, and dashboard analytics.
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DestinationRepository destinationRepository;
    private final DestinationMapper destinationMapper;
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final StatisticsService statisticsService;
    private final CityRepository cityRepository;

    // ========================
    // User Management
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<AdminUserResponse> getAllUsers(String keyword, Pageable pageable) {
        Page<User> usersPage;
        if (keyword != null && !keyword.isBlank()) {
            // Simple keyword filtering by email, first name, or last name
            List<User> allUsers = userRepository.findAll();
            List<User> filtered = allUsers.stream()
                    .filter(u -> {
                        String lowerKeyword = keyword.toLowerCase();
                        return (u.getEmail() != null && u.getEmail().toLowerCase().contains(lowerKeyword))
                                || (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(lowerKeyword))
                                || (u.getLastName() != null && u.getLastName().toLowerCase().contains(lowerKeyword));
                    })
                    .collect(Collectors.toList());

            int start = (int) Math.min(pageable.getOffset(), filtered.size());
            int end = Math.min(start + pageable.getPageSize(), filtered.size());
            usersPage = new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
        } else {
            usersPage = userRepository.findAll(pageable);
        }

        return usersPage.map(this::toAdminUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return toAdminUserResponse(user);
    }

    @Override
    @Transactional
    public AdminUserResponse suspendUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Prevent self-suspension
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        if (user.getEmail().equalsIgnoreCase(currentUsername)) {
            throw new IllegalArgumentException("Bạn không thể tự khóa tài khoản của chính mình.");
        }

        user.setIsActive(false);
        User savedUser = userRepository.save(user);
        return toAdminUserResponse(savedUser);
    }

    @Override
    @Transactional
    public AdminUserResponse activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        user.setIsActive(true);
        User savedUser = userRepository.save(user);
        return toAdminUserResponse(savedUser);
    }

    @Override
    @Transactional
    public AdminUserResponse assignRoles(AssignRoleRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));

        Set<Role> resolvedRoles = new HashSet<>();
        for (String roleName : request.roleNames()) {
            String normalizedName = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName.toUpperCase();
            Role role = roleRepository.findByName(normalizedName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + normalizedName));
            resolvedRoles.add(role);
        }

        user.setRoles(resolvedRoles);
        User savedUser = userRepository.save(user);
        return toAdminUserResponse(savedUser);
    }

    // ========================
    // Destination Management
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<DestinationSummaryResponse> getAllDestinations(String keyword, Pageable pageable) {
        Page<Destination> destinationsPage;
        if (keyword != null && !keyword.isBlank()) {
            List<Destination> allDestinations = destinationRepository.findAll();
            List<Destination> filtered = allDestinations.stream()
                    .filter(d -> {
                        String lowerKeyword = keyword.toLowerCase();
                        return (d.getTitle() != null && d.getTitle().toLowerCase().contains(lowerKeyword))
                                || (d.getShortDescription() != null && d.getShortDescription().toLowerCase().contains(lowerKeyword));
                    })
                    .collect(Collectors.toList());

            int start = (int) Math.min(pageable.getOffset(), filtered.size());
            int end = Math.min(start + pageable.getPageSize(), filtered.size());
            destinationsPage = new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
        } else {
            destinationsPage = destinationRepository.findAll(pageable);
        }

        return destinationsPage.map(destinationMapper::toDestinationSummaryResponse);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public void deleteDestination(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + destinationId));
        destinationRepository.delete(destination);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public DestinationSummaryResponse createDestination(String title, String shortDescription, String detailedDescription, java.math.BigDecimal averagePrice, Long cityId, Long categoryId, String primaryImageUrl) {
        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + cityId));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        String slug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-");
        if (destinationRepository.existsBySlug(slug)) {
            slug = slug + "-" + (System.currentTimeMillis() % 1000);
        }

        Destination destination = Destination.builder()
                .city(city)
                .title(title)
                .slug(slug)
                .shortDescription(shortDescription)
                .detailedDescription(detailedDescription)
                .averagePrice(averagePrice != null ? averagePrice : java.math.BigDecimal.ZERO)
                .rating(4.8)
                .reviewCount(1)
                .isPopular(false)
                .isFeatured(false)
                .categories(new HashSet<>(List.of(category)))
                .images(new java.util.ArrayList<>())
                .build();

        Destination saved = destinationRepository.save(destination);

        if (primaryImageUrl != null && !primaryImageUrl.isBlank()) {
            DestinationImage image = DestinationImage.builder()
                    .destination(saved)
                    .imageUrl(primaryImageUrl)
                    .isPrimary(true)
                    .displayOrder(0)
                    .caption(title)
                    .build();
            saved.getImages().add(image);
            saved = destinationRepository.save(saved);
        }

        return destinationMapper.toDestinationSummaryResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public DestinationSummaryResponse updateDestination(Long id, String title, String shortDescription, String detailedDescription, java.math.BigDecimal averagePrice, Long cityId, Long categoryId, String primaryImageUrl) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + id));

        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found with ID: " + cityId));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        destination.setCity(city);
        destination.setTitle(title);
        destination.setShortDescription(shortDescription);
        destination.setDetailedDescription(detailedDescription);
        destination.setAveragePrice(averagePrice != null ? averagePrice : java.math.BigDecimal.ZERO);
        destination.getCategories().clear();
        destination.getCategories().add(category);

        if (primaryImageUrl != null && !primaryImageUrl.isBlank()) {
            destination.getImages().clear();
            DestinationImage image = DestinationImage.builder()
                    .destination(destination)
                    .imageUrl(primaryImageUrl)
                    .isPrimary(true)
                    .displayOrder(0)
                    .caption(title)
                    .build();
            destination.getImages().add(image);
        }

        Destination saved = destinationRepository.save(destination);
        return destinationMapper.toDestinationSummaryResponse(saved);
    }

    // ========================
    // Category Management
    // ========================

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_CATEGORIES, allEntries = true)
    public CategoryResponse createCategory(String name, String slug, String iconUrl) {
        if (categoryRepository.existsByName(name)) {
            throw new IllegalArgumentException("Category already exists with name: " + name);
        }
        if (categoryRepository.existsBySlug(slug)) {
            throw new IllegalArgumentException("Category already exists with slug: " + slug);
        }

        Category category = Category.builder()
                .name(name)
                .slug(slug)
                .iconUrl(iconUrl)
                .build();

        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toCategoryResponse(savedCategory);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_CATEGORIES, allEntries = true)
    public CategoryResponse updateCategory(Long categoryId, String name, String slug, String iconUrl) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        if (name != null && !name.isBlank()) {
            category.setName(name);
        }
        if (slug != null && !slug.isBlank()) {
            category.setSlug(slug);
        }
        category.setIconUrl(iconUrl);

        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toCategoryResponse(savedCategory);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_CATEGORIES, allEntries = true)
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));
        categoryRepository.delete(category);
    }

    // ========================
    // Review Moderation
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getAllReviews(Pageable pageable) {
        Page<Review> reviewsPage = reviewRepository.findAll(pageable);
        return reviewsPage.map(reviewMapper::toReviewResponse);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.CACHE_POPULAR_DESTINATIONS, CacheConfig.CACHE_DESTINATION_DETAILS}, allEntries = true)
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));

        Long destinationId = review.getDestination().getId();
        reviewRepository.delete(review);

        // Recalculate destination rating stats after admin review deletion
        updateDestinationRatingStats(destinationId);
    }

    // ========================
    // Dashboard
    // ========================

    @Override
    @Transactional(readOnly = true)
    public StatisticsResponse getDashboardStatistics() {
        return statisticsService.getDashboardStatistics();
    }

    // ========================
    // Private Helpers
    // ========================

    private AdminUserResponse toAdminUserResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getAvatarUrl(),
                user.getDateOfBirth(),
                user.getIsActive(),
                user.getIsEmailVerified(),
                roleNames,
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private void updateDestinationRatingStats(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId).orElse(null);
        if (destination != null) {
            Double avgRating = reviewRepository.findAverageRatingByDestinationId(destinationId);
            long count = reviewRepository.countByDestinationId(destinationId);

            destination.setRating((avgRating != null) ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
            destination.setReviewCount((int) count);

            destinationRepository.save(destination);
        }
    }
}

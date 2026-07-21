package org.example.aitravelplanner_v01.service;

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
import org.example.aitravelplanner_v01.service.impl.AdminServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private DestinationMapper destinationMapper;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private StatisticsService statisticsService;

    @InjectMocks
    private AdminServiceImpl adminService;

    private User testUser;
    private Role roleUser;
    private Role roleAdmin;

    @BeforeEach
    void setUp() {
        roleUser = Role.builder().id(1L).name("ROLE_USER").build();
        roleAdmin = Role.builder().id(2L).name("ROLE_ADMIN").build();

        testUser = User.builder()
                .id(1L)
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .isActive(true)
                .isEmailVerified(true)
                .roles(new HashSet<>(Set.of(roleUser)))
                .build();
    }

    // ========================
    // User Management Tests
    // ========================

    @Test
    void getAllUsers_NullKeyword_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<User> usersPage = new PageImpl<>(List.of(testUser), pageable, 1);
        when(userRepository.findAll(pageable)).thenReturn(usersPage);

        Page<AdminUserResponse> result = adminService.getAllUsers(null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("user@test.com", result.getContent().get(0).email());
    }

    @Test
    void getAllUsers_WithKeyword_FiltersResults() {
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        Page<AdminUserResponse> result = adminService.getAllUsers("john", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getUserById_Exists_ReturnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        AdminUserResponse result = adminService.getUserById(1L);

        assertNotNull(result);
        assertEquals("user@test.com", result.email());
        assertEquals("John", result.firstName());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adminService.getUserById(999L));
    }

    @Test
    void suspendUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserResponse result = adminService.suspendUser(1L);

        assertNotNull(result);
        assertFalse(result.isActive());
    }

    @Test
    void activateUser_Success() {
        testUser.setIsActive(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserResponse result = adminService.activateUser(1L);

        assertNotNull(result);
        assertTrue(result.isActive());
    }

    @Test
    void assignRoles_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(roleAdmin));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AssignRoleRequest request = new AssignRoleRequest(1L, Set.of("ADMIN"));
        AdminUserResponse result = adminService.assignRoles(request);

        assertNotNull(result);
        assertTrue(result.roles().contains("ROLE_ADMIN"));
    }

    @Test
    void assignRoles_InvalidRole_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(roleRepository.findByName("ROLE_INVALID")).thenReturn(Optional.empty());

        AssignRoleRequest request = new AssignRoleRequest(1L, Set.of("INVALID"));
        assertThrows(ResourceNotFoundException.class, () -> adminService.assignRoles(request));
    }

    // ========================
    // Destination Management Tests
    // ========================

    @Test
    void getAllDestinations_NullKeyword_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Destination dest = Destination.builder().id(1L).title("Beach").build();
        Page<Destination> page = new PageImpl<>(List.of(dest), pageable, 1);
        when(destinationRepository.findAll(pageable)).thenReturn(page);

        DestinationSummaryResponse summaryResponse = new DestinationSummaryResponse(
                1L, "Beach", "beach", "Desc", BigDecimal.TEN, 4.5, 10, true, false, null, "Da Nang", "Vietnam");
        when(destinationMapper.toDestinationSummaryResponse(any(Destination.class))).thenReturn(summaryResponse);

        Page<DestinationSummaryResponse> result = adminService.getAllDestinations(null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deleteDestination_Success() {
        Destination dest = Destination.builder().id(1L).title("Beach").build();
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(dest));

        adminService.deleteDestination(1L);

        verify(destinationRepository).delete(dest);
    }

    @Test
    void deleteDestination_NotFound_ThrowsException() {
        when(destinationRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adminService.deleteDestination(999L));
    }

    // ========================
    // Category Management Tests
    // ========================

    @Test
    void createCategory_Success() {
        when(categoryRepository.existsByName("Adventure")).thenReturn(false);
        when(categoryRepository.existsBySlug("adventure")).thenReturn(false);

        Category savedCategory = Category.builder().id(1L).name("Adventure").slug("adventure").build();
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse categoryResponse = new CategoryResponse(1L, "Adventure", "adventure", null);
        when(categoryMapper.toCategoryResponse(savedCategory)).thenReturn(categoryResponse);

        CategoryResponse result = adminService.createCategory("Adventure", "adventure", null);

        assertNotNull(result);
        assertEquals("Adventure", result.name());
    }

    @Test
    void createCategory_DuplicateName_ThrowsException() {
        when(categoryRepository.existsByName("Adventure")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> adminService.createCategory("Adventure", "adventure", null));
    }

    @Test
    void updateCategory_Success() {
        Category category = Category.builder().id(1L).name("Old").slug("old").build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        CategoryResponse categoryResponse = new CategoryResponse(1L, "New", "new-slug", null);
        when(categoryMapper.toCategoryResponse(any(Category.class))).thenReturn(categoryResponse);

        CategoryResponse result = adminService.updateCategory(1L, "New", "new-slug", null);

        assertNotNull(result);
        assertEquals("New", result.name());
    }

    @Test
    void deleteCategory_Success() {
        Category category = Category.builder().id(1L).name("Adventure").slug("adventure").build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        adminService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }

    // ========================
    // Review Moderation Tests
    // ========================

    @Test
    void getAllReviews_ReturnsPage() {
        Pageable pageable = PageRequest.of(0, 20);
        Review review = Review.builder().id(1L).rating(4.5).comment("Great").build();
        Page<Review> page = new PageImpl<>(List.of(review), pageable, 1);
        when(reviewRepository.findAll(pageable)).thenReturn(page);

        ReviewResponse reviewResponse = new ReviewResponse(1L, 1L, 1L, "John", null, 4.5, "Great", null, null);
        when(reviewMapper.toReviewResponse(any(Review.class))).thenReturn(reviewResponse);

        Page<ReviewResponse> result = adminService.getAllReviews(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deleteReview_Success() {
        Destination dest = Destination.builder().id(1L).title("Beach").rating(4.0).reviewCount(5).build();
        Review review = Review.builder().id(1L).rating(4.5).destination(dest).build();

        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        when(destinationRepository.findById(1L)).thenReturn(Optional.of(dest));
        when(reviewRepository.findAverageRatingByDestinationId(1L)).thenReturn(3.8);
        when(reviewRepository.countByDestinationId(1L)).thenReturn(4L);
        when(destinationRepository.save(any(Destination.class))).thenReturn(dest);

        adminService.deleteReview(1L);

        verify(reviewRepository).delete(review);
        verify(destinationRepository).save(dest);
    }

    // ========================
    // Dashboard Tests
    // ========================

    @Test
    void getDashboardStatistics_DelegatesToStatisticsService() {
        StatisticsResponse mockResponse = new StatisticsResponse(
                100L, 50L, 30L, 200L, 4.5, null, List.of(), List.of());
        when(statisticsService.getDashboardStatistics()).thenReturn(mockResponse);

        StatisticsResponse result = adminService.getDashboardStatistics();

        assertNotNull(result);
        assertEquals(100L, result.totalUsers());
        verify(statisticsService).getDashboardStatistics();
    }
}

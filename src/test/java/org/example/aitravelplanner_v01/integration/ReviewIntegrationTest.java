package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.dto.request.CreateReviewRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateReviewRequest;
import org.example.aitravelplanner_v01.entity.*;
import org.example.aitravelplanner_v01.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReviewIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private TripDayRepository tripDayRepository;

    @Autowired
    private TripActivityRepository tripActivityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private Destination testDestination;

    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        tripActivityRepository.deleteAll();
        tripDayRepository.deleteAll();
        tripRepository.deleteAll();
        destinationRepository.deleteAll();
        cityRepository.deleteAll();
        countryRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name("ROLE_USER").description("User").build());

        testUser = userRepository.save(User.builder()
                .firstName("David")
                .lastName("Miller")
                .email("david@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(Set.of(role))
                .isActive(true)
                .build());

        Country country = countryRepository.save(Country.builder().name("France").countryCode("FR").build());
        City city = cityRepository.save(City.builder().name("Paris").country(country).build());

        testDestination = destinationRepository.save(Destination.builder()
                .title("Eiffel Tower")
                .slug("eiffel-tower")
                .shortDescription("Iconic landmark in Paris")
                .city(city)
                .averagePrice(new BigDecimal("50.00"))
                .rating(0.0)
                .reviewCount(0)
                .build());
    }

    private void seedVisitedTripActivity() {
        Trip trip = tripRepository.save(Trip.builder()
                .user(testUser)
                .title("Paris Getaway")
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().minusDays(5))
                .status(TripStatus.COMPLETED)
                .build());

        TripDay tripDay = tripDayRepository.save(TripDay.builder()
                .trip(trip)
                .dayIndex(1)
                .date(LocalDate.now().minusDays(10))
                .build());

        tripActivityRepository.save(TripActivity.builder()
                .tripDay(tripDay)
                .destination(testDestination)
                .customTitle("Visit Eiffel Tower")
                .sequenceOrder(1)
                .build());
    }

    @Test
    @DisplayName("POST /api/v1/reviews should persist review in DB and auto-update destination rating")
    @WithMockUser(username = "david@example.com")
    void createReview_Success_PersistsAndUpdatesRating() throws Exception {
        seedVisitedTripActivity();

        CreateReviewRequest request = new CreateReviewRequest(testDestination.getId(), 5.0, "Spectacular view!");

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.rating").value(5.0))
                .andExpect(jsonPath("$.data.comment").value("Spectacular view!"));

        // Check DB Persistence
        assertTrue(reviewRepository.existsByUserIdAndDestinationId(testUser.getId(), testDestination.getId()));
        Destination updatedDestination = destinationRepository.findById(testDestination.getId()).orElseThrow();
        assertEquals(5.0, updatedDestination.getRating());
        assertEquals(1, updatedDestination.getReviewCount());
    }

    @Test
    @DisplayName("POST /api/v1/reviews should fail when user has not visited destination")
    @WithMockUser(username = "david@example.com")
    void createReview_NotVisited_Returns400() throws Exception {
        CreateReviewRequest request = new CreateReviewRequest(testDestination.getId(), 4.0, "Great place");

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/reviews validation failure when rating exceeds 5.0")
    @WithMockUser(username = "david@example.com")
    void createReview_InvalidRating_Returns400() throws Exception {
        CreateReviewRequest request = new CreateReviewRequest(testDestination.getId(), 6.0, "Too high");

        mockMvc.perform(post("/api/v1/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("PUT /api/v1/reviews/{id} should update review comment and rating in DB")
    @WithMockUser(username = "david@example.com")
    void updateReview_Success() throws Exception {
        seedVisitedTripActivity();

        Review review = reviewRepository.save(Review.builder()
                .user(testUser)
                .destination(testDestination)
                .rating(4.0)
                .comment("Good")
                .build());

        UpdateReviewRequest updateRequest = new UpdateReviewRequest(5.0, "Updated to Amazing!");

        mockMvc.perform(put("/api/v1/reviews/" + review.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.rating").value(5.0))
                .andExpect(jsonPath("$.data.comment").value("Updated to Amazing!"));

        Review updatedReview = reviewRepository.findById(review.getId()).orElseThrow();
        assertEquals(5.0, updatedReview.getRating());
        assertEquals("Updated to Amazing!", updatedReview.getComment());
    }

    @Test
    @DisplayName("GET /api/v1/reviews/destination/{id} public endpoint returns paginated reviews")
    void getReviewsByDestinationId_Public_Success() throws Exception {
        reviewRepository.save(Review.builder()
                .user(testUser)
                .destination(testDestination)
                .rating(4.5)
                .comment("Nice")
                .build());

        mockMvc.perform(get("/api/v1/reviews/destination/" + testDestination.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].comment").value("Nice"));
    }
}

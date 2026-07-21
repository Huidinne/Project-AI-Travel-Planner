package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.common.enums.TripStatus;
import org.example.aitravelplanner_v01.dto.request.CreateTripRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateTripRequest;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.Trip;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.TripRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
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

class TripIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        tripRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name("ROLE_USER").description("User").build());

        testUser = userRepository.save(User.builder()
                .firstName("John")
                .lastName("Traveller")
                .email("john@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(Set.of(role))
                .isActive(true)
                .build());
    }

    @Test
    @DisplayName("POST /api/v1/trips should create trip and persist to DB when authenticated")
    @WithMockUser(username = "john@example.com")
    void createTrip_Success_PersistsTrip() throws Exception {
        CreateTripRequest request = new CreateTripRequest(
                "Summer Vacation in Da Nang",
                "Relaxing 5 day beach trip",
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(15),
                new BigDecimal("1000.00"),
                "USD",
                "https://example.com/cover.jpg"
        );

        mockMvc.perform(post("/api/v1/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Summer Vacation in Da Nang"))
                .andExpect(jsonPath("$.data.status").value("PLANNED"));

        // Database persistence check
        assertEquals(1, tripRepository.count());
        Trip trip = tripRepository.findAll().get(0);
        assertEquals("Summer Vacation in Da Nang", trip.getTitle());
        assertEquals(testUser.getId(), trip.getUser().getId());
    }

    @Test
    @DisplayName("POST /api/v1/trips should return 400 Bad Request when title is blank")
    @WithMockUser(username = "john@example.com")
    void createTrip_ValidationFailure_Returns400() throws Exception {
        CreateTripRequest request = new CreateTripRequest(
                "",
                "Description",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                new BigDecimal("500.00"),
                "USD",
                null
        );

        mockMvc.perform(post("/api/v1/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/trips should fail with 401/403 when unauthenticated")
    void createTrip_Unauthenticated_Returns401Or403() throws Exception {
        CreateTripRequest request = new CreateTripRequest(
                "Trip Title",
                "Description",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                new BigDecimal("500.00"),
                "USD",
                null
        );

        mockMvc.perform(post("/api/v1/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("GET /api/v1/trips should return paginated list of user trips")
    @WithMockUser(username = "john@example.com")
    void getUserTrips_Success() throws Exception {
        tripRepository.save(Trip.builder()
                .user(testUser)
                .title("Trip 1")
                .description("Desc 1")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .status(TripStatus.PLANNED)
                .build());

        mockMvc.perform(get("/api/v1/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Trip 1"));
    }

    @Test
    @DisplayName("PUT /api/v1/trips/{id} should update trip details in DB")
    @WithMockUser(username = "john@example.com")
    void updateTrip_Success_UpdatesInDB() throws Exception {
        Trip trip = tripRepository.save(Trip.builder()
                .user(testUser)
                .title("Initial Title")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .status(TripStatus.PLANNED)
                .build());

        UpdateTripRequest updateRequest = new UpdateTripRequest(
                "Updated Title",
                "Updated Description",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(6),
                TripStatus.COMPLETED,
                "https://example.com/newcover.jpg"
        );

        mockMvc.perform(put("/api/v1/trips/" + trip.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Updated Title"))
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        Trip updatedTrip = tripRepository.findById(trip.getId()).orElseThrow();
        assertEquals("Updated Title", updatedTrip.getTitle());
        assertEquals(TripStatus.COMPLETED, updatedTrip.getStatus());
    }

    @Test
    @DisplayName("DELETE /api/v1/trips/{id} should remove trip from DB")
    @WithMockUser(username = "john@example.com")
    void deleteTrip_Success_RemovesFromDB() throws Exception {
        Trip trip = tripRepository.save(Trip.builder()
                .user(testUser)
                .title("Trip to Delete")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .status(TripStatus.PLANNED)
                .build());

        mockMvc.perform(delete("/api/v1/trips/" + trip.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertFalse(tripRepository.existsById(trip.getId()));
    }
}

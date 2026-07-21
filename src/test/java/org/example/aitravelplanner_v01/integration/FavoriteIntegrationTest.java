package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.entity.*;
import org.example.aitravelplanner_v01.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FavoriteIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private CountryRepository countryRepository;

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
        favoriteRepository.deleteAll();
        destinationRepository.deleteAll();
        cityRepository.deleteAll();
        countryRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name("ROLE_USER").description("User").build());

        testUser = userRepository.save(User.builder()
                .firstName("Alice")
                .lastName("Walker")
                .email("alice.walker@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(Set.of(role))
                .isActive(true)
                .build());

        Country country = countryRepository.save(Country.builder().name("Vietnam").countryCode("VN").build());
        City city = cityRepository.save(City.builder().name("Hanoi").country(country).build());

        testDestination = destinationRepository.save(Destination.builder()
                .title("Ha Long Bay")
                .slug("ha-long-bay")
                .shortDescription("UNESCO World Heritage site")
                .city(city)
                .averagePrice(new BigDecimal("200.00"))
                .rating(4.9)
                .build());
    }

    @Test
    @DisplayName("POST /api/v1/favorites/{id} should bookmark destination to user favorites in DB")
    @WithMockUser(username = "alice.walker@example.com")
    void addFavorite_Success_PersistsInDB() throws Exception {
        mockMvc.perform(post("/api/v1/favorites/" + testDestination.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertTrue(favoriteRepository.existsByUserIdAndDestinationId(testUser.getId(), testDestination.getId()));
    }

    @Test
    @DisplayName("DELETE /api/v1/favorites/{id} should remove bookmarked destination from DB")
    @WithMockUser(username = "alice.walker@example.com")
    void removeFavorite_Success_RemovesFromDB() throws Exception {
        favoriteRepository.save(Favorite.builder()
                .user(testUser)
                .destination(testDestination)
                .build());

        mockMvc.perform(delete("/api/v1/favorites/" + testDestination.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertFalse(favoriteRepository.existsByUserIdAndDestinationId(testUser.getId(), testDestination.getId()));
    }

    @Test
    @DisplayName("GET /api/v1/favorites should return paginated list of favorited destinations")
    @WithMockUser(username = "alice.walker@example.com")
    void getUserFavorites_Success() throws Exception {
        favoriteRepository.save(Favorite.builder()
                .user(testUser)
                .destination(testDestination)
                .build());

        mockMvc.perform(get("/api/v1/favorites"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Ha Long Bay"));
    }

    @Test
    @DisplayName("GET /api/v1/favorites/check/{id} should return boolean status")
    @WithMockUser(username = "alice.walker@example.com")
    void isFavorite_ReturnsTrue_WhenFavorited() throws Exception {
        favoriteRepository.save(Favorite.builder()
                .user(testUser)
                .destination(testDestination)
                .build());

        mockMvc.perform(get("/api/v1/favorites/check/" + testDestination.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/favorites without authentication should fail with HTTP 401/403")
    void getFavorites_Unauthenticated_Returns401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/favorites"))
                .andExpect(status().is4xxClientError());
    }
}

package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.entity.City;
import org.example.aitravelplanner_v01.entity.Country;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.repository.CityRepository;
import org.example.aitravelplanner_v01.repository.CountryRepository;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DestinationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private CountryRepository countryRepository;

    private Destination testDestination;

    @BeforeEach
    void setUp() {
        destinationRepository.deleteAll();
        cityRepository.deleteAll();
        countryRepository.deleteAll();

        Country country = countryRepository.save(Country.builder()
                .name("Vietnam")
                .countryCode("VN")
                .build());

        City city = cityRepository.save(City.builder()
                .name("Da Nang")
                .country(country)
                .build());

        testDestination = destinationRepository.save(Destination.builder()
                .title("My Khe Beach")
                .slug("my-khe-beach")
                .shortDescription("Beautiful white sand beach in Da Nang")
                .detailedDescription("My Khe beach features clear waters and water sports")
                .city(city)
                .averagePrice(new BigDecimal("150.00"))
                .rating(4.8)
                .reviewCount(25)
                .isPopular(true)
                .isFeatured(true)
                .build());
    }

    @Test
    @DisplayName("GET /api/v1/destinations should return paginated destinations matching filter criteria")
    void searchDestinations_Success_ReturnsPaginatedDestinations() throws Exception {
        mockMvc.perform(get("/api/v1/destinations")
                        .param("keyword", "Beach")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("My Khe Beach"))
                .andExpect(jsonPath("$.data.content[0].cityName").value("Da Nang"))
                .andExpect(jsonPath("$.data.content[0].countryName").value("Vietnam"));
    }

    @Test
    @DisplayName("GET /api/v1/destinations/popular should return popular destinations")
    void getPopularDestinations_Success() throws Exception {
        mockMvc.perform(get("/api/v1/destinations/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].slug").value("my-khe-beach"))
                .andExpect(jsonPath("$.data.content[0].isPopular").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/destinations/recommended should return recommended destinations")
    void getRecommendedDestinations_Success() throws Exception {
        mockMvc.perform(get("/api/v1/destinations/recommended"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].slug").value("my-khe-beach"))
                .andExpect(jsonPath("$.data.content[0].isFeatured").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/destinations/{id} should return destination details")
    void getDestinationById_Success() throws Exception {
        mockMvc.perform(get("/api/v1/destinations/" + testDestination.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(testDestination.getId()))
                .andExpect(jsonPath("$.data.title").value("My Khe Beach"));
    }

    @Test
    @DisplayName("GET /api/v1/destinations/{id} should return 404 Not Found for invalid ID")
    void getDestinationById_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/v1/destinations/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("GET /api/v1/destinations/slug/{slug} should return destination details by slug")
    void getDestinationBySlug_Success() throws Exception {
        mockMvc.perform(get("/api/v1/destinations/slug/my-khe-beach"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("My Khe Beach"));
    }
}

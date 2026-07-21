package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.dto.request.CreateSearchHistoryRequest;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.SearchHistory;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.SearchHistoryRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchHistoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        searchHistoryRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name("ROLE_USER").description("User").build());

        testUser = userRepository.save(User.builder()
                .firstName("Frank")
                .lastName("Ocean")
                .email("frank@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(Set.of(role))
                .isActive(true)
                .build());
    }

    @Test
    @DisplayName("POST /api/v1/search-history should record search query and persist to DB")
    @WithMockUser(username = "frank@example.com")
    void recordSearch_Success_PersistsToDB() throws Exception {
        CreateSearchHistoryRequest request = new CreateSearchHistoryRequest("beach resort", "Da Nang", "{\"minRating\":4.0}");

        mockMvc.perform(post("/api/v1/search-history")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.keyword").value("beach resort"))
                .andExpect(jsonPath("$.data.destinationName").value("Da Nang"));

        assertEquals(1, searchHistoryRepository.count());
        SearchHistory history = searchHistoryRepository.findAll().get(0);
        assertEquals("beach resort", history.getKeyword());
        assertEquals(testUser.getId(), history.getUser().getId());
    }

    @Test
    @DisplayName("GET /api/v1/search-history/recent should return user recent searches")
    @WithMockUser(username = "frank@example.com")
    void getRecentSearches_Success() throws Exception {
        searchHistoryRepository.save(SearchHistory.builder()
                .user(testUser)
                .keyword("hanoi coffee")
                .destinationName("Hanoi")
                .build());

        mockMvc.perform(get("/api/v1/search-history/recent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].keyword").value("hanoi coffee"));
    }

    @Test
    @DisplayName("GET /api/v1/search-history/frequent should return aggregated search term counts")
    @WithMockUser(username = "frank@example.com")
    void getMostFrequentSearches_Success() throws Exception {
        searchHistoryRepository.save(SearchHistory.builder().user(testUser).keyword("beach").build());
        searchHistoryRepository.save(SearchHistory.builder().user(testUser).keyword("beach").build());
        searchHistoryRepository.save(SearchHistory.builder().user(testUser).keyword("mountain").build());

        mockMvc.perform(get("/api/v1/search-history/frequent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].searchTerm").value("beach"))
                .andExpect(jsonPath("$.data[0].searchCount").value(2));
    }

    @Test
    @DisplayName("DELETE /api/v1/search-history/{id} should remove single entry from DB")
    @WithMockUser(username = "frank@example.com")
    void deleteSearch_Success_RemovesSingleEntry() throws Exception {
        SearchHistory entry = searchHistoryRepository.save(SearchHistory.builder()
                .user(testUser)
                .keyword("tokyo sushi")
                .build());

        mockMvc.perform(delete("/api/v1/search-history/" + entry.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertFalse(searchHistoryRepository.existsById(entry.getId()));
    }

    @Test
    @DisplayName("DELETE /api/v1/search-history should clear all user search history in DB")
    @WithMockUser(username = "frank@example.com")
    void clearSearchHistory_Success_ClearsAllUserRecords() throws Exception {
        searchHistoryRepository.save(SearchHistory.builder().user(testUser).keyword("query 1").build());
        searchHistoryRepository.save(SearchHistory.builder().user(testUser).keyword("query 2").build());

        mockMvc.perform(delete("/api/v1/search-history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertEquals(0, searchHistoryRepository.count());
    }

    @Test
    @DisplayName("GET /api/v1/search-history/recent without authentication should fail")
    void getRecentSearches_Unauthenticated_Returns401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/search-history/recent"))
                .andExpect(status().is4xxClientError());
    }
}

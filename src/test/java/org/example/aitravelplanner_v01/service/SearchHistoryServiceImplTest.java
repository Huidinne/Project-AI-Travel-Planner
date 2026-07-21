package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateSearchHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.FrequentSearchResponse;
import org.example.aitravelplanner_v01.dto.response.SearchHistoryResponse;
import org.example.aitravelplanner_v01.entity.SearchHistory;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.mapper.SearchHistoryMapper;
import org.example.aitravelplanner_v01.repository.SearchHistoryRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.SearchHistoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchHistoryServiceImplTest {

    @Mock
    private SearchHistoryRepository searchHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SearchHistoryMapper searchHistoryMapper;

    @InjectMocks
    private SearchHistoryServiceImpl searchHistoryService;

    private User user;
    private SearchHistory searchHistory;
    private SearchHistoryResponse searchHistoryResponse;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", "password")
        );

        user = User.builder().id(1L).email("user@example.com").build();
        searchHistory = SearchHistory.builder()
                .id(100L)
                .user(user)
                .keyword("beach resort")
                .destinationName("Da Nang")
                .filtersJson("{\"category\":\"BEACH\"}")
                .build();

        searchHistoryResponse = new SearchHistoryResponse(100L, 1L, "beach resort", "Da Nang", "{\"category\":\"BEACH\"}", null);
    }

    @Test
    void recordSearch_Success() {
        CreateSearchHistoryRequest request = new CreateSearchHistoryRequest("beach resort", "Da Nang", "{\"category\":\"BEACH\"}");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(searchHistoryRepository.save(any(SearchHistory.class))).thenReturn(searchHistory);
        when(searchHistoryMapper.toResponse(searchHistory)).thenReturn(searchHistoryResponse);

        SearchHistoryResponse result = searchHistoryService.recordSearch(request);

        assertNotNull(result);
        assertEquals("beach resort", result.keyword());
        verify(searchHistoryRepository, times(1)).save(any(SearchHistory.class));
    }

    @Test
    void getRecentSearches_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<SearchHistory> page = new PageImpl<>(List.of(searchHistory), pageable, 1);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(searchHistoryRepository.findByUserIdOrderByCreatedAtDesc(1L, pageable)).thenReturn(page);
        when(searchHistoryMapper.toResponse(searchHistory)).thenReturn(searchHistoryResponse);

        Page<SearchHistoryResponse> result = searchHistoryService.getRecentSearches(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getMostFrequentSearches_Success() {
        Object[] row = new Object[]{"beach resort", 4L};
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(searchHistoryRepository.findMostFrequentKeywordsByUserId(1L, PageRequest.of(0, 5))).thenReturn(List.<Object[]>of(row));

        List<FrequentSearchResponse> result = searchHistoryService.getMostFrequentSearches(5);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("beach resort", result.get(0).searchTerm());
        assertEquals(4L, result.get(0).searchCount());
    }

    @Test
    void deleteSearch_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(searchHistoryRepository.findById(100L)).thenReturn(Optional.of(searchHistory));

        searchHistoryService.deleteSearch(100L);

        verify(searchHistoryRepository, times(1)).delete(searchHistory);
    }

    @Test
    void clearSearchHistory_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        searchHistoryService.clearSearchHistory();

        verify(searchHistoryRepository, times(1)).deleteByUserId(1L);
    }
}

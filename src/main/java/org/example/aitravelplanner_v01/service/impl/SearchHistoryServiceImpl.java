package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.request.CreateSearchHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.FrequentSearchResponse;
import org.example.aitravelplanner_v01.dto.response.SearchHistoryResponse;
import org.example.aitravelplanner_v01.entity.SearchHistory;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.exception.UnauthorizedException;
import org.example.aitravelplanner_v01.mapper.SearchHistoryMapper;
import org.example.aitravelplanner_v01.repository.SearchHistoryRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.SearchHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link SearchHistoryService} managing user search history logs and aggregation analytics.
 */
@Service
@RequiredArgsConstructor
public class SearchHistoryServiceImpl implements SearchHistoryService {

    private final SearchHistoryRepository searchHistoryRepository;
    private final UserRepository userRepository;
    private final SearchHistoryMapper searchHistoryMapper;

    @Override
    @Transactional
    public SearchHistoryResponse recordSearch(CreateSearchHistoryRequest request) {
        User currentUser = getCurrentAuthenticatedUser();

        SearchHistory history = SearchHistory.builder()
                .user(currentUser)
                .keyword(request.keyword())
                .destinationName(request.destinationName())
                .filtersJson(request.filtersJson())
                .build();

        SearchHistory saved = searchHistoryRepository.save(history);
        return searchHistoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SearchHistoryResponse> getRecentSearches(Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();
        Page<SearchHistory> page = searchHistoryRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId(), pageable);
        return page.map(searchHistoryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FrequentSearchResponse> getMostFrequentSearches(int limit) {
        User currentUser = getCurrentAuthenticatedUser();
        int safeLimit = limit > 0 ? limit : 5;
        List<Object[]> rawList = searchHistoryRepository.findMostFrequentKeywordsByUserId(currentUser.getId(), PageRequest.of(0, safeLimit));

        return rawList.stream()
                .map(row -> new FrequentSearchResponse((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteSearch(Long historyId) {
        SearchHistory history = getSearchHistoryAndVerifyOwner(historyId);
        searchHistoryRepository.delete(history);
    }

    @Override
    @Transactional
    public void clearSearchHistory() {
        User currentUser = getCurrentAuthenticatedUser();
        searchHistoryRepository.deleteByUserId(currentUser.getId());
    }

    private SearchHistory getSearchHistoryAndVerifyOwner(Long historyId) {
        User currentUser = getCurrentAuthenticatedUser();
        SearchHistory history = searchHistoryRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException("Search history entry not found with ID: " + historyId));

        if (!history.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to access or delete this search history entry");
        }
        return history;
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}

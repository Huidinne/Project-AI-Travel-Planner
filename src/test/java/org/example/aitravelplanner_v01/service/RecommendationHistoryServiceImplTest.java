package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.CreateRecommendationHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.RecommendationHistoryResponse;
import org.example.aitravelplanner_v01.entity.RecommendationHistory;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.mapper.RecommendationHistoryMapper;
import org.example.aitravelplanner_v01.repository.RecommendationHistoryRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.RecommendationHistoryServiceImpl;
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
class RecommendationHistoryServiceImplTest {

    @Mock
    private RecommendationHistoryRepository historyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RecommendationHistoryMapper historyMapper;

    @InjectMocks
    private RecommendationHistoryServiceImpl historyService;

    private User user;
    private RecommendationHistory history;
    private RecommendationHistoryResponse historyResponse;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", "password")
        );

        user = User.builder().id(1L).email("user@example.com").build();
        history = RecommendationHistory.builder()
                .id(100L)
                .user(user)
                .provider("GEMINI")
                .prompt("Plan 3 days in Da Nang")
                .aiResponse("{\"days\":[]}")
                .executionTimeMs(450L)
                .build();

        historyResponse = new RecommendationHistoryResponse(100L, 1L, "GEMINI", "Plan 3 days in Da Nang", "{\"days\":[]}", 450L, null);
    }

    @Test
    void recordHistory_Success() {
        CreateRecommendationHistoryRequest request = new CreateRecommendationHistoryRequest(1L, "GEMINI", "Plan 3 days in Da Nang", "{\"days\":[]}", 450L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(historyRepository.save(any(RecommendationHistory.class))).thenReturn(history);
        when(historyMapper.toResponse(history)).thenReturn(historyResponse);

        RecommendationHistoryResponse result = historyService.recordHistory(request);

        assertNotNull(result);
        assertEquals("GEMINI", result.provider());
        verify(historyRepository, times(1)).save(any(RecommendationHistory.class));
    }

    @Test
    void getUserHistory_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<RecommendationHistory> page = new PageImpl<>(List.of(history), pageable, 1);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(historyRepository.findByUserId(1L, pageable)).thenReturn(page);
        when(historyMapper.toResponse(history)).thenReturn(historyResponse);

        Page<RecommendationHistoryResponse> result = historyService.getUserHistory(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void getHistoryById_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(historyRepository.findById(100L)).thenReturn(Optional.of(history));
        when(historyMapper.toResponse(history)).thenReturn(historyResponse);

        RecommendationHistoryResponse result = historyService.getHistoryById(100L);

        assertNotNull(result);
        assertEquals(100L, result.id());
    }

    @Test
    void deleteHistory_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(historyRepository.findById(100L)).thenReturn(Optional.of(history));

        historyService.deleteHistory(100L);

        verify(historyRepository, times(1)).delete(history);
    }
}

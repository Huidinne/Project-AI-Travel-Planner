package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.request.CreateRecommendationHistoryRequest;
import org.example.aitravelplanner_v01.dto.response.RecommendationHistoryResponse;
import org.example.aitravelplanner_v01.entity.RecommendationHistory;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.exception.UnauthorizedException;
import org.example.aitravelplanner_v01.mapper.RecommendationHistoryMapper;
import org.example.aitravelplanner_v01.repository.RecommendationHistoryRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.RecommendationHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link RecommendationHistoryService} for logging and retrieving past AI generations.
 */
@Service
@RequiredArgsConstructor
public class RecommendationHistoryServiceImpl implements RecommendationHistoryService {

    private final RecommendationHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final RecommendationHistoryMapper historyMapper;

    @Override
    @Transactional
    public RecommendationHistoryResponse recordHistory(CreateRecommendationHistoryRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));

        RecommendationHistory history = RecommendationHistory.builder()
                .user(user)
                .provider(request.provider())
                .prompt(request.prompt())
                .aiResponse(request.aiResponse())
                .executionTimeMs(request.executionTimeMs())
                .build();

        RecommendationHistory saved = historyRepository.save(history);
        return historyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RecommendationHistoryResponse> getUserHistory(Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();
        Page<RecommendationHistory> page = historyRepository.findByUserId(currentUser.getId(), pageable);
        return page.map(historyMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RecommendationHistoryResponse getHistoryById(Long historyId) {
        RecommendationHistory history = getHistoryAndVerifyOwner(historyId);
        return historyMapper.toResponse(history);
    }

    @Override
    @Transactional
    public void deleteHistory(Long historyId) {
        RecommendationHistory history = getHistoryAndVerifyOwner(historyId);
        historyRepository.delete(history);
    }

    private RecommendationHistory getHistoryAndVerifyOwner(Long historyId) {
        User currentUser = getCurrentAuthenticatedUser();
        RecommendationHistory history = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException("Recommendation history entry not found with ID: " + historyId));

        if (!history.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to view or delete this history entry");
        }
        return history;
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}

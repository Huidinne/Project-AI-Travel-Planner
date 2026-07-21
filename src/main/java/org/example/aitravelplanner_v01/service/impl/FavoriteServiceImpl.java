package org.example.aitravelplanner_v01.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.entity.Favorite;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.DestinationMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.FavoriteRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.FavoriteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link FavoriteService} managing user favorite bookmarks and preventing duplicates.
 */
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final DestinationRepository destinationRepository;
    private final UserRepository userRepository;
    private final DestinationMapper destinationMapper;

    @Override
    @Transactional
    public void addFavorite(Long destinationId) {
        User currentUser = getCurrentAuthenticatedUser();

        if (favoriteRepository.existsByUserIdAndDestinationId(currentUser.getId(), destinationId)) {
            throw new IllegalArgumentException("Destination is already in your favorites list");
        }

        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + destinationId));

        Favorite favorite = Favorite.builder()
                .user(currentUser)
                .destination(destination)
                .build();

        favoriteRepository.save(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long destinationId) {
        User currentUser = getCurrentAuthenticatedUser();
        favoriteRepository.deleteByUserIdAndDestinationId(currentUser.getId(), destinationId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DestinationSummaryResponse> getUserFavorites(Pageable pageable) {
        User currentUser = getCurrentAuthenticatedUser();
        Page<Favorite> favorites = favoriteRepository.findByUserId(currentUser.getId(), pageable);
        return favorites.map(fav -> destinationMapper.toDestinationSummaryResponse(fav.getDestination()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long destinationId) {
        User currentUser = getCurrentAuthenticatedUser();
        return favoriteRepository.existsByUserIdAndDestinationId(currentUser.getId(), destinationId);
    }

    private User getCurrentAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user profile not found for email: " + email));
    }
}

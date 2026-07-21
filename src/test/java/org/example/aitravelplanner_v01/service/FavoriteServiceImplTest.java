package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.response.DestinationSummaryResponse;
import org.example.aitravelplanner_v01.entity.Destination;
import org.example.aitravelplanner_v01.entity.Favorite;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.mapper.DestinationMapper;
import org.example.aitravelplanner_v01.repository.DestinationRepository;
import org.example.aitravelplanner_v01.repository.FavoriteRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.service.impl.FavoriteServiceImpl;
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
class FavoriteServiceImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DestinationMapper destinationMapper;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private User user;
    private Destination destination;
    private Favorite favorite;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user@example.com", "password")
        );

        user = User.builder().id(1L).email("user@example.com").build();
        destination = Destination.builder().id(100L).title("Ba Na Hills").build();
        favorite = Favorite.builder().id(10L).user(user).destination(destination).build();
    }

    @Test
    void addFavorite_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(favoriteRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(false);
        when(destinationRepository.findById(100L)).thenReturn(Optional.of(destination));

        favoriteService.addFavorite(100L);

        verify(favoriteRepository, times(1)).save(any(Favorite.class));
    }

    @Test
    void addFavorite_Duplicate_ThrowsException() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(favoriteRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> favoriteService.addFavorite(100L));
    }

    @Test
    void removeFavorite_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        favoriteService.removeFavorite(100L);

        verify(favoriteRepository, times(1)).deleteByUserIdAndDestinationId(1L, 100L);
    }

    @Test
    void getUserFavorites_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Favorite> favoritePage = new PageImpl<>(List.of(favorite), pageable, 1);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(favoriteRepository.findByUserId(1L, pageable)).thenReturn(favoritePage);

        Page<DestinationSummaryResponse> result = favoriteService.getUserFavorites(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void isFavorite_Success() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(favoriteRepository.existsByUserIdAndDestinationId(1L, 100L)).thenReturn(true);

        assertTrue(favoriteService.isFavorite(100L));
    }
}

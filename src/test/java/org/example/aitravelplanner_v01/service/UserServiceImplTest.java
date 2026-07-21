package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.ChangePasswordRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateProfileRequest;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.InvalidCredentialsException;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.UserMapper;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.example.aitravelplanner_v01.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserProfileResponse profileResponse;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@email.com")
                .passwordHash("hashed_password")
                .firstName("John")
                .lastName("Doe")
                .phoneNumber("123456789")
                .profilePictureUrl("/uploads/avatar/old.png")
                .avatarUrl("/uploads/avatar/old.png")
                .build();

        profileResponse = new UserProfileResponse(
                1L,
                "test@email.com",
                "John",
                "Doe",
                "123456789",
                "/uploads/avatar/old.png",
                null,
                "ROLE_USER"
        );

        // Mock Security Context
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(authentication.getName()).thenReturn("test@email.com");
    }

    @Test
    void getCurrentUser_Success() {
        // Arrange
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(userMapper.toUserProfileResponse(user)).thenReturn(profileResponse);

        // Act
        UserProfileResponse response = userService.getCurrentUser();

        // Assert
        assertNotNull(response);
        assertEquals("test@email.com", response.email());
        verify(userRepository, times(1)).findByEmail("test@email.com");
    }

    @Test
    void getCurrentUser_NotFound() {
        // Arrange
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> userService.getCurrentUser());
    }

    @Test
    void updateProfile_Success() {
        // Arrange
        UpdateProfileRequest request = new UpdateProfileRequest(
                "Jane", "Smith", "987654321", "My bio",
                LocalDate.of(1990, 1, 1), "Female", "Hanoi", "vi", "VND", "Asia/Ho_Chi_Minh"
        );
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        doAnswer(invocation -> {
            User target = invocation.getArgument(1);
            target.setFirstName("Jane");
            target.setLastName("Smith");
            target.setPhoneNumber("987654321");
            return null;
        }).when(userMapper).updateUserFromRequest(request, user);

        when(userRepository.save(user)).thenReturn(user);
        UserProfileResponse updatedProfile = new UserProfileResponse(
                1L, "test@email.com", "Jane", "Smith", "987654321",
                "/uploads/avatar/old.png", null, "ROLE_USER"
        );
        when(userMapper.toUserProfileResponse(user)).thenReturn(updatedProfile);

        // Act
        UserProfileResponse response = userService.updateProfile(request);

        // Assert
        assertNotNull(response);
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());
        assertEquals("987654321", response.phoneNumber());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateAvatar_Success() {
        // Arrange
        String newAvatarUrl = "/uploads/avatar/new.png";
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserProfileResponse updatedProfile = new UserProfileResponse(
                1L, "test@email.com", "John", "Doe", "123456789",
                newAvatarUrl, null, "ROLE_USER"
        );
        when(userMapper.toUserProfileResponse(user)).thenReturn(updatedProfile);

        // Act
        UserProfileResponse response = userService.updateAvatar(newAvatarUrl);

        // Assert
        assertNotNull(response);
        assertEquals(newAvatarUrl, response.profilePictureUrl());
        assertEquals(newAvatarUrl, user.getAvatarUrl());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void deleteAvatar_Success() {
        // Arrange
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserProfileResponse updatedProfile = new UserProfileResponse(
                1L, "test@email.com", "John", "Doe", "123456789",
                null, null, "ROLE_USER"
        );
        when(userMapper.toUserProfileResponse(user)).thenReturn(updatedProfile);

        // Act
        UserProfileResponse response = userService.deleteAvatar();

        // Assert
        assertNotNull(response);
        assertNull(response.profilePictureUrl());
        assertNull(user.getAvatarUrl());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void changePassword_Success() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest("hashed_password", "new_secure_password");
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("hashed_password", "hashed_password")).thenReturn(true);
        when(passwordEncoder.encode("new_secure_password")).thenReturn("new_hashed_password");
        when(userRepository.save(user)).thenReturn(user);

        // Act
        assertDoesNotThrow(() -> userService.changePassword(request));

        // Assert
        assertEquals("new_hashed_password", user.getPasswordHash());
        verify(refreshTokenRepository, times(1)).deleteByUser(user);
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void changePassword_InvalidCredentials() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest("wrong_password", "new_secure_password");
        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong_password", "hashed_password")).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> userService.changePassword(request));
        verify(userRepository, never()).save(any(User.class));
        verify(refreshTokenRepository, never()).deleteByUser(any(User.class));
    }
}

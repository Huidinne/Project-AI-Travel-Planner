package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.dto.request.*;
import org.example.aitravelplanner_v01.dto.response.AuthResponse;
import org.example.aitravelplanner_v01.entity.PasswordResetToken;
import org.example.aitravelplanner_v01.entity.RefreshToken;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.*;
import org.example.aitravelplanner_v01.mapper.UserMapper;
import org.example.aitravelplanner_v01.repository.PasswordResetTokenRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.security.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying security authentication service flows and error handlings.
 * Employs Mockito and follows standard AAA patterns.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("register() should succeed when email is unique")
    void register_ShouldRegisterSuccessfully_WhenEmailIsUnique() {
        // Arrange
        RegisterRequest request = new RegisterRequest("John", "Doe", "john@example.com", "password123");
        User user = User.builder().firstName("John").lastName("Doe").email("john@example.com").build();
        Role role = Role.builder().name("ROLE_USER").build();

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userMapper.toUser(request)).thenReturn(user);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateToken(anyString(), any(), anyString())).thenReturn("mockAccessToken");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("mockAccessToken", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        verify(userRepository).save(user);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("register() should throw EmailAlreadyExistsException when email already registered")
    void register_ShouldThrowEmailAlreadyExistsException_WhenEmailAlreadyExists() {
        // Arrange
        RegisterRequest request = new RegisterRequest("John", "Doe", "john@example.com", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("login() should succeed when credentials are correct and account is active")
    void login_ShouldLoginSuccessfully_WhenCredentialsAreValid() {
        // Arrange
        LoginRequest request = new LoginRequest("john@example.com", "password123");
        Role role = Role.builder().name("ROLE_USER").build();
        User user = User.builder()
                .id(1L)
                .email("john@example.com")
                .passwordHash("encodedPassword")
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(role)))
                .build();

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateToken(anyString(), any(), anyString())).thenReturn("mockAccessToken");

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("mockAccessToken", response.accessToken());
        verify(userRepository).save(user);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("login() should throw InvalidCredentialsException when password does not match")
    void login_ShouldThrowInvalidCredentialsException_WhenPasswordIsIncorrect() {
        // Arrange
        LoginRequest request = new LoginRequest("john@example.com", "wrongPassword");
        User user = User.builder().email("john@example.com").passwordHash("encodedPassword").build();

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("refreshToken() should generate a new access token when refresh token is valid")
    void refreshToken_ShouldReturnNewAccessToken_WhenRefreshTokenIsValid() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest("validRefreshToken");
        Role role = Role.builder().name("ROLE_USER").build();
        User user = User.builder()
                .id(1L)
                .email("john@example.com")
                .roles(new HashSet<>(Collections.singletonList(role)))
                .build();
        RefreshToken refreshToken = RefreshToken.builder()
                .token("validRefreshToken")
                .expiryDate(Instant.now().plus(1, ChronoUnit.HOURS))
                .isRevoked(false)
                .user(user)
                .build();

        when(refreshTokenRepository.findByToken(request.refreshToken())).thenReturn(Optional.of(refreshToken));
        when(jwtTokenProvider.generateToken("john@example.com", 1L, "ROLE_USER")).thenReturn("newAccessToken");

        // Act
        AuthResponse response = authService.refreshToken(request);

        // Assert
        assertNotNull(response);
        assertEquals("newAccessToken", response.accessToken());
    }

    @Test
    @DisplayName("refreshToken() should throw TokenExpiredException when refresh token has expired")
    void refreshToken_ShouldThrowTokenExpiredException_WhenTokenHasExpired() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest("expiredRefreshToken");
        RefreshToken refreshToken = RefreshToken.builder()
                .token("expiredRefreshToken")
                .expiryDate(Instant.now().minus(1, ChronoUnit.HOURS))
                .isRevoked(false)
                .build();

        when(refreshTokenRepository.findByToken(request.refreshToken())).thenReturn(Optional.of(refreshToken));

        // Act & Assert
        assertThrows(TokenExpiredException.class, () -> authService.refreshToken(request));
    }

    @Test
    @DisplayName("logout() should mark active refresh token as revoked")
    void logout_ShouldMarkRefreshTokenAsRevoked_WhenTokenIsFound() {
        // Arrange
        LogoutRequest request = new LogoutRequest("activeRefreshToken");
        RefreshToken refreshToken = RefreshToken.builder()
                .token("activeRefreshToken")
                .isRevoked(false)
                .build();

        when(refreshTokenRepository.findByToken(request.refreshToken())).thenReturn(Optional.of(refreshToken));

        // Act
        authService.logout(request);

        // Assert
        assertTrue(refreshToken.getIsRevoked());
        verify(refreshTokenRepository).save(refreshToken);
    }

    @Test
    @DisplayName("forgotPassword() should save reset token when user email matches")
    void forgotPassword_ShouldSavePasswordResetToken_WhenEmailIsValid() {
        // Arrange
        ForgotPasswordRequest request = new ForgotPasswordRequest("john@example.com");
        User user = User.builder().email("john@example.com").build();

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));

        // Act
        authService.forgotPassword(request);

        // Assert
        verify(passwordResetTokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("resetPassword() should update password hash and disable reset token when valid")
    void resetPassword_ShouldUpdateUserPasswordAndMarkTokenAsUsed_WhenTokenIsValid() {
        // Arrange
        ResetPasswordRequest request = new ResetPasswordRequest("validResetToken", "newPassword123");
        User user = User.builder().email("john@example.com").build();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token("validResetToken")
                .expiryDate(Instant.now().plus(10, ChronoUnit.MINUTES))
                .isUsed(false)
                .user(user)
                .build();

        when(passwordResetTokenRepository.findByToken(request.token())).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode(request.newPassword())).thenReturn("newEncodedPassword");

        // Act
        authService.resetPassword(request);

        // Assert
        assertEquals("newEncodedPassword", user.getPasswordHash());
        assertTrue(resetToken.getIsUsed());
        verify(userRepository).save(user);
        verify(passwordResetTokenRepository).save(resetToken);
    }
}

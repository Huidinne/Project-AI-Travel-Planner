package org.example.aitravelplanner_v01.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.aitravelplanner_v01.dto.request.*;
import org.example.aitravelplanner_v01.entity.PasswordResetToken;
import org.example.aitravelplanner_v01.entity.RefreshToken;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.PasswordResetTokenRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end integration tests verifying AuthController endpoints mappings,
 * validator outputs, JSON payloads serialization, and HTTP security policies.
 * Utilizes in-memory H2 database under active profile test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private Role userRole;

    @BeforeEach
    void setUp() {
        passwordResetTokenRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Seed standard user role
        userRole = roleRepository.save(Role.builder().name("ROLE_USER").description("Regular User").build());
    }

    @Test
    @DisplayName("POST /register should return success envelope and tokens when inputs are valid")
    void register_ShouldReturnSuccessAndTokens_WhenInputParametersAreValid() throws Exception {
        RegisterRequest request = new RegisterRequest("Jane", "Doe", "jane@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());
    }

    @Test
    @DisplayName("POST /register should return HTTP 400 Bad Request when email format is invalid")
    void register_ShouldReturnHttp400_WhenEmailFormatIsInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest("Jane", "Doe", "invalid-email-format", "password123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Input validation constraints failed"));
    }

    @Test
    @DisplayName("POST /login should return tokens when credentials are valid")
    void login_ShouldReturnAccessTokens_WhenCredentialsAreValid() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();
        userRepository.save(user);

        LoginRequest request = new LoginRequest("jane@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("POST /login should return HTTP 401 Unauthorized when password does not match")
    void login_ShouldReturnHttp401_WhenPasswordIsIncorrect() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();
        userRepository.save(user);

        LoginRequest request = new LoginRequest("jane@example.com", "wrong-password");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /refresh should rotate access token when refresh token is valid")
    void refresh_ShouldRotateAccessToken_WhenRefreshTokenIsValid() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .passwordHash("encodedPassword")
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();
        userRepository.save(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token("valid-uuid-refresh-token")
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .isRevoked(false)
                .user(user)
                .build();
        refreshTokenRepository.save(refreshToken);

        RefreshTokenRequest request = new RefreshTokenRequest("valid-uuid-refresh-token");

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("POST /forgot-password should return success when email is found")
    void forgotPassword_ShouldReturnSuccess_WhenEmailExists() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .isActive(true)
                .build();
        userRepository.save(user);

        ForgotPasswordRequest request = new ForgotPasswordRequest("jane@example.com");

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /reset-password should modify credentials when recovery token is valid")
    void resetPassword_ShouldUpdateUserPassword_WhenResetTokenIsValid() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .isActive(true)
                .build();
        userRepository.save(user);

        String resetTokenUuid = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(resetTokenUuid)
                .expiryDate(Instant.now().plus(15, ChronoUnit.MINUTES))
                .isUsed(false)
                .user(user)
                .build();
        passwordResetTokenRepository.save(resetToken);

        ResetPasswordRequest request = new ResetPasswordRequest(resetTokenUuid, "newSecurePassword123");

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /logout should revoke refresh token successfully")
    void logout_ShouldRevokeToken_WhenRequestIsValid() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .isActive(true)
                .build();
        userRepository.save(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token("active-refresh-token")
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .isRevoked(false)
                .user(user)
                .build();
        refreshTokenRepository.save(refreshToken);

        LogoutRequest request = new LogoutRequest("active-refresh-token");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /me should return HTTP 403 Forbidden when request is unauthenticated")
    void getMe_ShouldReturnHttp403_WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /me should return user profiles info when request is authenticated")
    @WithMockUser(username = "jane@example.com", roles = "USER")
    void getMe_ShouldReturnUserProfile_WhenAuthenticated() throws Exception {
        User user = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .passwordHash("encodedPassword")
                .isActive(true)
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .build();
        userRepository.save(user);

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("jane@example.com"));
    }
}

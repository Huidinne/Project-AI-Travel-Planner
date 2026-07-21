package org.example.aitravelplanner_v01.integration;

import org.example.aitravelplanner_v01.dto.request.LoginRequest;
import org.example.aitravelplanner_v01.dto.request.RefreshTokenRequest;
import org.example.aitravelplanner_v01.dto.request.RegisterRequest;
import org.example.aitravelplanner_v01.entity.RefreshToken;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.example.aitravelplanner_v01.repository.RoleRepository;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Role userRole;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        userRole = roleRepository.save(Role.builder().name("ROLE_USER").description("Regular User").build());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should persist user in DB and return JWT tokens")
    void register_Success_PersistsUserAndReturnsTokens() throws Exception {
        RegisterRequest request = new RegisterRequest("Alice", "Smith", "alice@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());

        // Verify Database Persistence
        assertTrue(userRepository.existsByEmail("alice@example.com"));
        User persistedUser = userRepository.findByEmail("alice@example.com").orElseThrow();
        assertEquals("Alice", persistedUser.getFirstName());
        assertEquals("Smith", persistedUser.getLastName());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register should fail validation when email format is invalid")
    void register_ValidationFailure_Returns400() throws Exception {
        RegisterRequest request = new RegisterRequest("Alice", "Smith", "invalid-email", "password123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should return JWT access token for valid credentials")
    void login_Success_ReturnsAccessToken() throws Exception {
        User user = userRepository.save(User.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .isActive(true)
                .isEmailVerified(true)
                .build());

        LoginRequest request = new LoginRequest("bob@example.com", "password123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login should fail when password is incorrect")
    void login_InvalidCredentials_Returns400Or401() throws Exception {
        userRepository.save(User.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .isActive(true)
                .isEmailVerified(true)
                .build());

        LoginRequest request = new LoginRequest("bob@example.com", "wrongpassword");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/auth/refresh should generate new tokens when refresh token is valid")
    void refreshToken_Success() throws Exception {
        User user = userRepository.save(User.builder()
                .firstName("Charlie")
                .lastName("Brown")
                .email("charlie@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .isActive(true)
                .isEmailVerified(true)
                .build());

        String tokenString = UUID.randomUUID().toString();
        RefreshToken refreshToken = refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .token(tokenString)
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .isRevoked(false)
                .build());

        RefreshTokenRequest request = new RefreshTokenRequest(refreshToken.getToken());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("GET /api/v1/auth/me should return authenticated user profile")
    @WithMockUser(username = "bob@example.com")
    void getMe_Authenticated_ReturnsUserProfile() throws Exception {
        userRepository.save(User.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .roles(new HashSet<>(Set.of(userRole)))
                .isActive(true)
                .isEmailVerified(true)
                .build());

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("bob@example.com"))
                .andExpect(jsonPath("$.data.firstName").value("Bob"));
    }

    @Test
    @DisplayName("GET /api/v1/auth/me without authentication should fail")
    void getMe_Unauthenticated_Returns401Or403() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().is4xxClientError());
    }
}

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
import org.example.aitravelplanner_v01.service.EmailService;
import org.example.aitravelplanner_v01.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

/**
 * Service implementation managing user registration, authentication, session tokens rotation, and password recoveries.
 */
@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final EmailService emailService;

    @Value("${app.jwt.expiration-ms:900000}")
    private long jwtExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long jwtRefreshExpirationMs;

    /**
     * Constructs the authentication service implementation using constructor injection.
     */
    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            UserMapper userMapper,
            EmailService emailService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userMapper = userMapper;
        this.emailService = emailService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already registered: " + request.email());
        }

        User user = userMapper.toUser(request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("ROLE_USER").description("Default regular user role").build()
                ));

        user.setRoles(new HashSet<>(Collections.singletonList(userRole)));
        User savedUser = userRepository.save(user);

        return generateAuthResponse(savedUser);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password credentials");
        }

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new UserSuspendedException("This user account is suspended");
        }

        user.setLastLoginAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);

        return generateAuthResponse(savedUser);
    }

    @Override
    public void logout(LogoutRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(token -> {
                    token.setIsRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new TokenInvalidException("Invalid refresh token"));

        if (Boolean.TRUE.equals(refreshToken.getIsRevoked())) {
            throw new TokenInvalidException("Refresh token has been revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Refresh token has expired");
        }

        User user = refreshToken.getUser();
        String primaryRole = user.getRoles().isEmpty() ? "ROLE_USER" : user.getRoles().iterator().next().getName();
        String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getId(), primaryRole);

        return new AuthResponse(accessToken, refreshToken.getToken(), "Bearer", jwtExpirationMs);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("No account registered with email: " + request.email()));

        // Generate a 6-digit numeric OTP code
        String token = String.format("%06d", new java.util.Random().nextInt(1000000));
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(token)
                .expiryDate(Instant.now().plus(15, ChronoUnit.MINUTES))
                .isUsed(false)
                .user(user)
                .build();

        passwordResetTokenRepository.save(passwordResetToken);

        // Send OTP email asynchronously
        String fullName = (user.getFirstName() != null ? user.getFirstName() + " " + user.getLastName() : "User").trim();
        emailService.sendForgotPasswordEmail(user.getEmail(), fullName, token);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new TokenInvalidException("Invalid reset token"));

        if (Boolean.TRUE.equals(resetToken.getIsUsed())) {
            throw new TokenInvalidException("Reset token has already been used");
        }

        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            throw new TokenExpiredException("Reset token has expired");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setIsUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }

    /**
     * Helper to generate combined access token and persisted refresh token records.
     *
     * @param user the authenticated target user
     * @return the successful token credentials response
     */
    private AuthResponse generateAuthResponse(User user) {
        String primaryRole = user.getRoles().isEmpty() ? "ROLE_USER" : user.getRoles().iterator().next().getName();
        String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getId(), primaryRole);

        String refreshTokenString = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .expiryDate(Instant.now().plusMillis(jwtRefreshExpirationMs))
                .isRevoked(false)
                .user(user)
                .build();

        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshTokenString, "Bearer", jwtExpirationMs);
    }
}

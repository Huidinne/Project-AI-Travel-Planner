package org.example.aitravelplanner_v01.service.impl;

import org.example.aitravelplanner_v01.dto.request.ChangePasswordRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateProfileRequest;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;
import org.example.aitravelplanner_v01.entity.User;
import org.example.aitravelplanner_v01.exception.InvalidCredentialsException;
import org.example.aitravelplanner_v01.exception.ResourceNotFoundException;
import org.example.aitravelplanner_v01.mapper.UserMapper;
import org.example.aitravelplanner_v01.repository.UserRepository;
import org.example.aitravelplanner_v01.repository.RefreshTokenRepository;
import org.example.aitravelplanner_v01.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for retrieving and updating user profile details.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Constructs the user service implementation using constructor injection.
     *
     * @param userRepository         the user repository
     * @param userMapper             the MapStruct user mapper
     * @param passwordEncoder        the password encoder helper bean
     * @param refreshTokenRepository the refresh tokens repository
     */
    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper,
                           PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return userMapper.toUserProfileResponse(user);
    }

    @Override
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        // Use MapStruct update targeting target instance
        userMapper.updateUserFromRequest(request, user);

        User updatedUser = userRepository.save(user);
        return userMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    public UserProfileResponse updateAvatar(String avatarUrl) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        user.setAvatarUrl(avatarUrl);
        user.setProfilePictureUrl(avatarUrl); // keep backward compatibility

        User updatedUser = userRepository.save(user);
        return userMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    public UserProfileResponse deleteAvatar() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        user.setAvatarUrl(null);
        user.setProfilePictureUrl(null); // keep backward compatibility

        User updatedUser = userRepository.save(user);
        return userMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        // Validate current password match
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password does not match");
        }

        // Update password hash
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        // Delete all previous active refresh token sessions for safety
        refreshTokenRepository.deleteByUser(user);
    }
}

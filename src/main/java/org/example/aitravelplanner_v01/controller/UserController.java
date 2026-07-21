package org.example.aitravelplanner_v01.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.aitravelplanner_v01.common.response.ApiResponse;
import org.example.aitravelplanner_v01.dto.request.ChangePasswordRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateAvatarRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateProfileRequest;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;
import org.example.aitravelplanner_v01.service.StorageService;
import org.example.aitravelplanner_v01.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Controller exposing REST API endpoints for user profile queries and updates.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management Module", description = "Endpoints managing authenticated user profile, avatar, and credentials")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final StorageService storageService;

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated profile details", description = "Returns active user information context")
    public ApiResponse<UserProfileResponse> getCurrentUser() {
        UserProfileResponse response = userService.getCurrentUser();
        return ApiResponse.success(response, "User profile retrieved successfully", "/api/v1/users/me");
    }

    @PutMapping("/me")
    @Operation(summary = "Update personal user profile details", description = "Updates user first name, last name, phone, address, timezone, preferred currency/language")
    public ApiResponse<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        UserProfileResponse response = userService.updateProfile(request);
        return ApiResponse.success(response, "Profile updated successfully", "/api/v1/users/me");
    }

    @PutMapping("/avatar")
    @Operation(summary = "Upload and update profile avatar image", description = "Uploads a new avatar file, replaces the old one if present, and updates the database")
    public ApiResponse<UserProfileResponse> updateAvatar(@RequestParam("file") MultipartFile file) {
        UserProfileResponse current = userService.getCurrentUser();

        // Store new file first
        String avatarUrl = storageService.store(file);

        // Delete old local file if it exists
        deleteOldAvatarFile(current.profilePictureUrl());

        // Update database
        UserProfileResponse response = userService.updateAvatar(avatarUrl);
        return ApiResponse.success(response, "Avatar uploaded successfully", "/api/v1/users/avatar");
    }

    @DeleteMapping("/avatar")
    @Operation(summary = "Delete profile avatar URL link", description = "Clears the user's avatar reference and deletes the file from disk")
    public ApiResponse<UserProfileResponse> deleteAvatar() {
        UserProfileResponse current = userService.getCurrentUser();

        // Delete old local file
        deleteOldAvatarFile(current.profilePictureUrl());

        // Clear database fields
        UserProfileResponse response = userService.deleteAvatar();
        return ApiResponse.success(response, "Avatar deleted successfully", "/api/v1/users/avatar");
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change user credentials password", description = "Validates existing password and applies new BCrypt hashed password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ApiResponse.success(null, "Password changed successfully", "/api/v1/users/change-password");
    }

    private void deleteOldAvatarFile(String avatarUrl) {
        if (avatarUrl != null && avatarUrl.startsWith("/uploads/avatar/")) {
            String filename = avatarUrl.substring("/uploads/avatar/".length());
            try {
                Path filePath = Paths.get("uploads/avatar").resolve(filename).normalize().toAbsolutePath();
                Files.deleteIfExists(filePath);
            } catch (Exception ex) {
                log.warn("Failed to delete old avatar file: {}", avatarUrl, ex);
            }
        }
    }
}

package org.example.aitravelplanner_v01.service;

import org.example.aitravelplanner_v01.dto.request.ChangePasswordRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateProfileRequest;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;

/**
 * Service interface specifying contract methods for retrieving and updating user profile details.
 */
public interface UserService {

    /**
     * Resolves the profile details of the currently authenticated user principal.
     *
     * @return the profile response record
     */
    UserProfileResponse getCurrentUser();

    /**
     * Modifies the profile details of the currently authenticated user.
     *
     * @param request the profile modification parameters
     * @return the updated profile response record
     */
    UserProfileResponse updateProfile(UpdateProfileRequest request);

    /**
     * Updates the avatar profile picture URL of the currently authenticated user.
     *
     * @param avatarUrl the new profile picture URL
     * @return the updated profile response record
     */
    UserProfileResponse updateAvatar(String avatarUrl);

    /**
     * Clears the avatar profile picture URL of the currently authenticated user.
     *
     * @return the updated profile response record
     */
    UserProfileResponse deleteAvatar();

    /**
     * Updates the password credentials of the currently authenticated user.
     * Invalidates all previous active refresh token sessions.
     *
     * @param request the password change parameters
     */
    void changePassword(ChangePasswordRequest request);
}

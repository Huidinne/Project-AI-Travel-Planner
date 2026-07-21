package org.example.aitravelplanner_v01.mapper;

import org.example.aitravelplanner_v01.dto.request.RegisterRequest;
import org.example.aitravelplanner_v01.dto.request.UpdateProfileRequest;
import org.example.aitravelplanner_v01.dto.response.UserProfileResponse;
import org.example.aitravelplanner_v01.entity.Role;
import org.example.aitravelplanner_v01.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Set;

/**
 * MapStruct mapper class for mapping user entity models to requests/responses DTOs.
 */
@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface UserMapper {

    /**
     * Maps registration requests parameters to a new User entity instance.
     *
     * @param request the registration request payload
     * @return the mapped User entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "phoneNumber", ignore = true)
    @Mapping(target = "profilePictureUrl", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "bio", ignore = true)
    @Mapping(target = "dateOfBirth", ignore = true)
    @Mapping(target = "gender", ignore = true)
    @Mapping(target = "address", ignore = true)
    @Mapping(target = "preferredLanguage", ignore = true)
    @Mapping(target = "preferredCurrency", ignore = true)
    @Mapping(target = "timezone", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "isEmailVerified", ignore = true)
    @Mapping(target = "oauthProvider", ignore = true)
    @Mapping(target = "oauthId", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(RegisterRequest request);

    /**
     * Maps user entity details to UserProfileResponse data records.
     *
     * @param user the source user entity
     * @return the mapped profile response record
     */
    @Mapping(target = "role", expression = "java(mapRolesToSingleRoleString(user.getRoles()))")
    UserProfileResponse toUserProfileResponse(User user);

    /**
     * Updates an existing User entity from an UpdateProfileRequest.
     * Ignores immutable fields.
     *
     * @param request the update profile request parameters
     * @param user    the target user entity to modify
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "profilePictureUrl", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "isEmailVerified", ignore = true)
    @Mapping(target = "oauthProvider", ignore = true)
    @Mapping(target = "oauthId", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateUserFromRequest(UpdateProfileRequest request, @MappingTarget User user);

    /**
     * Helper method to map a set of Roles to a single role string representation.
     *
     * @param roles the roles collection
     * @return string representation of the primary role
     */
    default String mapRolesToSingleRoleString(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        return roles.iterator().next().getName();
    }
}

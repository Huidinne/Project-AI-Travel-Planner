package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.example.aitravelplanner_v01.common.enums.AuthProvider;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing users in AITravelPlanner.
 * Extends {@link BaseEntity} to inherit auditing properties.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_email", columnList = "email", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Size(max = 255, message = "Profile picture URL must not exceed 255 characters")
    @Column(name = "profile_picture_url", length = 255)
    private String profilePictureUrl;

    @Size(max = 255, message = "Avatar URL must not exceed 255 characters")
    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Size(max = 500, message = "Bio must not exceed 500 characters")
    @Column(name = "bio", length = 500)
    private String bio;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    @Column(name = "gender", length = 20)
    private String gender;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    @Column(name = "address", length = 255)
    private String address;

    @Size(max = 10, message = "Preferred language must not exceed 10 characters")
    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage;

    @Size(max = 10, message = "Preferred currency must not exceed 10 characters")
    @Column(name = "preferred_currency", length = 10)
    private String preferredCurrency;

    @Size(max = 50, message = "Timezone must not exceed 50 characters")
    @Column(name = "timezone", length = 50)
    private String timezone;

    @NotNull(message = "Activation status is required")
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @NotNull(message = "Email verification status is required")
    @Column(name = "is_email_verified", nullable = false)
    @Builder.Default
    private Boolean isEmailVerified = false;

    @NotNull(message = "Auth provider is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "oauth_provider", nullable = false, length = 20)
    @Builder.Default
    private AuthProvider oauthProvider = AuthProvider.LOCAL;

    @Column(name = "oauth_id", length = 100)
    private String oauthId;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    public String getAvatarUrl() {
        return avatarUrl != null ? avatarUrl : profilePictureUrl;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl != null ? profilePictureUrl : avatarUrl;
    }
}

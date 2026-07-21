package org.example.aitravelplanner_v01.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Data Transfer Object for user profile updates.
 */
public record UpdateProfileRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        String lastName,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 500, message = "Bio must not exceed 500 characters")
        String bio,

        LocalDate dateOfBirth,

        @Size(max = 20, message = "Gender must not exceed 20 characters")
        String gender,

        @Size(max = 255, message = "Address must not exceed 255 characters")
        String address,

        @Size(max = 10, message = "Preferred language must not exceed 10 characters")
        String preferredLanguage,

        @Size(max = 10, message = "Preferred currency must not exceed 10 characters")
        String preferredCurrency,

        @Size(max = 50, message = "Timezone must not exceed 50 characters")
        String timezone
) {}

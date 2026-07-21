package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.example.aitravelplanner_v01.common.enums.CompanionRole;

/**
 * Entity class representing invited travel companions for a trip in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "travel_companions",
        indexes = {
                @Index(name = "idx_companions_trip_id", columnList = "trip_id"),
                @Index(name = "idx_companions_email", columnList = "companion_email")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_travel_companions", columnNames = {"trip_id", "companion_email"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravelCompanion extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @NotNull(message = "Parent trip is required")
    private Trip trip;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Companion email is required")
    @Size(max = 100, message = "Companion email must not exceed 100 characters")
    @Column(name = "companion_email", nullable = false, length = 100)
    private String companionEmail;

    @Size(max = 100, message = "Companion name must not exceed 100 characters")
    @Column(name = "companion_name", length = 100)
    private String companionName;

    @NotNull(message = "Role is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CompanionRole role = CompanionRole.VIEWER;
}

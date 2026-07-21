package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity class representing a user's bookmarked/favorite catalog destination.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "favorites",
        indexes = {
                @Index(name = "idx_favorites_user", columnList = "user_id"),
                @Index(name = "idx_favorites_destination", columnList = "destination_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_favorites_user_destination", columnNames = {"user_id", "destination_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Favorite extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id", nullable = false)
    @NotNull(message = "Destination is required")
    private Destination destination;
}

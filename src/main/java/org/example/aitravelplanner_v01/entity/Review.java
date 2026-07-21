package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entity class representing user ratings and written reviews for catalog destinations.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "reviews",
        indexes = {
                @Index(name = "idx_reviews_destination", columnList = "destination_id"),
                @Index(name = "idx_reviews_user", columnList = "user_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_reviews_user_destination", columnNames = {"user_id", "destination_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review extends BaseEntity {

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

    @NotNull(message = "Rating score is required")
    @DecimalMin(value = "1.0", message = "Rating score must be at least 1.0")
    @DecimalMax(value = "5.0", message = "Rating score must not exceed 5.0")
    @Column(nullable = false)
    private Double rating;

    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    @Column(columnDefinition = "TEXT")
    private String comment;
}

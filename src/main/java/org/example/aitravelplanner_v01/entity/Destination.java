package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entity class representing tourist destinations in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "destinations", indexes = {
        @Index(name = "idx_destinations_city_id", columnList = "city_id"),
        @Index(name = "idx_destinations_slug", columnList = "slug", unique = true),
        @Index(name = "idx_destinations_popular", columnList = "is_popular"),
        @Index(name = "idx_destinations_featured", columnList = "is_featured"),
        @Index(name = "idx_destinations_rating_price", columnList = "rating, average_price")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Destination extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    @NotNull(message = "City is required")
    private City city;

    @NotBlank(message = "Destination title is required")
    @Size(max = 150, message = "Destination title must not exceed 150 characters")
    @Column(nullable = false, length = 150)
    private String title;

    @NotBlank(message = "Destination slug is required")
    @Size(max = 160, message = "Destination slug must not exceed 160 characters")
    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @NotBlank(message = "Short description is required")
    @Size(max = 500, message = "Short description must not exceed 500 characters")
    @Column(name = "short_description", nullable = false, length = 500)
    private String shortDescription;

    @Column(name = "detailed_description", columnDefinition = "TEXT")
    private String detailedDescription;

    @NotNull(message = "Average price is required")
    @DecimalMin(value = "0.00", message = "Average price must be greater than or equal to 0")
    @Column(name = "average_price", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal averagePrice = BigDecimal.ZERO;

    @NotNull(message = "Rating is required")
    @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
    @DecimalMax(value = "5.0", message = "Rating cannot exceed 5.0")
    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0;

    @NotNull(message = "Review count is required")
    @Min(value = 0, message = "Review count must be at least 0")
    @Column(name = "review_count", nullable = false)
    @Builder.Default
    private Integer reviewCount = 0;

    @NotNull(message = "Popular status flag is required")
    @Column(name = "is_popular", nullable = false)
    @Builder.Default
    private Boolean isPopular = false;

    @NotNull(message = "Featured status flag is required")
    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "destination_categories",
            joinColumns = @JoinColumn(name = "destination_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    @Builder.Default
    private Set<Category> categories = new HashSet<>();

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DestinationImage> images = new ArrayList<>();
}

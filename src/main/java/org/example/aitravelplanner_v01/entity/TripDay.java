package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class representing a daily schedule within a trip in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "trip_days",
        indexes = {
                @Index(name = "idx_trip_days_trip_id", columnList = "trip_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_trip_days_index", columnNames = {"trip_id", "day_index"}),
                @UniqueConstraint(name = "uk_trip_days_date", columnNames = {"trip_id", "date"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripDay extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @NotNull(message = "Parent trip is required")
    private Trip trip;

    @NotNull(message = "Day index is required")
    @Min(value = 1, message = "Day index must be at least 1")
    @Column(name = "day_index", nullable = false)
    private Integer dayIndex;

    @NotNull(message = "Date is required")
    @Column(nullable = false)
    private LocalDate date;

    @Size(max = 150, message = "Title must not exceed 150 characters")
    @Column(length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "tripDay", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TripActivity> activities = new ArrayList<>();
}

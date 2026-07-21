package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Entity class representing scheduled activity events in a trip day in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "trip_activities", indexes = {
        @Index(name = "idx_activities_trip_day_id", columnList = "trip_day_id"),
        @Index(name = "idx_activities_destination_id", columnList = "destination_id"),
        @Index(name = "idx_activities_day_order", columnList = "trip_day_id, sequence_order")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripActivity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_day_id", nullable = false)
    @NotNull(message = "Parent trip day is required")
    private TripDay tripDay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Size(max = 150, message = "Custom title must not exceed 150 characters")
    @Column(name = "custom_title", length = 150)
    private String customTitle;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.00", message = "Estimated cost must be greater than or equal to 0")
    @Column(name = "estimated_cost", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @NotNull(message = "Sequence order is required")
    @Min(value = 0, message = "Sequence order must be at least 0")
    @Column(name = "sequence_order", nullable = false)
    @Builder.Default
    private Integer sequenceOrder = 0;
}

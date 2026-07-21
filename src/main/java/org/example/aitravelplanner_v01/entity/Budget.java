package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity class representing trip budget allocation and cost tracking in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "budgets", indexes = {
        @Index(name = "idx_budgets_trip_id", columnList = "trip_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Budget extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false, unique = true)
    @NotNull(message = "Parent trip is required")
    private Trip trip;

    @NotNull(message = "Total budget is required")
    @DecimalMin(value = "0.00", message = "Total budget must be greater than or equal to 0")
    @Column(name = "total_budget", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "0.00", message = "Estimated cost must be greater than or equal to 0")
    @Column(name = "estimated_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    @NotNull(message = "Actual cost is required")
    @DecimalMin(value = "0.00", message = "Actual cost must be greater than or equal to 0")
    @Column(name = "actual_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal actualCost = BigDecimal.ZERO;

    @NotBlank(message = "Currency is required")
    @Size(max = 10, message = "Currency must not exceed 10 characters")
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "USD";
}

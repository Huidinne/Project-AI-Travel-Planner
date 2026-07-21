package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing taxonomy categories in AITravelPlanner.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_categories_name", columnList = "name", unique = true),
        @Index(name = "idx_categories_slug", columnList = "slug", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category name is required")
    @Size(max = 50, message = "Category name must not exceed 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @NotBlank(message = "Category slug is required")
    @Size(max = 60, message = "Category slug must not exceed 60 characters")
    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Size(max = 255, message = "Icon URL must not exceed 255 characters")
    @Column(name = "icon_url", length = 255)
    private String iconUrl;

    @ManyToMany(mappedBy = "categories", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Destination> destinations = new HashSet<>();
}

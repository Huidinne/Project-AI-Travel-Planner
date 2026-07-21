package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity class storing user destination search queries, keywords, and filter parameters.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "search_history", indexes = {
        @Index(name = "idx_search_history_user", columnList = "user_id"),
        @Index(name = "idx_search_history_user_created", columnList = "user_id, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @Column(name = "keyword", length = 255)
    private String keyword;

    @Column(name = "destination_name", length = 255)
    private String destinationName;

    @Column(name = "filters_json", columnDefinition = "TEXT")
    private String filtersJson;
}

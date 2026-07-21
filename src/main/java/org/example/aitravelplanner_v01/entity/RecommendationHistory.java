package org.example.aitravelplanner_v01.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Entity class storing history logs of generated prompts, AI responses, provider model information, and execution duration.
 * Extends {@link BaseEntity} for auditing.
 */
@Entity
@Table(name = "recommendation_history", indexes = {
        @Index(name = "idx_rec_history_user", columnList = "user_id"),
        @Index(name = "idx_rec_history_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @NotBlank(message = "Provider is required")
    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    @NotBlank(message = "Prompt content is required")
    @Column(name = "prompt", columnDefinition = "LONGTEXT", nullable = false)
    private String prompt;

    @NotBlank(message = "AI response content is required")
    @Column(name = "ai_response", columnDefinition = "LONGTEXT", nullable = false)
    private String aiResponse;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
}

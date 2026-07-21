package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.DestinationImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link DestinationImage} database operations.
 */
@Repository
public interface DestinationImageRepository extends JpaRepository<DestinationImage, Long> {

    /**
     * Finds all images for a specific destination ordered by display sequence.
     *
     * @param destinationId the target destination ID
     * @return ordered list of destination images
     */
    List<DestinationImage> findByDestinationIdOrderByDisplayOrderAsc(Long destinationId);

    /**
     * Finds the primary cover image for a specific destination.
     *
     * @param destinationId the target destination ID
     * @return an {@link Optional} containing the primary image if designated
     */
    Optional<DestinationImage> findByDestinationIdAndIsPrimaryTrue(Long destinationId);

    /**
     * Deletes all images belonging to a specific destination ID.
     *
     * @param destinationId the destination ID
     */
    void deleteByDestinationId(Long destinationId);
}

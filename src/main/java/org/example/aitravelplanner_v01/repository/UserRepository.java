package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.dto.response.stats.ActiveUserResponse;
import org.example.aitravelplanner_v01.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing {@link User} database operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT new org.example.aitravelplanner_v01.dto.response.stats.ActiveUserResponse(u.id, CONCAT(u.firstName, ' ', u.lastName), u.email, u.avatarUrl, COUNT(t.id)) FROM User u LEFT JOIN Trip t ON t.user.id = u.id GROUP BY u.id, u.firstName, u.lastName, u.email, u.avatarUrl ORDER BY COUNT(t.id) DESC")
    List<ActiveUserResponse> findMostActiveUsers(Pageable pageable);

    /**
     * Finds a user by their unique email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the user if found, or empty
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user already exists with the specified email.
     *
     * @param email the email to verify uniqueness for
     * @return true if a user matches, false otherwise
     */
    boolean existsByEmail(String email);
}

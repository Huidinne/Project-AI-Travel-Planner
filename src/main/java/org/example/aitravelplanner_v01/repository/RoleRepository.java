package org.example.aitravelplanner_v01.repository;

import org.example.aitravelplanner_v01.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Role} database operations.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Finds a role by its unique name string.
     *
     * @param name the role name
     * @return an {@link Optional} containing the role if found, or empty
     */
    Optional<Role> findByName(String name);
}

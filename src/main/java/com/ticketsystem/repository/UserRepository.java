package com.ticketsystem.repository;

import com.ticketsystem.entity.User;
import com.ticketsystem.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA generates all SQL at runtime from these method signatures.
 * You never write SQL — the method name IS the query.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Used by JwtAuthFilter to load the authenticated user
    Optional<User> findByEmail(String email);

    // Check email uniqueness during registration
    boolean existsByEmail(String email);

    // Admin endpoint: list all technicians for ticket assignment
    List<User> findByRole(Role role);
}

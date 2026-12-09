package com.nexus.backend.repository;

import com.nexus.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Retrieve a user by their unique email address (used during login and token generation)
    Optional<User> findByEmail(String email);

    // Retrieve a user by their unique username
    Optional<User> findByUsername(String username);

    // Check if an email is already registered in the system (used for registration validation)
    boolean existsByEmail(String email);

    // Check if a username is already taken (used for registration validation)
    boolean existsByUsername(String username);
}

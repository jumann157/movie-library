package com.moviesite.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.moviesite.backend.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /** A user by username, if one exists. */
    Optional<User> findByUsername(String username);
}

package com.moviesite.backend.services;

import org.springframework.stereotype.Service;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.repository.UserRepository;

@Service
public class UserService {
    private UserRepository userRepo;

    /** Creates the service and makes sure the test user exists. */
    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;

        createTestUser();
    }

    /** Creates the test user "abc123" on first startup only (usernames must be unique). */
    private void createTestUser() {
        if (userRepo.findByUsername("abc123").isEmpty()) {
            User userTest = new User("abc123", "abc123@gmail.com", "mypass123");
            userRepo.save(userTest);
        }
    }

    /**
     * Finds a user by username.
     * @throws java.util.NoSuchElementException if there is no user with that username
     */
    public User getUser(String username) {
        return userRepo.findByUsername(username).orElseThrow();
    }
}

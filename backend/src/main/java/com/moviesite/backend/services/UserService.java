package com.moviesite.backend.services;

import org.springframework.stereotype.Service;

import com.moviesite.backend.entity.User;
import com.moviesite.backend.repository.UserRepository;

@Service
public class UserService {
    private UserRepository userRepo;

    public UserService(UserRepository userRepo) {
        this.userRepo = userRepo;

        createTestUser();
    }

    // creates the test user on first startup only (username must be unique)
    private void createTestUser() {
        if (userRepo.findByUsername("abc123").isEmpty()) {
            User userTest = new User("abc123", "abc123@gmail.com", "mypass123");
            userRepo.save(userTest);
        }
    }

    public User getUser(String username) {
        return userRepo.findByUsername(username).orElseThrow();
    }
}

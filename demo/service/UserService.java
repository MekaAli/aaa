package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor // Automatically injects the UserRepository via constructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // Inject the bean

    @Transactional
    public User registerNewUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé par un autre compte.");
        }

        // Encrypt the password if it exists (local signup)
        if (user.getPassword() != null) {
          user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        // Default role if none provided
        if (user.getRole() == null) {
            user.setRole(User.Role.CUSTOMER);
        }
        
        return userRepository.save(user);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public User processOAuthPostLogin(String email, String googleId, String name) {
        return userRepository.findByEmail(email)
            .map(existingUser -> {
                // Update Google ID if it wasn't linked yet
                if (existingUser.getGoogleId() == null) {
                    existingUser.setGoogleId(googleId);
                    return userRepository.save(existingUser);
                }
                return existingUser;
            })
            .orElseGet(() -> {
                // Create new user if first time logging in with Google
                User newUser = User.builder()
                        .email(email)
                        .fullName(name)
                        .googleId(googleId)
                        .role(User.Role.CUSTOMER) // Default to customer
                        .build();
                return userRepository.save(newUser);
            });
    }
}
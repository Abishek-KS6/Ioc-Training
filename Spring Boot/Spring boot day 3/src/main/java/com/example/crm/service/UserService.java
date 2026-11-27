package com.example.crm.service;

import com.example.crm.model.Role;
import com.example.crm.model.User;
import com.example.crm.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerAgent(String username, String rawPassword, String fullName) {
        String normalized = username.trim().toLowerCase();
        if (userRepository.existsByUsername(normalized)) {
            throw new IllegalArgumentException("Username '" + normalized + "' is already taken.");
        }
        User user = new User(normalized, passwordEncoder.encode(rawPassword), fullName.trim(), Role.ROLE_AGENT);
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }
}

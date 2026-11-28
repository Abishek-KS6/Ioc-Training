package com.example.crm.service;

import com.example.crm.model.Role;
import com.example.crm.model.User;
import com.example.crm.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern PASSWORD_POLICY =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+=-]).{8,100}$");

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
        if (rawPassword == null || !PASSWORD_POLICY.matcher(rawPassword).matches()) {
            throw new IllegalArgumentException(
                    "Password must be 8-100 characters and include uppercase, lowercase, a digit, and a special character."
            );
        }
        User user = new User(normalized, passwordEncoder.encode(rawPassword), fullName.trim(), Role.ROLE_AGENT);
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }
}

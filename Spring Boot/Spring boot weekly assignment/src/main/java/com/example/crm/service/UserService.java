package com.example.crm.service;

import com.example.crm.model.Role;
import com.example.crm.model.User;
import com.example.crm.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern PASSWORD_POLICY =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+=-]).{8,100}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional
    public User registerAgent(String username, String rawPassword, String fullName) {
        String normalized = username.trim().toLowerCase();
        if (userRepository.existsByUsername(normalized)) {
            throw new IllegalArgumentException("Username '" + normalized + "' is already taken.");
        }
        validatePasswordStrength(rawPassword);
        User user = new User(normalized, passwordEncoder.encode(rawPassword), fullName.trim(), Role.ROLE_AGENT);
        User saved = userRepository.save(user);
        auditService.log(normalized, "USER_REGISTERED", "New agent account registered");
        return saved;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        validatePasswordStrength(newPassword);
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password must be different from your current password.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditService.log(user.getUsername(), "PASSWORD_CHANGED", "User changed account password");
    }

    @Transactional
    public void toggleUserEnabled(Long userId, String actingAdminUsername) {
        User target = findById(userId);
        if (target.getUsername().equalsIgnoreCase(actingAdminUsername)) {
            throw new IllegalArgumentException("You cannot disable your own account.");
        }
        target.setEnabled(!target.isEnabled());
        userRepository.save(target);
        auditService.log(actingAdminUsername, "USER_STATUS_CHANGED",
                "Set user '" + target.getUsername() + "' enabled=" + target.isEnabled());
    }

    @Transactional
    public void unlockUser(Long userId, String actingAdminUsername) {
        User target = findById(userId);
        target.setFailedLoginAttempts(0);
        target.setLockTime(null);
        userRepository.save(target);
        auditService.log(actingAdminUsername, "ACCOUNT_UNLOCKED",
                "Admin unlocked user '" + target.getUsername() + "'");
    }

    private void validatePasswordStrength(String rawPassword) {
        if (rawPassword == null || !PASSWORD_POLICY.matcher(rawPassword).matches()) {
            throw new IllegalArgumentException(
                    "Password must be 8-100 characters and include uppercase, lowercase, a digit, and a special character."
            );
        }
    }
}

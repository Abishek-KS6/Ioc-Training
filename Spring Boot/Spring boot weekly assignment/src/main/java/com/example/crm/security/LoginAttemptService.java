package com.example.crm.security;

import com.example.crm.model.User;
import com.example.crm.repository.UserRepository;
import com.example.crm.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LoginAttemptService {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final long LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final AuditService auditService;

    public LoginAttemptService(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional
    public void recordFailedAttempt(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        String normalized = username.trim().toLowerCase();
        userRepository.findByUsername(normalized).ifPresent(user -> {
            if (isAccountLocked(user)) {
                return;
            }
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setLockTime(LocalDateTime.now());
                auditService.log(normalized, "ACCOUNT_LOCKED",
                        "Account locked after " + MAX_FAILED_ATTEMPTS + " failed login attempts");
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public void resetFailedAttempts(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        userRepository.findByUsername(username.trim().toLowerCase()).ifPresent(user -> {
            if (user.getFailedLoginAttempts() > 0 || user.getLockTime() != null) {
                user.setFailedLoginAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            }
        });
    }

    @Transactional
    public boolean isAccountLocked(User user) {
        if (user.getLockTime() == null) {
            return false;
        }
        LocalDateTime unlockTime = user.getLockTime().plusMinutes(LOCK_DURATION_MINUTES);
        if (unlockTime.isAfter(LocalDateTime.now())) {
            return true;
        }
        user.setLockTime(null);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);
        return false;
    }
}

package com.crimedb.services;

import com.crimedb.models.User;
import com.crimedb.repositories.UserRepository;
import com.crimedb.security.PasswordHasher;
import com.crimedb.security.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class AuthService {
    private final UserRepository userRepository = new UserRepository();
    private final AuditService auditService = new AuditService();

    public User login(String username, String password) throws SQLException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));
        if (!"Active".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("This account is disabled.");
        }
        if (!PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        user.login();
        userRepository.updateLastLogin(user.getUserId(), LocalDateTime.now());
        SessionManager.setCurrentUser(user);
        auditService.log("LOGIN", "USER", String.valueOf(user.getUserId()), "User logged in successfully.");
        return user;
    }

    public void logout() {
        if (SessionManager.getCurrentUser() != null) {
            auditService.log("LOGOUT", "USER", String.valueOf(SessionManager.getCurrentUser().getUserId()), "User logged out.");
        }
        SessionManager.clear();
    }
}

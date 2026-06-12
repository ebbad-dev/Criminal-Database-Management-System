package com.crimedb.models;

import java.time.LocalDateTime;

/**
 * Encapsulation: user state is private and exposed through getters/setters.
 * Abstraction: subclasses specialize permissions without duplicating common account data.
 */
public class User {
    private int userId;
    private String fullName;
    private String username;
    private String passwordHash;
    private String role;
    private String email;
    private String phone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;

    public User() {
    }

    public User(int userId, String fullName, String username, String passwordHash, String role,
                String email, String phone, String status, LocalDateTime createdAt, LocalDateTime lastLoginAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.createdAt = createdAt;
        this.lastLoginAt = lastLoginAt;
    }

    public boolean hasPermission(String permission) {
        return "Admin".equalsIgnoreCase(role) || "DASHBOARD".equals(permission);
    }

    public void login() {
        lastLoginAt = LocalDateTime.now();
    }

    public void logout() {
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}

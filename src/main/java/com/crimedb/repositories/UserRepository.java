package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository implements CrudRepository<User> {
    @Override
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM users ORDER BY role, full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(map(rs));
        }
        return users;
    }

    @Override
    public Optional<User> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE user_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int save(User user) throws SQLException {
        String sql = """
            INSERT INTO users(full_name, username, password_hash, role, email, phone, status, created_at, last_login_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, user, false);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    @Override
    public void update(User user) throws SQLException {
        String sql = """
            UPDATE users SET full_name=?, username=?, password_hash=?, role=?, email=?, phone=?, status=?,
            created_at=?, last_login_at=? WHERE user_id=?
            """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            fill(ps, user, true);
            ps.executeUpdate();
        }
    }

    public void updateLastLogin(int userId, LocalDateTime lastLogin) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE users SET last_login_at = ? WHERE user_id = ?")) {
            ps.setString(1, lastLogin.toString());
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void fill(PreparedStatement ps, User user, boolean includeId) throws SQLException {
        ps.setString(1, user.getFullName());
        ps.setString(2, user.getUsername());
        ps.setString(3, user.getPasswordHash());
        ps.setString(4, user.getRole());
        ps.setString(5, user.getEmail());
        ps.setString(6, user.getPhone());
        ps.setString(7, user.getStatus());
        ps.setString(8, safeDateTime(user.getCreatedAt()));
        ps.setString(9, safeDateTime(user.getLastLoginAt()));
        if (includeId) ps.setInt(10, user.getUserId());
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("user_id"),
            rs.getString("full_name"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("role"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("status"),
            parseDateTime(rs.getString("created_at")),
            parseDateTime(rs.getString("last_login_at"))
        );
    }

    private LocalDateTime parseDateTime(String value) {
        return value == null || value.isBlank() ? null : LocalDateTime.parse(value);
    }

    private String safeDateTime(LocalDateTime value) {
        return value == null ? null : value.toString();
    }
}

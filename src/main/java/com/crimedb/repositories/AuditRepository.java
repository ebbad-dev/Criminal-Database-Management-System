package com.crimedb.repositories;

import com.crimedb.database.DatabaseConnection;
import com.crimedb.models.AuditLog;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditRepository {
    public void log(int userId, String action, String entityType, String entityId, String details) throws SQLException {
        String sql = "INSERT INTO audit_logs(user_id, action, entity_type, entity_id, timestamp, details) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            if (userId == 0) ps.setNull(1, Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, entityType);
            ps.setString(4, entityId);
            ps.setString(5, LocalDateTime.now().toString());
            ps.setString(6, details);
            ps.executeUpdate();
        }
    }

    public List<AuditLog> findRecent(int limit) throws SQLException {
        List<AuditLog> logs = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setLogId(rs.getInt("log_id"));
                    log.setUserId(rs.getInt("user_id"));
                    log.setAction(rs.getString("action"));
                    log.setEntityType(rs.getString("entity_type"));
                    log.setEntityId(rs.getString("entity_id"));
                    log.setTimestamp(LocalDateTime.parse(rs.getString("timestamp")));
                    log.setDetails(rs.getString("details"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }
}

package com.crimedb.services;

import com.crimedb.repositories.AuditRepository;
import com.crimedb.security.SessionManager;

import java.sql.SQLException;

public class AuditService {
    private final AuditRepository auditRepository = new AuditRepository();

    public void log(String action, String entityType, String entityId, String details) {
        try {
            int userId = SessionManager.getCurrentUser() == null ? 0 : SessionManager.getCurrentUser().getUserId();
            auditRepository.log(userId, action, entityType, entityId, details);
        } catch (SQLException ignored) {
            // Audit logging should not crash the user workflow.
        }
    }

    public AuditRepository getAuditRepository() {
        return auditRepository;
    }
}

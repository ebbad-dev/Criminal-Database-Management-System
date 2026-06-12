package com.crimedb.security;

import com.crimedb.models.User;

import java.util.Set;

public final class RolePermissionManager {
    private RolePermissionManager() {
    }

    public static boolean canAccess(User user, String permission) {
        if (user == null || !"Active".equalsIgnoreCase(user.getStatus())) {
            return false;
        }
        String role = user.getRole();
        if ("Admin".equalsIgnoreCase(role)) {
            return true;
        }
        if ("Officer".equalsIgnoreCase(role)) {
            return Set.of(
                "DASHBOARD", "CRIMINAL_READ", "CRIMINAL_WRITE", "CRIME_READ", "CRIME_WRITE",
                "CASE_READ", "CASE_WRITE", "EVIDENCE_READ", "EVIDENCE_WRITE", "FACE_MATCH",
                "REPORT_LIMITED"
            ).contains(permission);
        }
        return Set.of("DASHBOARD", "CRIMINAL_READ_LIMITED", "CRIME_READ_LIMITED").contains(permission);
    }
}

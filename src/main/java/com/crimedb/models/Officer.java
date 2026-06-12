package com.crimedb.models;

import java.util.Set;

/** Inheritance and polymorphism: Officer overrides permission behavior. */
public class Officer extends User {
    private static final Set<String> OFFICER_PERMISSIONS = Set.of(
        "DASHBOARD", "CRIMINAL_READ", "CRIMINAL_WRITE", "CRIME_READ", "CRIME_WRITE",
        "CASE_READ", "CASE_WRITE", "EVIDENCE_READ", "EVIDENCE_WRITE", "FACE_MATCH", "REPORT_LIMITED"
    );

    @Override
    public boolean hasPermission(String permission) {
        return OFFICER_PERMISSIONS.contains(permission);
    }
}

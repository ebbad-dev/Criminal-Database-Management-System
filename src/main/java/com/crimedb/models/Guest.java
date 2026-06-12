package com.crimedb.models;

import java.util.Set;

/** Inheritance and polymorphism: Guest is a read-only User variant. */
public class Guest extends User {
    private static final Set<String> GUEST_PERMISSIONS = Set.of("DASHBOARD", "CRIMINAL_READ_LIMITED", "CRIME_READ_LIMITED");

    @Override
    public boolean hasPermission(String permission) {
        return GUEST_PERMISSIONS.contains(permission);
    }
}

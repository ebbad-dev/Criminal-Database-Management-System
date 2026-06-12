package com.crimedb.utils;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
    }

    public static boolean isEmail(String value) {
        return value == null || value.isBlank() || value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isPhone(String value) {
        return value == null || value.isBlank() || value.matches("^[0-9+\\-() ]{7,20}$");
    }
}

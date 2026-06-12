package com.crimedb.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {
    private PasswordHasher() {
    }

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean verify(String plainPassword, String passwordHash) {
        return plainPassword != null && passwordHash != null && BCrypt.checkpw(plainPassword, passwordHash);
    }
}

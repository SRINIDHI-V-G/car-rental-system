package com.srini.carrental.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHasher {
    private PasswordHasher() { }

    public static String hash(String password) {
        validate(password);
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean matches(String password, String passwordHash) {
        return password != null && passwordHash != null && BCrypt.checkpw(password, passwordHash);
    }

    private static void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
    }
}

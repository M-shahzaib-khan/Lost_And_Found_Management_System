package com.example.demo3.util;


import org.mindrot.jbcrypt.BCrypt;

/**
 * PasswordUtil - handles bcrypt password hashing and verification.
 */
public class PasswordUtil {

    private static final int BCRYPT_COST = 10;

    /**
     * Hashes a plain-text password using bcrypt.
     * @param plainPassword the raw password
     * @return bcrypt hash string
     */
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    /**
     * Verifies a plain password against a stored bcrypt hash.
     * @param plainPassword the raw password attempt
     * @param hashedPassword the stored hash from the DB
     * @return true if they match
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

    /**
     * Validates password strength:
     * - At least 8 characters
     * - At least one uppercase letter
     * - At least one digit
     * - At least one special character
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasUpper   = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit   = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> "!@#$%^&*()_+-=[]{}|;':\",./<>?".indexOf(c) >= 0);
        return hasUpper && hasDigit && hasSpecial;
    }
}


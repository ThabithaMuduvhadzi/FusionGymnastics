package com.gymcentre.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for secure password hashing using BCrypt.
 * 
 * Usage:
 *   String hash = PasswordUtil.hashPassword("myPassword");
 *   boolean match = PasswordUtil.checkPassword("myPassword", hash);
 */
public class PasswordUtil {

    // BCrypt work factor (higher = more secure but slower)
    private static final int WORK_FACTOR = 10;

    /**
     * Hashes a plain-text password using BCrypt.
     * @param plainPassword The plain-text password.
     * @return The BCrypt hash string.
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Checks whether a plain-text password matches a BCrypt hash.
     * @param plainPassword The plain-text password to verify.
     * @param hashedPassword The stored BCrypt hash.
     * @return true if the password matches, false otherwise.
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}

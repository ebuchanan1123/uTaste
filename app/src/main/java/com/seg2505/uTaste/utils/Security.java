package com.seg2505.uTaste.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import android.util.Base64;

/**
 * Utility class for handling password security, including hashing and verification.
 */
public class Security {

    /**
     * Generates a random salt for password hashing.
     * @return A Base64 encoded salt string.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    /**
     * Hashes a password with a given salt using SHA-256.
     * <a href="https://stackoverflow.com/questions/18142745/how-do-i-generate-a-salt-in-java-for-salted-hash">reference</a>
     * @param password The plain text password to hash.
     * @param salt The salt to use for hashing.
     * @return The hashed password as a Base64 encoded string.
     * */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String salted = salt + password;
            byte[] hash = md.digest(salted.getBytes());
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies a password against a hashed password and salt.
     * @param password The plain text password to verify.
     * @param hashedPassword The hashed password to compare against.
     * @param salt The salt used for hashing.
     * @return True if the password matches, false otherwise.
     */
    public static boolean verifyPassword(String password, String hashedPassword, String salt) {
        String hashedInput = hashPassword(password, salt);
        return hashedInput.equals(hashedPassword);
    }


}

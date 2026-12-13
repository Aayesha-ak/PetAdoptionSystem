package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * PasswordUtil handles salted SHA-256 password hashing and verification
 * so plain-text passwords are never stored in files.
 */
public final class PasswordUtil {

    private static final String HASH_PREFIX = "sha256$";
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private PasswordUtil() {
    }

    /**
     * Checks whether a password string is already in hashed format.
     */
    public static boolean isHashed(String value) {
        return value != null && value.startsWith(HASH_PREFIX);
    }

    /**
     * Hashes a plain-text password using a random salt and SHA-256.
     * Stored format: sha256$<saltHex>$<hashHex>
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            return "";
        }
        if (isHashed(plainPassword)) {
            return plainPassword;
        }

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        String saltHex = HEX.formatHex(salt);
        String hashHex = sha256Hex(saltHex, plainPassword);
        return HASH_PREFIX + saltHex + "$" + hashHex;
    }

    /**
     * Verifies a plain-text password against the stored salted SHA-256 hash.
     */
    public static boolean verifyPassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        if (!isHashed(storedPassword)) {
            return storedPassword.equals(inputPassword);
        }

        String[] parts = storedPassword.split("\\$");
        if (parts.length != 3) {
            return false;
        }

        String saltHex = parts[1];
        String expectedHashHex = parts[2];
        String actualHashHex = sha256Hex(saltHex, inputPassword);
        return expectedHashHex.equals(actualHashHex);
    }

    private static String sha256Hex(String saltHex, String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(saltHex.getBytes(StandardCharsets.UTF_8));
            byte[] hashed = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return HEX.formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable.", e);
        }
    }
}

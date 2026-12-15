package main;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {

    private final String username;
    private final boolean isAdmin;
    private byte[] salt;
    private final int hashIterations = 100000;
    private final int hashKeyLength = 256; // in bits
    private byte[] passwordHash;

    public User(String username, String password, boolean isAdmin) {
        this.username = requireNotBlank(username, "Username cannot be blank.").trim();
        this.isAdmin = isAdmin;
        setPassword(password);
    }

    private static String requireNotBlank(String value, String errorMessage) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(errorMessage);
        }
        return value;
    }

    public User(String username, boolean isAdmin, byte[] savedHash, byte[] savedSalt) {
        this.username = username.trim();
        this.isAdmin = isAdmin;
        this.passwordHash = savedHash.clone();
        this.salt = savedSalt.clone();
    }

    private void setPassword(String password) {
        requireNotBlank(password, "Password cannot be blank.");

        byte[] newSalt = new byte[16];
        new SecureRandom().nextBytes(newSalt);
        byte[] newHash = hashPassword(password, newSalt);

        this.salt = newSalt;
        this.passwordHash = newHash;
    }

    public void changePassword(String currentPassword, String newPassword) {
        if (!matchesPassword(currentPassword)) {
            throw new IllegalArgumentException("Incorrect current password.");
        }

        setPassword(newPassword);
    }

    private byte[] hashPassword(String password, byte[] salt) {
        PBEKeySpec specification = new PBEKeySpec(password.toCharArray(), salt, hashIterations, hashKeyLength);

        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new RuntimeException("Error hashing password", e);
        } finally {
            specification.clearPassword();
        }
    }

    public boolean matchesPassword(String password) {
        if (password == null) {
            return false;
        } else {
            return MessageDigest.isEqual(passwordHash, hashPassword(password, salt));
        }
    }

    public String getUsername() {
        return username;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public byte[] getPasswordHash() {
        return passwordHash.clone();
    }

    public byte[] getSalt() {
        return salt.clone();
    }
}

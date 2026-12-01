package main;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class User {

    private final String username;
    private final boolean isAdmin;
    private final byte[] salt;
    private final int hashIterations = 100000;
    private final int hashKeyLength = 256; // in bits
    private final byte[] passwordHash;

    public User(String username, String password, boolean isAdmin) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username cannot be blank.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password cannot be blank.");
        }

        this.username = username.trim();
        this.isAdmin = isAdmin;

        this.salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        passwordHash = hashPassword(password);
    }

    public User(String username, boolean isAdmin, byte[] savedHash, byte[] savedSalt) {
        this.username = username.trim();
        this.isAdmin = isAdmin;
        this.passwordHash = savedHash.clone();
        this.salt = savedSalt.clone();
    }

    private byte[] hashPassword(String password) {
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
            return MessageDigest.isEqual(passwordHash, hashPassword(password));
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

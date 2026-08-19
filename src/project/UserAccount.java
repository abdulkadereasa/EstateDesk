package project;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private final String username;
    // Kept only for backwards compatibility with v8-v11 serialized accounts.
    private String password;
    private String passwordHash;
    private String passwordSalt;
    private final boolean admin;
    private Set<String> favoriteProperties;
    private Set<String> interestedProperties;

    public UserAccount(String username, String password, boolean admin) {
        this.username = username;
        this.admin = admin;
        this.favoriteProperties = new HashSet<>();
        this.interestedProperties = new HashSet<>();
        setPassword(password);
    }
    public String getUsername() { return username; }
    public boolean isAdmin() { return admin; }

    public boolean passwordMatches(String value) {
        if (value == null) return false;
        if (passwordHash != null && passwordSalt != null) {
            String candidate = hash(value, Base64.getDecoder().decode(passwordSalt));
            return MessageDigest.isEqual(candidate.getBytes(StandardCharsets.UTF_8), passwordHash.getBytes(StandardCharsets.UTF_8));
        }
        // Seamless migration for accounts created by older EstateDesk versions.
        if (password != null && password.equals(value)) {
            setPassword(value);
            return true;
        }
        return false;
    }

    public void setPassword(String value) {
        if (value == null || value.length() < 8) return;
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        passwordSalt = Base64.getEncoder().encodeToString(salt);
        passwordHash = hash(value, salt);
        password = null;
    }

    private static String hash(String value, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(value.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            byte[] encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(encoded);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        }
    }

    static UserAccount fromStoredCredentials(String username, String hash, String salt, boolean admin) {
        UserAccount u = new UserAccount(username, "temporary-password", admin);
        u.passwordHash = hash; u.passwordSalt = salt; u.password = null;
        return u;
    }
    /** Prepare credentials loaded from legacy serialized accounts for SQLite storage. */
    boolean prepareForMigration() {
        if (passwordHash != null && passwordSalt != null) return true;
        if (password != null && password.length() >= 8) {
            setPassword(password);
            return passwordHash != null && passwordSalt != null;
        }
        return false;
    }

    boolean hasUsableCredentials() {
        return passwordHash != null && passwordSalt != null;
    }

    String getPasswordHash() { return passwordHash; }
    String getPasswordSalt() { return passwordSalt; }
    Set<String> getFavoriteProperties() { return new HashSet<>(favorites()); }
    Set<String> getInterestedProperties() { return new HashSet<>(interests()); }

    private Set<String> favorites() { if (favoriteProperties == null) favoriteProperties = new HashSet<>(); return favoriteProperties; }
    private Set<String> interests() { if (interestedProperties == null) interestedProperties = new HashSet<>(); return interestedProperties; }
    public boolean isFavorite(String key) { return favorites().contains(key); }
    public void setFavorite(String key, boolean value) { if (value) favorites().add(key); else favorites().remove(key); }
    public boolean isInterested(String key) { return interests().contains(key); }
    public void setInterested(String key, boolean value) { if (value) interests().add(key); else interests().remove(key); }
}

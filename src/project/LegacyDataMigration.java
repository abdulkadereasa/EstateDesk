package project;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** One-time import from EstateDesk v13 and earlier .dat files into SQLite. */
public final class LegacyDataMigration {
    private static final String META_KEY = "legacy_migration_v14";
    private static boolean checked;
    private static boolean running;

    private LegacyDataMigration() {}

    public static synchronized void migrateIfNeeded() {
        if (checked || running) return;
        running = true;
        try {
            if (DatabaseManager.hasMeta(META_KEY)) {
                checked = true;
                return;
            }

            // Never overwrite an already populated SQLite database.
            if (!DatabaseManager.isEmpty()) {
                DatabaseManager.setMeta(META_KEY, "existing-db");
                checked = true;
                return;
            }

            Path dir = DatabaseManager.getDatabaseFile().getParent();
            List<Property> properties = read(dir.resolve("properties.dat"));
            List<UserAccount> users = read(dir.resolve("users.dat"));
            List<Inquiry> inquiries = read(dir.resolve("inquiries.dat"));

            if (!properties.isEmpty()) PropertyStorage.save(properties);

            if (!users.isEmpty()) {
                List<UserAccount> validUsers = new ArrayList<>();
                for (UserAccount user : users) {
                    // v8-v11 may contain a legacy plaintext password. Convert it
                    // to PBKDF2 before writing the account to SQLite. Accounts
                    // with no recoverable credentials are skipped instead of
                    // creating permanently unusable rows.
                    if (user.prepareForMigration()) validUsers.add(user);
                }
                if (!validUsers.isEmpty()) UserStorage.save(validUsers);
            }

            if (!inquiries.isEmpty()) InquiryStorage.save(inquiries);

            DatabaseManager.setMeta(META_KEY, "completed");
            checked = true;
        } catch (Exception e) {
            System.err.println("Legacy data migration skipped: " + e.getMessage());
            // Do not mark a failed migration as complete; a later run may retry.
        } finally {
            running = false;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> read(Path file) {
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            Object value = in.readObject();
            return value instanceof List<?> ? (List<T>) value : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Could not read legacy file " + file.getFileName() + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}

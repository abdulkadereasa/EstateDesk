package project;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.zip.*;

public final class BackupManager {
    private BackupManager() {}

    public static Path appDir() {
        return Paths.get(System.getProperty("user.home", "."), ".real-estate-manager");
    }

    /**
     * Creates a user-data backup. SQLite is checkpointed first so the main
     * estatedesk.db file contains committed WAL changes. Legacy .dat files are
     * intentionally excluded from new backups; they are migration inputs, not
     * the active database.
     */
    public static void createBackup(Path target) throws IOException {
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);

        checkpointDatabase();

        Path root = appDir();
        try (ZipOutputStream zip = new ZipOutputStream(
                new BufferedOutputStream(Files.newOutputStream(target)))) {
            if (!Files.exists(root)) return;

            Path database = DatabaseManager.getDatabaseFile();
            if (Files.isRegularFile(database)) addFile(zip, root, database);

            Path photos = root.resolve("photos");
            if (Files.isDirectory(photos)) {
                try (java.util.stream.Stream<Path> paths = Files.walk(photos)) {
                    for (Iterator<Path> it = paths.filter(Files::isRegularFile).iterator(); it.hasNext();) {
                        addFile(zip, root, it.next());
                    }
                }
            }
        }
    }

    private static void checkpointDatabase() throws IOException {
        try (Connection c = DatabaseManager.connect(); Statement s = c.createStatement()) {
            s.execute("PRAGMA wal_checkpoint(FULL)");
        } catch (SQLException e) {
            throw new IOException("Could not prepare SQLite database for backup", e);
        }
    }

    private static void addFile(ZipOutputStream zip, Path root, Path file) throws IOException {
        ZipEntry entry = new ZipEntry(root.relativize(file).toString().replace('\\', '/'));
        zip.putNextEntry(entry);
        Files.copy(file, zip);
        zip.closeEntry();
    }

    public static void exportPropertiesCsv(Path target, List<Property> properties) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            w.write("Name,Type,Size,Price,Address,Status,Interested,On Market,Description,Photo");
            w.newLine();
            for (Property p : properties) {
                String[] vals = {
                    p.getName(), p.getType(), String.valueOf(p.getSize()),
                    String.valueOf(p.getPrice()), p.getAddress(),
                    p.isRent() ? "Rent" : "Sale", String.valueOf(p.getInterested()),
                    p.isOnMarket() ? "Yes" : "No", p.getDescription(), p.getImagePath()
                };
                for (int i = 0; i < vals.length; i++) {
                    if (i > 0) w.write(',');
                    w.write(csv(vals[i]));
                }
                w.newLine();
            }
        }
    }

    private static String csv(String s) {
        if (s == null) s = "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}

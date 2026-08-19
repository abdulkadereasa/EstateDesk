package project;

import java.io.IOException;
import java.nio.file.*;

/** Copies user-selected property photos into application-managed storage. */
public final class AssetStorage {
    private static final String APP_DIR = ".real-estate-manager";
    private static final String PHOTOS_DIR = "photos";
    private AssetStorage() {}

    public static String importPhoto(String sourcePath) {
        if (sourcePath == null || sourcePath.trim().isEmpty()) return "";
        try {
            Path source = Paths.get(sourcePath).toAbsolutePath().normalize();
            if (!Files.exists(source) || !Files.isRegularFile(source)) return sourcePath;
            Path dir = Paths.get(System.getProperty("user.home", "."), APP_DIR, PHOTOS_DIR);
            Files.createDirectories(dir);
            if (source.startsWith(dir.toAbsolutePath().normalize())) return source.toString();
            String fileName = source.getFileName().toString();
            String ext = "";
            int dot = fileName.lastIndexOf('.');
            if (dot >= 0) ext = fileName.substring(dot);
            String safe = (dot >= 0 ? fileName.substring(0, dot) : fileName).replaceAll("[^A-Za-z0-9_-]", "_");
            if (safe.isEmpty()) safe = "property";
            Path target = dir.resolve(safe + "-" + System.currentTimeMillis() + ext);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException | RuntimeException ex) {
            return sourcePath;
        }
    }
}

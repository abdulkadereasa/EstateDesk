package project;

import java.nio.file.*;
import java.sql.*;

/** Central SQLite connection and schema management for EstateDesk. */
public final class DatabaseManager {
    private static final String APP_DIR = ".real-estate-manager";
    private static final String DB_FILE = "estatedesk.db";
    private static boolean initialized;
    private DatabaseManager() {}

    public static Path getDatabaseFile() {
        return Paths.get(System.getProperty("user.home", "."), APP_DIR, DB_FILE);
    }

    public static synchronized Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            Path db = getDatabaseFile();
            Files.createDirectories(db.getParent());
            Connection c = DriverManager.getConnection("jdbc:sqlite:" + db.toAbsolutePath());
            try (Statement s = c.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
                s.execute("PRAGMA journal_mode = WAL");
            }
            if (!initialized) { createSchema(c); initialized = true; }
            return c;
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver is missing. Run build.sh/build-windows.bat to install dependencies.", e);
        } catch (java.io.IOException e) {
            throw new SQLException("Could not create EstateDesk data directory", e);
        }
    }

    private static void createSchema(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS app_meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS properties (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, property_key TEXT NOT NULL UNIQUE, type TEXT NOT NULL, name TEXT NOT NULL, " +
                "size REAL NOT NULL, price REAL NOT NULL, rent INTEGER NOT NULL, interested INTEGER NOT NULL, max_interested INTEGER NOT NULL, " +
                "years_since_last_sale INTEGER NOT NULL, on_market INTEGER NOT NULL, address TEXT, description TEXT, image_path TEXT, " +
                "bedrooms INTEGER, bathrooms INTEGER, floors INTEGER, living_rooms INTEGER, kitchens INTEGER, " +
                "has_farmhouse INTEGER, barns INTEGER, rooms INTEGER, face_length REAL)");
            s.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE COLLATE NOCASE, password_hash TEXT, password_salt TEXT, is_admin INTEGER NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS favorites (" +
                "user_id INTEGER NOT NULL, property_key TEXT NOT NULL, PRIMARY KEY(user_id, property_key), " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
            s.execute("CREATE TABLE IF NOT EXISTS interests (" +
                "user_id INTEGER NOT NULL, property_key TEXT NOT NULL, PRIMARY KEY(user_id, property_key), " +
                "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
            s.execute("CREATE TABLE IF NOT EXISTS inquiries (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL, property_key TEXT NOT NULL, property_name TEXT NOT NULL, " +
                "full_name TEXT NOT NULL, email TEXT, phone TEXT, message TEXT, created_at TEXT NOT NULL)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_properties_type ON properties(type)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_properties_price ON properties(price)");
            s.execute("CREATE INDEX IF NOT EXISTS idx_inquiries_username ON inquiries(username)");
        }
    }

    public static boolean isEmpty() {
        try (Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT (SELECT COUNT(*) FROM properties)+(SELECT COUNT(*) FROM users)+(SELECT COUNT(*) FROM inquiries)")) {
            return r.next() && r.getInt(1)==0;
        } catch (SQLException e) { throw new RuntimeException("Could not inspect database", e); }
    }

    public static boolean hasMeta(String key) {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT 1 FROM app_meta WHERE key=?")) {
            p.setString(1, key);
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read application metadata", e);
        }
    }

    public static void setMeta(String key, String value) {
        String sql = "INSERT INTO app_meta(key,value) VALUES(?,?) " +
                     "ON CONFLICT(key) DO UPDATE SET value=excluded.value";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, key);
            p.setString(2, value);
            p.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not write application metadata", e);
        }
    }

}

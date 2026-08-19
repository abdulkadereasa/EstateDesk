package project;

import java.sql.*;
import java.util.*;

public final class UserStorage {

    private UserStorage() {}

    public static List<UserAccount> load() {
        LegacyDataMigration.migrateIfNeeded();

        List<UserAccount> users = new ArrayList<>();

        try (
            Connection connection = DatabaseManager.connect();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(
                "SELECT * FROM users ORDER BY id"
            )
        ) {

            while (result.next()) {
                UserAccount user = UserAccount.fromStoredCredentials(
                    result.getString("username"),
                    result.getString("password_hash"),
                    result.getString("password_salt"),
                    result.getInt("is_admin") != 0
                );

                loadSet(connection, user, "favorites", true);
                loadSet(connection, user, "interests", false);

                users.add(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not load users", e);
        }

        // EstateDesk must always have at least one administrator.
        boolean hasAdmin = false;

        for (UserAccount user : users) {
            if (user.isAdmin() && user.hasUsableCredentials()) {
                hasAdmin = true;
                break;
            }
        }

        if (!hasAdmin) {
            UserAccount admin =
                new UserAccount("admin", "admin123", true);

            saveAccount(admin);
            users.add(admin);
        }

        return users;
    }

    private static void loadSet(
        Connection connection,
        UserAccount user,
        String table,
        boolean favorite
    ) throws SQLException {

        String sql =
            "SELECT property_key FROM " + table +
            " f JOIN users u ON u.id = f.user_id " +
            "WHERE u.username = ?";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    String key = result.getString("property_key");

                    if (favorite) {
                        user.setFavorite(key, true);
                    } else {
                        user.setInterested(key, true);
                    }
                }
            }
        }
    }

    public static void saveAccount(UserAccount account) {

        List<UserAccount> users = loadWithoutDefault();

        users.removeIf(user ->
            user.getUsername().equalsIgnoreCase(
                account.getUsername()
            )
        );

        users.add(account);

        save(users);
    }

    private static List<UserAccount> loadWithoutDefault() {

        List<UserAccount> users = new ArrayList<>();

        try (
            Connection connection = DatabaseManager.connect();
            Statement statement = connection.createStatement();
            ResultSet result =
                statement.executeQuery("SELECT * FROM users")
        ) {

            while (result.next()) {

                UserAccount user =
                    UserAccount.fromStoredCredentials(
                        result.getString("username"),
                        result.getString("password_hash"),
                        result.getString("password_salt"),
                        result.getInt("is_admin") != 0
                    );

                loadSet(
                    connection,
                    user,
                    "favorites",
                    true
                );

                loadSet(
                    connection,
                    user,
                    "interests",
                    false
                );

                users.add(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not load users",
                e
            );
        }

        return users;
    }

    public static void save(List<UserAccount> users) {

        try (Connection connection =
                 DatabaseManager.connect()) {

            connection.setAutoCommit(false);

            try {
                try (Statement statement =
                         connection.createStatement()) {

                    statement.executeUpdate(
                        "DELETE FROM favorites"
                    );

                    statement.executeUpdate(
                        "DELETE FROM interests"
                    );

                    statement.executeUpdate(
                        "DELETE FROM users"
                    );
                }

                String sql =
                    "INSERT INTO users " +
                    "(username, password_hash, password_salt, is_admin) " +
                    "VALUES (?, ?, ?, ?)";

                try (PreparedStatement statement =
                         connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                         )) {

                    for (UserAccount user : users) {

                        statement.setString(
                            1,
                            user.getUsername()
                        );

                        statement.setString(
                            2,
                            user.getPasswordHash()
                        );

                        statement.setString(
                            3,
                            user.getPasswordSalt()
                        );

                        statement.setInt(
                            4,
                            user.isAdmin() ? 1 : 0
                        );

                        statement.executeUpdate();

                        long userId;

                        try (ResultSet keys =
                                 statement.getGeneratedKeys()) {

                            if (!keys.next()) {
                                throw new SQLException(
                                    "Could not obtain user ID."
                                );
                            }

                            userId = keys.getLong(1);
                        }

                        saveKeys(
                            connection,
                            userId,
                            "favorites",
                            user.getFavoriteProperties()
                        );

                        saveKeys(
                            connection,
                            userId,
                            "interests",
                            user.getInterestedProperties()
                        );
                    }
                }

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not save users",
                e
            );
        }
    }

    private static void saveKeys(
        Connection connection,
        long userId,
        String table,
        Set<String> keys
    ) throws SQLException {

        String sql =
            "INSERT INTO " + table +
            "(user_id, property_key) VALUES (?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            for (String key : keys) {

                statement.setLong(1, userId);
                statement.setString(2, key);

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }
}
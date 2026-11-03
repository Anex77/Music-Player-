package com.musicplayer.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseMigrator {

    private static final String MIGRATION_KEY = "001_auth_history_song_ids";
    private static final String PUBLIC_PLAYLISTS_MIGRATION_KEY = "002_public_playlists";

    private DatabaseMigrator() {
    }

    public static void migrate() throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            if (!isMigrationApplied(connection)) {
                addColumnIfMissing(connection, "users", "full_name",
                        "ALTER TABLE users ADD COLUMN full_name VARCHAR(100) NOT NULL DEFAULT ''");
                addColumnIfMissing(connection, "users", "password_hash",
                        "ALTER TABLE users ADD COLUMN password_hash VARCHAR(100) NULL");
                addColumnIfMissing(connection, "users", "role",
                        "ALTER TABLE users ADD COLUMN role VARCHAR(16) NOT NULL DEFAULT 'USER'");
                addColumnIfMissing(connection, "users", "password_change_required",
                        "ALTER TABLE users ADD COLUMN password_change_required "
                                + "BOOLEAN NOT NULL DEFAULT TRUE");

                try (Statement statement = connection.createStatement()) {
                    statement.execute("""
                            CREATE TABLE IF NOT EXISTS recently_played (
                                history_id BIGINT NOT NULL AUTO_INCREMENT,
                                user_id INT NOT NULL,
                                song_id INT NOT NULL,
                                played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                PRIMARY KEY (history_id),
                                INDEX idx_recently_played_user_time (user_id, played_at),
                                CONSTRAINT fk_recently_played_user FOREIGN KEY (user_id)
                                    REFERENCES users(user_id) ON DELETE CASCADE,
                                CONSTRAINT fk_recently_played_song FOREIGN KEY (song_id)
                                    REFERENCES songs(song_id) ON DELETE CASCADE
                            ) ENGINE=InnoDB
                            """);
                    statement.execute("""
                            CREATE TABLE IF NOT EXISTS app_schema_migrations (
                                migration_key VARCHAR(100) NOT NULL PRIMARY KEY,
                                applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                            ) ENGINE=InnoDB
                            """);
                }

                ensureSongIdAutoIncrement(connection);
                ensureRoleConstraint(connection);
                recordMigration(connection);
            }

            if (!isMigrationApplied(connection, PUBLIC_PLAYLISTS_MIGRATION_KEY)) {
                addColumnIfMissing(connection, "playlists", "playlist_type",
                        "ALTER TABLE playlists ADD COLUMN playlist_type "
                                + "VARCHAR(16) NOT NULL DEFAULT 'PRIVATE'");
                addColumnIfMissing(connection, "playlists", "system_key",
                        "ALTER TABLE playlists ADD COLUMN system_key VARCHAR(50) NULL");
                makePlaylistOwnerNullable(connection);
                ensureSystemPlaylistIndex(connection);
                ensurePlaylistVisibilityConstraint(connection);
                recordMigration(connection, PUBLIC_PLAYLISTS_MIGRATION_KEY);
            }

            SongSeeder.seedIfMissing();
            PublicPlaylistSeeder.seedIfMissing();
            bootstrapAdminIfConfigured(connection);
        }
    }

    private static boolean isMigrationApplied(Connection connection) throws SQLException {
        return isMigrationApplied(connection, MIGRATION_KEY);
    }

    private static boolean isMigrationApplied(Connection connection, String migrationKey) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet tables = metadata.getTables(connection.getCatalog(), null,
                "app_schema_migrations", new String[]{"TABLE"})) {
            if (!tables.next()) {
                return false;
            }
        }
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT 1 FROM app_schema_migrations WHERE migration_key = ?")) {
            query.setString(1, migrationKey);
            try (ResultSet result = query.executeQuery()) {
                return result.next();
            }
        }
    }

    private static void addColumnIfMissing(Connection connection, String table, String column,
                                           String sql) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, table, column)) {
            if (!columns.next()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static void ensureSongIdAutoIncrement(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "songs", "song_id")) {
            if (!columns.next()) {
                throw new SQLException("Required songs.song_id column is missing.");
            }
            if ("YES".equalsIgnoreCase(columns.getString("IS_AUTOINCREMENT"))) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            SQLException failure = null;
            try {
                statement.execute("ALTER TABLE songs MODIFY song_id INT NOT NULL AUTO_INCREMENT");
            } catch (SQLException exception) {
                failure = exception;
            }
            try {
                statement.execute("SET FOREIGN_KEY_CHECKS = 1");
            } catch (SQLException exception) {
                if (failure == null) {
                    failure = exception;
                } else {
                    failure.addSuppressed(exception);
                }
            }
            if (failure != null) {
                throw failure;
            }
        }
    }

    private static void ensureRoleConstraint(Connection connection) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.TABLE_CONSTRAINTS "
                + "WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                + "AND CONSTRAINT_NAME = 'chk_users_role'";
        try (PreparedStatement query = connection.prepareStatement(sql);
             ResultSet result = query.executeQuery()) {
            if (result.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE users ADD CONSTRAINT chk_users_role "
                    + "CHECK (role IN ('ADMIN', 'USER'))");
        }
    }

    private static void recordMigration(Connection connection) throws SQLException {
        recordMigration(connection, MIGRATION_KEY);
    }

    private static void recordMigration(Connection connection, String migrationKey) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT IGNORE INTO app_schema_migrations (migration_key) VALUES (?)")) {
            statement.setString(1, migrationKey);
            statement.executeUpdate();
        }
    }

    private static void makePlaylistOwnerNullable(Connection connection) throws SQLException {
        String columnType = null;
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT COLUMN_TYPE, IS_NULLABLE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'playlists' "
                        + "AND COLUMN_NAME = 'user_id'");
             ResultSet result = query.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("Required playlists.user_id column is missing.");
            }
            if ("YES".equalsIgnoreCase(result.getString("IS_NULLABLE"))) {
                return;
            }
            columnType = result.getString("COLUMN_TYPE");
        }
        if (columnType == null || !columnType.matches("[A-Za-z0-9(), ]+")) {
            throw new SQLException("Could not safely determine the playlists.user_id column type.");
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE playlists MODIFY COLUMN user_id " + columnType + " NULL");
        }
    }

    private static void ensureSystemPlaylistIndex(Connection connection) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND TABLE_NAME = 'playlists' AND INDEX_NAME = 'uq_playlists_system_key'");
             ResultSet result = query.executeQuery()) {
            if (result.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE UNIQUE INDEX uq_playlists_system_key ON playlists (system_key)");
        }
    }

    private static void ensurePlaylistVisibilityConstraint(Connection connection) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT 1 FROM information_schema.TABLE_CONSTRAINTS "
                        + "WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'playlists' "
                        + "AND CONSTRAINT_NAME = 'chk_playlists_visibility_owner'");
             ResultSet result = query.executeQuery()) {
            if (result.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE playlists ADD CONSTRAINT chk_playlists_visibility_owner "
                    + "CHECK ((playlist_type = 'PRIVATE' AND user_id IS NOT NULL AND system_key IS NULL) "
                    + "OR (playlist_type = 'PUBLIC' AND user_id IS NULL AND system_key IS NOT NULL))");
        }
    }

    private static void bootstrapAdminIfConfigured(Connection connection) throws SQLException {
        String initialPassword = EnvironmentConfig.get("MUSIC_BOOTSTRAP_ADMIN_PASSWORD");
        if (initialPassword == null || initialPassword.isBlank()) {
            return;
        }
        if (initialPassword.length() < 8) {
            throw new SQLException("The initial administrator password must contain at least 8 characters.");
        }
        String username = EnvironmentConfig.get("MUSIC_BOOTSTRAP_ADMIN_USERNAME");
        username = username == null || username.isBlank() ? "admin" : username.trim();
        String email = EnvironmentConfig.get("MUSIC_BOOTSTRAP_ADMIN_EMAIL");
        if (email == null || email.isBlank()) {
            throw new SQLException("Set MUSIC_BOOTSTRAP_ADMIN_EMAIL to initialize the first administrator.");
        }

        try (PreparedStatement query = connection.prepareStatement(
                "SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1");
             ResultSet resultSet = query.executeQuery()) {
            if (resultSet.next()) {
                return;
            }
        }
        try (PreparedStatement collision = connection.prepareStatement(
                "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1")) {
            collision.setString(1, username);
            collision.setString(2, email.trim());
            try (ResultSet result = collision.executeQuery()) {
                if (result.next()) {
                    throw new SQLException("Administrator bootstrap username or email is already in use.");
                }
            }
        }

        String passwordHash = org.mindrot.jbcrypt.BCrypt.hashpw(
                initialPassword, org.mindrot.jbcrypt.BCrypt.gensalt(12));
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO users (full_name, username, email, password_hash, role, "
                        + "password_change_required) VALUES (?, ?, ?, ?, 'ADMIN', TRUE)")) {
            insert.setString(1, "Administrator");
            insert.setString(2, username);
            insert.setString(3, email.trim().toLowerCase(java.util.Locale.ROOT));
            insert.setString(4, passwordHash);
            insert.executeUpdate();
        }
    }
}

package com.musicplayer.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/music_player_db";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("MUSIC_DB_URL", DEFAULT_URL);
        String user = requiredSetting("MUSIC_DB_USER");
        String password = requiredSetting("MUSIC_DB_PASSWORD");
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String name, String fallback) throws SQLException {
        String value = EnvironmentConfig.get(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String requiredSetting(String name) throws SQLException {
        String value = EnvironmentConfig.get(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Required setting " + name + " is missing from the environment and .env file.");
        }
        return value;
    }
}

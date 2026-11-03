package com.musicplayer.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class PublicPlaylistSeeder {

    private record Definition(String key, String name, List<String> songTitles) {
    }

    private static final List<Definition> PLAYLISTS = List.of(
            new Definition("daily-mix", "Daily Mix", List.of(
                    "Believer", "Blinding Lights", "Levitating", "Shape of You", "As It Was",
                    "Counting Stars", "Sugar", "Don't Start Now", "Starboy", "Memories")),
            new Definition("focus-mode", "Focus Mode", List.of(
                    "Yellow", "Viva la Vida", "Perfect", "Love Yourself", "Demons",
                    "Apologize", "Memories", "Circles", "Watermelon Sugar", "Riptide")),
            new Definition("chill-hits", "Chill Hits", List.of(
                    "Demons", "Save Your Tears", "Perfect", "Love Yourself", "Yellow",
                    "Circles", "As It Was", "Watermelon Sugar",
                    "Somebody That I Used to Know", "Riptide")),
            new Definition("workout-boost", "Workout Boost", List.of(
                    "Believer", "Thunder", "Whatever It Takes", "I Ain't Worried",
                    "Can't Feel My Face", "Don't Start Now", "Seven Nation Army",
                    "Mr. Brightside", "Shake It Off", "Locked Out of Heaven")),
            new Definition("late-night-vibes", "Late Night Vibes", List.of(
                    "505", "The Hills", "Circles", "Save Your Tears", "Do I Wanna Know?",
                    "Anti-Hero", "Stressed Out", "bad guy", "Seven Nation Army", "Demons"))
    );

    private PublicPlaylistSeeder() {
    }

    static void seedIfMissing() throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<String, Integer> songIds = loadSongIds(connection);
                for (Definition definition : PLAYLISTS) {
                    int playlistId = getOrCreatePlaylist(connection, definition);
                    addSeedSongs(connection, playlistId, definition, songIds);
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private static Map<String, Integer> loadSongIds(Connection connection) throws SQLException {
        Map<String, Integer> ids = new LinkedHashMap<>();
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT song_id, song_name FROM songs");
             ResultSet rows = query.executeQuery()) {
            while (rows.next()) {
                ids.put(rows.getString("song_name").toLowerCase(java.util.Locale.ROOT),
                        rows.getInt("song_id"));
            }
        }
        return ids;
    }

    private static int getOrCreatePlaylist(Connection connection, Definition definition) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT playlist_id FROM playlists "
                        + "WHERE system_key = ? AND playlist_type = 'PUBLIC' AND user_id IS NULL FOR UPDATE")) {
            query.setString(1, definition.key());
            try (ResultSet result = query.executeQuery()) {
                if (result.next()) {
                    return result.getInt("playlist_id");
                }
            }
        }
        String insert = "INSERT INTO playlists (user_id, playlist_name, playlist_type, system_key) "
                + "VALUES (NULL, ?, 'PUBLIC', ?)";
        try (PreparedStatement statement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, definition.name());
            statement.setString(2, definition.key());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Could not create system playlist " + definition.name() + ".");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Database did not return a system playlist ID.");
                }
                return keys.getInt(1);
            }
        }
    }

    private static void addSeedSongs(Connection connection, int playlistId, Definition definition,
                                     Map<String, Integer> songIds) throws SQLException {
        String insert = "INSERT INTO playlist_songs (playlist_id, song_id) "
                + "SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM playlist_songs "
                + "WHERE playlist_id = ? AND song_id = ?)";
        try (PreparedStatement statement = connection.prepareStatement(insert)) {
            for (String title : definition.songTitles()) {
                Integer songId = songIds.get(title.toLowerCase(java.util.Locale.ROOT));
                if (songId == null) {
                    throw new SQLException("Required public playlist song is missing: " + title);
                }
                statement.setInt(1, playlistId);
                statement.setInt(2, songId);
                statement.setInt(3, playlistId);
                statement.setInt(4, songId);
                statement.executeUpdate();
            }
        }
    }
}

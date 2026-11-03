package com.musicplayer.database;

import com.musicplayer.model.DashboardStats;
import com.musicplayer.model.Song;
import com.musicplayer.model.UserSession;
import com.musicplayer.model.UserSummary;
import com.musicplayer.model.UserRole;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public DashboardStats getStatistics(UserSession session) throws SQLException {
        requireAdminSession(session);
        String sql = "SELECT (SELECT COUNT(*) FROM songs) AS songs, "
                + "(SELECT COUNT(*) FROM users) AS users, "
                + "(SELECT COUNT(*) FROM playlists) AS playlists, "
                + "(SELECT COUNT(*) FROM liked_songs) AS likes";
        try (Connection connection = DBConnection.getConnection()) {
            requireAdmin(connection, session);
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Could not retrieve dashboard statistics.");
                }
                return new DashboardStats(result.getInt("songs"), result.getInt("users"),
                        result.getInt("playlists"), result.getInt("likes"));
            }
        }
    }

    public List<UserSummary> getUserSummaries(UserSession session) throws SQLException {
        requireAdminSession(session);
        List<UserSummary> users = new ArrayList<>();
        String sql = "SELECT user_id, full_name, username, email, role FROM users ORDER BY user_id";
        try (Connection connection = DBConnection.getConnection()) {
            requireAdmin(connection, session);
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(new UserSummary(result.getInt("user_id"), result.getString("full_name"),
                            result.getString("username"), result.getString("email"),
                            UserRole.valueOf(result.getString("role"))));
                }
            }
        }
        return users;
    }

    public boolean resetUserPassword(UserSession admin, int userId,
                                     char[] password, char[] confirmation) throws SQLException {
        requireAdminSession(admin);
        if (password == null || password.length < 8 || confirmation == null
                || !passwordsMatch(password, confirmation)) {
            throw new IllegalArgumentException("Password must be at least 8 characters and both entries must match.");
        }
        String hash = BCrypt.hashpw(new String(password), BCrypt.gensalt(12));
        try (Connection connection = DBConnection.getConnection()) {
            requireAdmin(connection, admin);
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE users SET password_hash = ?, password_change_required = TRUE WHERE user_id = ?")) {
                statement.setString(1, hash);
                statement.setInt(2, userId);
                return statement.executeUpdate() == 1;
            }
        }
    }

    public Song addSong(UserSession session, String title, String artist,
                        String album, String duration) throws SQLException {
        requireAdminSession(session);
        validateSong(title, artist, album, duration);
        String sql = "INSERT INTO songs (song_name, artist_name, album, duration) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql,
                     java.sql.Statement.RETURN_GENERATED_KEYS)) {
            requireAdmin(connection, session);
            statement.setString(1, title.trim());
            statement.setString(2, artist.trim());
            statement.setString(3, album.trim());
            statement.setString(4, duration.trim());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Song was not inserted.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Database did not return the generated song ID.");
                }
                return new Song(keys.getInt(1), title.trim(), artist.trim(), album.trim(), duration.trim());
            }
        }
    }

    public boolean updateSong(UserSession session, Song song) throws SQLException {
        requireAdminSession(session);
        validateSong(song.getSongName(), song.getArtistName(), song.getAlbumName(), song.getDuration());
        String sql = "UPDATE songs SET song_name = ?, artist_name = ?, album = ?, duration = ? WHERE song_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            requireAdmin(connection, session);
            statement.setString(1, song.getSongName().trim());
            statement.setString(2, song.getArtistName().trim());
            statement.setString(3, song.getAlbumName().trim());
            statement.setString(4, song.getDuration().trim());
            statement.setInt(5, song.getSongId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteSong(UserSession session, int songId) throws SQLException {
        requireAdminSession(session);
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                requireAdmin(connection, session);
                deleteRelated(connection, "DELETE FROM playlist_songs WHERE song_id = ?", songId);
                deleteRelated(connection, "DELETE FROM liked_songs WHERE song_id = ?", songId);
                deleteRelated(connection, "DELETE FROM recently_played WHERE song_id = ?", songId);
                try (PreparedStatement deleteSong = connection.prepareStatement(
                        "DELETE FROM songs WHERE song_id = ?")) {
                    deleteSong.setInt(1, songId);
                    boolean deleted = deleteSong.executeUpdate() == 1;
                    if (!deleted) {
                        connection.rollback();
                        return false;
                    }
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void requireAdmin(Connection connection, UserSession session) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT role FROM users WHERE user_id = ?")) {
            statement.setInt(1, session.userId());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !"ADMIN".equals(result.getString("role"))) {
                    throw new SecurityException("Administrator access is required.");
                }
            }
        }
    }

    private void requireAdminSession(UserSession session) {
        if (session == null || !session.isAdmin()) {
            throw new SecurityException("Administrator access is required.");
        }
    }

    private void deleteRelated(Connection connection, String sql, int songId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, songId);
            statement.executeUpdate();
        }
    }

    private void validateSong(String title, String artist, String album, String duration) {
        if (title == null || title.isBlank() || title.trim().length() > 100
                || artist == null || artist.isBlank() || artist.trim().length() > 100
                || album == null || album.trim().length() > 100) {
            throw new IllegalArgumentException("Song title, artist, and album must be valid (up to 100 characters).");
        }
        if (duration == null || !duration.trim().matches("\\d{1,2}:([0-5]\\d)")) {
            throw new IllegalArgumentException("Duration must use m:ss format, for example 3:24.");
        }
    }

    private boolean passwordsMatch(char[] password, char[] confirmation) {
        if (password == null || confirmation == null) {
            return false;
        }
        byte[] first = new String(password).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] second = new String(confirmation).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try {
            return java.security.MessageDigest.isEqual(first, second);
        } finally {
            java.util.Arrays.fill(first, (byte) 0);
            java.util.Arrays.fill(second, (byte) 0);
        }
    }
}

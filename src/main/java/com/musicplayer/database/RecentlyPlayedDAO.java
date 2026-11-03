package com.musicplayer.database;

import com.musicplayer.model.RecentlyPlayedEntry;
import com.musicplayer.model.Song;
import com.musicplayer.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class RecentlyPlayedDAO {

    public RecentlyPlayedEntry record(UserSession session, Song song) throws SQLException {
        requireSession(session);
        String sql = "INSERT INTO recently_played (user_id, song_id) VALUES (?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, session.userId());
            statement.setInt(2, song.getSongId());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Recently played history was not saved.");
            }
            long historyId;
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Database did not return the history record ID.");
                }
                historyId = keys.getLong(1);
            }
            try (PreparedStatement query = connection.prepareStatement(
                    "SELECT played_at FROM recently_played WHERE history_id = ? AND user_id = ?")) {
                query.setLong(1, historyId);
                query.setInt(2, session.userId());
                try (ResultSet result = query.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Saved history record could not be reloaded.");
                    }
                    Timestamp playedAt = result.getTimestamp("played_at");
                    return new RecentlyPlayedEntry(song, playedAt.toLocalDateTime());
                }
            }
        }
    }

    public List<Song> getRecentSongs(UserSession session, int limit) throws SQLException {
        List<RecentlyPlayedEntry> entries = getRecentEntries(session, limit);
        List<Song> songs = new ArrayList<>(entries.size());
        entries.forEach(entry -> songs.add(entry.song()));
        return songs;
    }

    public List<RecentlyPlayedEntry> getRecentEntries(UserSession session, int limit) throws SQLException {
        requireSession(session);
        if (limit < 1 || limit > 1000) {
            throw new IllegalArgumentException("Recent history limit must be between 1 and 1000.");
        }
        String sql = "SELECT s.song_id, s.song_name, s.artist_name, s.album, s.duration, rp.played_at "
                + "FROM recently_played rp JOIN songs s ON s.song_id = rp.song_id "
                + "WHERE rp.user_id = ? ORDER BY rp.played_at DESC, rp.history_id DESC LIMIT ?";
        List<RecentlyPlayedEntry> entries = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, session.userId());
            statement.setInt(2, limit);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Song song = new Song(result.getInt("song_id"), result.getString("song_name"),
                            result.getString("artist_name"), result.getString("album"),
                            result.getString("duration"));
                    entries.add(new RecentlyPlayedEntry(song,
                            result.getTimestamp("played_at").toLocalDateTime()));
                }
            }
        }
        return entries;
    }

    private void requireSession(UserSession session) {
        if (session == null) {
            throw new SecurityException("A signed-in user is required.");
        }
    }
}

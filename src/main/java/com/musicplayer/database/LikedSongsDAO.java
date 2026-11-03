package com.musicplayer.database;

import com.musicplayer.model.Song;
import com.musicplayer.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LikedSongsDAO {

    public List<Song> getLikedSongs(UserSession session) throws SQLException {
        requireSession(session);
        int userId = session.userId();
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT s.song_id, s.song_name, s.artist_name, s.album, s.duration "
                + "FROM songs s JOIN liked_songs ls ON ls.song_id = s.song_id "
                + "WHERE ls.user_id = ? ORDER BY s.song_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    songs.add(new Song(
                            resultSet.getInt("song_id"),
                            resultSet.getString("song_name"),
                            resultSet.getString("artist_name"),
                            resultSet.getString("album"),
                            resultSet.getString("duration")
                    ));
                }
            }
        }

        return songs;
    }

    public boolean addLikedSong(UserSession session, int songId) {
        requireSession(session);
        int userId = session.userId();
        String sql = "INSERT INTO liked_songs (user_id, song_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, songId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            System.out.println("Failed to save liked song.");
            return false;
        }
    }

    public boolean removeLikedSong(UserSession session, int songId) {
        requireSession(session);
        int userId = session.userId();
        String sql = "DELETE FROM liked_songs WHERE user_id = ? AND song_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, songId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            System.out.println("Failed to remove liked song.");
            exception.printStackTrace();
            return false;
        }
    }

    private void requireSession(UserSession session) {
        if (session == null) {
            throw new SecurityException("A signed-in user is required.");
        }
    }
}
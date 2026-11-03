package com.musicplayer.database;

import com.musicplayer.model.PlaylistRecord;
import com.musicplayer.model.PlaylistAddResult;
import com.musicplayer.model.Song;
import com.musicplayer.model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PlaylistDAO {

    public List<PlaylistRecord> getPlaylistsForUser(UserSession session) throws SQLException {
        requireSession(session);
        int userId = session.userId();
        List<PlaylistRecord> playlists = new ArrayList<>();
        String sql = "SELECT playlist_id, playlist_name FROM playlists "
                + "WHERE user_id = ? AND playlist_type = 'PRIVATE' ORDER BY playlist_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(new PlaylistRecord(
                            resultSet.getInt("playlist_id"),
                            resultSet.getString("playlist_name")
                    ));
                }
            }
        }

        return playlists;
    }

    public List<PlaylistRecord> getPublicPlaylists() throws SQLException {
        List<PlaylistRecord> playlists = new ArrayList<>();
        String sql = "SELECT playlist_id, playlist_name FROM playlists "
                + "WHERE playlist_type = 'PUBLIC' AND user_id IS NULL ORDER BY playlist_name";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                playlists.add(new PlaylistRecord(resultSet.getInt("playlist_id"),
                        resultSet.getString("playlist_name"), true));
            }
        }
        return playlists;
    }

    public static void seedPublicPlaylists() throws SQLException {
        PublicPlaylistSeeder.seedIfMissing();
    }

    public Map<Integer, Integer> getPlaylistSongCounts(UserSession session) throws SQLException {
        requireSession(session);
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT p.playlist_id, COUNT(ps.song_id) AS song_count "
                + "FROM playlists p LEFT JOIN playlist_songs ps ON ps.playlist_id = p.playlist_id "
                + "WHERE p.user_id = ? AND p.playlist_type = 'PRIVATE' "
                + "GROUP BY p.playlist_id ORDER BY p.playlist_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, session.userId());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    counts.put(resultSet.getInt("playlist_id"), resultSet.getInt("song_count"));
                }
            }
        }
        return counts;
    }

    public Map<Integer, Integer> getPublicPlaylistSongCounts() throws SQLException {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        String sql = "SELECT p.playlist_id, COUNT(ps.song_id) AS song_count "
                + "FROM playlists p LEFT JOIN playlist_songs ps ON ps.playlist_id = p.playlist_id "
                + "WHERE p.playlist_type = 'PUBLIC' AND p.user_id IS NULL "
                + "GROUP BY p.playlist_id ORDER BY p.playlist_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                counts.put(resultSet.getInt("playlist_id"), resultSet.getInt("song_count"));
            }
        }
        return counts;
    }

    public Map<Integer, Song> getPlaylistCoverSongs(UserSession session) throws SQLException {
        requireSession(session);
        Map<Integer, Song> covers = new LinkedHashMap<>();
        String sql = "SELECT p.playlist_id, s.song_id, s.song_name, s.artist_name, s.album, s.duration "
                + "FROM playlists p JOIN playlist_songs ps ON ps.playlist_id = p.playlist_id "
                + "JOIN songs s ON s.song_id = ps.song_id "
                + "WHERE p.user_id = ? AND p.playlist_type = 'PRIVATE' AND ps.song_id = "
                + "(SELECT MIN(ps2.song_id) FROM playlist_songs ps2 "
                + "WHERE ps2.playlist_id = p.playlist_id) ORDER BY p.playlist_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, session.userId());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    covers.put(resultSet.getInt("playlist_id"), new Song(
                            resultSet.getInt("song_id"),
                            resultSet.getString("song_name"),
                            resultSet.getString("artist_name"),
                            resultSet.getString("album"),
                            resultSet.getString("duration")));
                }
            }
        }
        return covers;
    }

    public PlaylistRecord createPlaylist(UserSession session, String playlistName) {
        requireSession(session);
        int userId = session.userId();
        String sql = "INSERT INTO playlists (user_id, playlist_name) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, playlistName.trim());

            if (statement.executeUpdate() == 0) {
                return null;
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next()
                        ? new PlaylistRecord(keys.getInt(1), playlistName.trim())
                        : null;
            }
        } catch (Exception exception) {
            System.out.println("Failed to create playlist.");
            exception.printStackTrace();
            return null;
        }
    }

    public List<Song> getSongs(UserSession session, int playlistId) throws SQLException {
        requireSession(session);
        int userId = session.userId();
        List<Song> songs = new ArrayList<>();
        String sql = "SELECT s.song_id, s.song_name, s.artist_name, s.album, s.duration "
                + "FROM songs s JOIN playlist_songs ps ON ps.song_id = s.song_id "
                + "JOIN playlists p ON p.playlist_id = ps.playlist_id "
                + "WHERE ps.playlist_id = ? AND ((p.user_id = ? AND p.playlist_type = 'PRIVATE') "
                + "OR (p.user_id IS NULL AND p.playlist_type = 'PUBLIC')) ORDER BY ps.song_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlistId);
            statement.setInt(2, userId);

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

    public boolean addSong(UserSession session, int playlistId, int songId) {
        requireSession(session);
        int userId = session.userId();
        String sql = "INSERT IGNORE INTO playlist_songs (playlist_id, song_id) "
                + "SELECT p.playlist_id, ? FROM playlists p WHERE p.playlist_id = ? "
                + "AND p.user_id = ? AND p.playlist_type = 'PRIVATE' "
                + "AND EXISTS (SELECT 1 FROM songs WHERE song_id = ?) "
                + "AND NOT EXISTS (SELECT 1 FROM playlist_songs ps "
                + "WHERE ps.playlist_id = p.playlist_id AND ps.song_id = ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, songId);
            statement.setInt(2, playlistId);
            statement.setInt(3, userId);
            statement.setInt(4, songId);
            statement.setInt(5, songId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            System.out.println("Failed to add song to playlist.");
            return false;
        }
    }

    public PlaylistAddResult addSongsToPlaylist(UserSession session, int playlistId,
                                                 List<Song> songs) throws SQLException {
        requireSession(session);
        if (songs == null) {
            throw new IllegalArgumentException("Song list is required.");
        }
        int inserted = 0;
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ownerStatement = connection.prepareStatement(
                    "SELECT 1 FROM playlists WHERE playlist_id = ? AND user_id = ? "
                            + "AND playlist_type = 'PRIVATE' FOR UPDATE");
                 PreparedStatement songCheck = connection.prepareStatement(
                         "SELECT 1 FROM songs WHERE song_id = ?");
                 PreparedStatement insert = connection.prepareStatement(
                         "INSERT IGNORE INTO playlist_songs (playlist_id, song_id) "
                                 + "SELECT ?, ? WHERE EXISTS (SELECT 1 FROM songs WHERE song_id = ?) "
                                 + "AND NOT EXISTS (SELECT 1 FROM playlist_songs "
                                 + "WHERE playlist_id = ? AND song_id = ?)")) {
                ownerStatement.setInt(1, playlistId);
                ownerStatement.setInt(2, session.userId());
                try (ResultSet owner = ownerStatement.executeQuery()) {
                    if (!owner.next()) {
                        throw new SecurityException("Only your own custom playlists can be changed.");
                    }
                }
                for (Song song : songs) {
                    songCheck.setInt(1, song.getSongId());
                    try (ResultSet exists = songCheck.executeQuery()) {
                        if (!exists.next()) {
                            throw new SQLException("Song " + song.getSongId() + " no longer exists.");
                        }
                    }
                    insert.setInt(1, playlistId);
                    insert.setInt(2, song.getSongId());
                    insert.setInt(3, song.getSongId());
                    insert.setInt(4, playlistId);
                    insert.setInt(5, song.getSongId());
                    inserted += insert.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
        return new PlaylistAddResult(inserted, songs.size() - inserted);
    }

    public boolean removeSong(UserSession session, int playlistId, int songId) {
        requireSession(session);
        int userId = session.userId();
        String sql = "DELETE ps FROM playlist_songs ps JOIN playlists p "
                + "ON p.playlist_id = ps.playlist_id "
                + "WHERE ps.playlist_id = ? AND ps.song_id = ? AND p.user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, playlistId);
            statement.setInt(2, songId);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            System.out.println("Failed to remove song from playlist.");
            exception.printStackTrace();
            return false;
        }
    }

    public boolean replaceSongs(UserSession session, int playlistId, List<Song> songs) {
        requireSession(session);
        int userId = session.userId();
        String deleteSql = "DELETE FROM playlist_songs WHERE playlist_id = ?";
        String insertSql = "INSERT INTO playlist_songs (playlist_id, song_id) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement ownerStatement = connection.prepareStatement(
                    "SELECT 1 FROM playlists WHERE playlist_id = ? AND user_id = ? FOR UPDATE");
                 PreparedStatement deleteStatement = connection.prepareStatement(deleteSql);
                 PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                ownerStatement.setInt(1, playlistId);
                ownerStatement.setInt(2, userId);
                try (ResultSet owner = ownerStatement.executeQuery()) {
                    if (!owner.next()) {
                        connection.rollback();
                        return false;
                    }
                }
                deleteStatement.setInt(1, playlistId);
                deleteStatement.executeUpdate();

                for (Song song : songs) {
                    insertStatement.setInt(1, playlistId);
                    insertStatement.setInt(2, song.getSongId());
                    insertStatement.addBatch();
                }
                insertStatement.executeBatch();
                connection.commit();
                return true;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (Exception exception) {
            System.out.println("Failed to save playlist songs.");
            exception.printStackTrace();
            return false;
        }
    }

    public boolean deletePlaylist(UserSession session, int playlistId) {
        requireSession(session);
        int userId = session.userId();
        String checkOwnerSql = "SELECT 1 FROM playlists WHERE playlist_id = ? AND user_id = ? FOR UPDATE";
        String deleteSongsSql = "DELETE FROM playlist_songs WHERE playlist_id = ?";
        String deletePlaylistSql = "DELETE FROM playlists WHERE playlist_id = ? AND user_id = ?";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement checkOwner = connection.prepareStatement(checkOwnerSql);
                 PreparedStatement deleteSongs = connection.prepareStatement(deleteSongsSql);
                 PreparedStatement deletePlaylist = connection.prepareStatement(deletePlaylistSql)) {
                checkOwner.setInt(1, playlistId);
                checkOwner.setInt(2, userId);
                try (ResultSet ownerResult = checkOwner.executeQuery()) {
                    if (!ownerResult.next()) {
                        connection.rollback();
                        return false;
                    }
                }

                deleteSongs.setInt(1, playlistId);
                deleteSongs.executeUpdate();
                deletePlaylist.setInt(1, playlistId);
                deletePlaylist.setInt(2, userId);
                boolean deleted = deletePlaylist.executeUpdate() == 1;
                connection.commit();
                return deleted;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (Exception exception) {
            System.out.println("Failed to delete playlist.");
            exception.printStackTrace();
            return false;
        }
    }

    public boolean renamePlaylist(UserSession session, int playlistId, String playlistName) {
        requireSession(session);
        int userId = session.userId();
        if (playlistName == null || playlistName.isBlank() || playlistName.trim().length() > 100) {
            return false;
        }
        String sql = "UPDATE playlists SET playlist_name = ? WHERE playlist_id = ? AND user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playlistName.trim());
            statement.setInt(2, playlistId);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            System.out.println("Failed to rename playlist.");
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
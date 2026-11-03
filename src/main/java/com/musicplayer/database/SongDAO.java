package com.musicplayer.database;

import com.musicplayer.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongDAO {

    // Get all songs from the database
    public List<Song> getAllSongs() throws SQLException {

        List<Song> songs = new ArrayList<>();

        String sql = "SELECT song_id, song_name, artist_name, album, duration " +
                "FROM songs ORDER BY song_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                int songId = resultSet.getInt("song_id");

                String songName =
                        resultSet.getString("song_name");

                String artistName =
                        resultSet.getString("artist_name");

                String album =
                        resultSet.getString("album");

                String duration =
                        resultSet.getString("duration");


                Song song = new Song(
                        songId,
                        songName,
                        artistName,
                        album,
                        duration
                );

                songs.add(song);
            }

        }

        return songs;
    }


    // Find a song by Song ID
    public Song getSongById(int songId) throws SQLException {

        String sql =
                "SELECT song_id, song_name, artist_name, album, duration " +
                        "FROM songs WHERE song_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, songId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Song(
                            resultSet.getInt("song_id"),
                            resultSet.getString("song_name"),
                            resultSet.getString("artist_name"),
                            resultSet.getString("album"),
                            resultSet.getString("duration")
                    );
                }
            }

        }

        return null;
    }
}
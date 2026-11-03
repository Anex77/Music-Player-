package com.musicplayer.database;

import com.musicplayer.model.Song;

import java.util.List;

public class DatabaseSongTest {

    public static void main(String[] args) throws java.sql.SQLException {

        System.out.println("===== DATABASE SONG TEST =====");

        SongDAO songDAO = new SongDAO();

        List<Song> songs = songDAO.getAllSongs();

        System.out.println("\nSongs loaded from MySQL:");

        for (Song song : songs) {

            System.out.println("----------------------");
            System.out.println(song);
        }

        System.out.println("----------------------");
        System.out.println("Total songs loaded: " + songs.size());


        // Test finding a specific song
        System.out.println("\n===== FIND SONG BY ID =====");

        Song song = songDAO.getSongById(103);

        if (song != null) {

            System.out.println("Song found:");
            System.out.println(song);

        } else {

            System.out.println("Song not found.");
        }
    }
}
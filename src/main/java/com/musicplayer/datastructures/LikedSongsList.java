package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class LikedSongsList {

    private LikedSongNode head;

    public LikedSongsList() {
        head = null;
    }

    // Like a song
    public void likeSong(Song song) {

        // Check if the song is already liked
        if (isLiked(song.getSongId())) {
            System.out.println("Song is already in Liked Songs.");
            return;
        }

        LikedSongNode newNode = new LikedSongNode(song);

        // If the list is empty
        if (head == null) {
            head = newNode;
        } else {

            // Move to the last node
            LikedSongNode current = head;

            while (current.next != null) {
                current = current.next;
            }

            // Add the new song at the end
            current.next = newNode;
        }

        System.out.println(song.getSongName() + " added to Liked Songs.");
    }

    // Check if a song is already liked
    public boolean isLiked(int songId) {

        LikedSongNode current = head;

        while (current != null) {

            if (current.song.getSongId() == songId) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // Remove a song from Liked Songs
    public boolean unlikeSong(int songId) {

        if (head == null) {
            return false;
        }

        // If the first song is the one to remove
        if (head.song.getSongId() == songId) {
            head = head.next;
            return true;
        }

        LikedSongNode current = head;

        while (current.next != null) {

            if (current.next.song.getSongId() == songId) {
                current.next = current.next.next;
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // Display all liked songs
    public void displayLikedSongs() {

        if (head == null) {
            System.out.println("No liked songs.");
            return;
        }

        System.out.println("\n===== LIKED SONGS =====");

        LikedSongNode current = head;
        int number = 1;

        while (current != null) {

            System.out.println(
                    number + ". "
                            + current.song.getSongName()
                            + " - "
                            + current.song.getArtistName()
            );

            current = current.next;
            number++;
        }
    }
}
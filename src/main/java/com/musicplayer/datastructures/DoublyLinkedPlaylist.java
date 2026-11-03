package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class DoublyLinkedPlaylist {

    private PlaylistNode head;
    private PlaylistNode tail;
    private PlaylistNode current;

    public DoublyLinkedPlaylist() {
        head = null;
        tail = null;
        current = null;
    }

    // Add song to the end of the playlist
    public void addSong(Song song) {

        PlaylistNode newNode = new PlaylistNode(song);

        // If playlist is empty
        if (head == null) {
            head = newNode;
            tail = newNode;
            current = newNode;
        } else {

            // Connect new node with current tail
            tail.next = newNode;
            newNode.previous = tail;

            // Update tail
            tail = newNode;
        }

        System.out.println(song.getSongName()
                + " added to playlist.");
    }

    // Display all songs in the playlist
    public void displayPlaylist() {

        if (head == null) {
            System.out.println("Playlist is empty.");
            return;
        }

        System.out.println("\n===== PLAYLIST =====");

        PlaylistNode temp = head;
        int position = 1;

        while (temp != null) {
            System.out.println(
                    position + ". " +
                            temp.song.getSongName() +
                            " - " +
                            temp.song.getArtistName()
            );

            temp = temp.next;
            position++;
        }
    }

    // Display the currently selected song
    public void playCurrentSong() {

        if (current == null) {
            System.out.println("No song is currently selected.");
            return;
        }

        System.out.println("\n===== NOW PLAYING =====");
        System.out.println(current.song);
    }

    public Song getCurrentSong() {
        return current == null ? null : current.song;
    }

    public boolean selectSong(int songId) {
        PlaylistNode temp = head;

        while (temp != null) {
            if (temp.song.getSongId() == songId) {
                current = temp;
                return true;
            }

            temp = temp.next;
        }

        return false;
    }

    // Move to the next song
    public void playNextSong() {

        if (current == null) {
            System.out.println("Playlist is empty.");
            return;
        }

        if (current.next == null) {
            System.out.println("You are already at the last song.");
            return;
        }

        current = current.next;

        System.out.println("\nPlaying next song:");
        System.out.println(current.song);
    }

    // Move to the previous song
    public void playPreviousSong() {

        if (current == null) {
            System.out.println("Playlist is empty.");
            return;
        }

        if (current.previous == null) {
            System.out.println("You are already at the first song.");
            return;
        }

        current = current.previous;

        System.out.println("\nPlaying previous song:");
        System.out.println(current.song);
    }

    // Remove a song from the playlist using Song ID
    public boolean removeSong(int songId) {

        if (head == null) {
            System.out.println("Playlist is empty.");
            return false;
        }

        PlaylistNode temp = head;

        // Find the song
        while (temp != null &&
                temp.song.getSongId() != songId) {

            temp = temp.next;
        }

        // Song not found
        if (temp == null) {
            System.out.println("Song not found in playlist.");
            return false;
        }

        // If removing the first song
        if (temp == head) {
            head = temp.next;

            if (head != null) {
                head.previous = null;
            } else {
                tail = null;
            }
        }

        // If removing the last song
        else if (temp == tail) {
            tail = temp.previous;
            tail.next = null;
        }

        // If removing a middle song
        else {
            temp.previous.next = temp.next;
            temp.next.previous = temp.previous;
        }

        // Update current if the removed song is currently playing
        if (temp == current) {
            current = temp.next;

            if (current == null) {
                current = temp.previous;
            }
        }

        System.out.println(temp.song.getSongName()
                + " removed from playlist.");

        return true;
    }
}
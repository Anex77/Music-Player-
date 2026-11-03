package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class RecentlyPlayedStack {

    private StackNode top;

    public RecentlyPlayedStack() {
        top = null;
    }

    // Add a song to Recently Played
    public void push(Song song) {

        StackNode newNode = new StackNode(song);

        // Link new node to the current top
        newNode.next = top;

        // Make new node the top
        top = newNode;

        System.out.println(song.getSongName()
                + " added to Recently Played.");
    }

    // Remove and return the most recently played song
    public Song pop() {

        // Check if stack is empty
        if (top == null) {
            System.out.println("Recently Played stack is empty.");
            return null;
        }

        Song removedSong = top.song;

        // Move top to the next node
        top = top.next;

        return removedSong;
    }

    // Display recently played songs
    public void displayRecentlyPlayed() {

        if (top == null) {
            System.out.println("No recently played songs.");
            return;
        }

        System.out.println("\n===== RECENTLY PLAYED =====");

        StackNode temp = top;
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
}
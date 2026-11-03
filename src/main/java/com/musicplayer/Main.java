package com.musicplayer;

import com.musicplayer.database.SongDAO;
import com.musicplayer.datastructures.DoublyLinkedPlaylist;
import com.musicplayer.datastructures.LikedSongsList;
import com.musicplayer.datastructures.PlayNextQueue;
import com.musicplayer.datastructures.RecentlyPlayedStack;
import com.musicplayer.datastructures.SongBST;
import com.musicplayer.model.Song;
import com.musicplayer.services.SongLibrary;

import java.util.List;

public class Main {

    public static void main(String[] args) throws java.sql.SQLException {

        List<Song> databaseSongs = new SongDAO().getAllSongs();

        if (databaseSongs.isEmpty()) {
            System.out.println("No songs were loaded from the database.");
            return;
        }

        // Create data structures
        SongLibrary library = new SongLibrary(Math.max(10, databaseSongs.size()));
        SongBST songBST = new SongBST();
        DoublyLinkedPlaylist playlist = new DoublyLinkedPlaylist();
        PlayNextQueue playNextQueue = new PlayNextQueue();
        RecentlyPlayedStack recentlyPlayedStack = new RecentlyPlayedStack();
        LikedSongsList likedSongsList = new LikedSongsList();

        for (Song song : databaseSongs) {
            library.addSong(song);
            songBST.insert(song);
            playlist.addSong(song);
            playNextQueue.enqueue(song);
        }

        Song firstSong = databaseSongs.get(0);
        Song lastSong = databaseSongs.get(databaseSongs.size() - 1);
        Song likedSongToRemove = databaseSongs.get(Math.min(2, databaseSongs.size() - 1));


        // ===== DISPLAY SONGS =====
        library.displaySongs();

        System.out.println("\nTotal Songs: " + library.getCount());


        // ===== SEARCH BY NAME TEST =====
        System.out.println("\n===== SEARCH BY NAME TEST =====");

        library.searchByName(firstSong.getSongName());


        // ===== SEARCH BY ARTIST TEST =====
        System.out.println("\n===== SEARCH BY ARTIST TEST =====");

        library.searchByArtist(firstSong.getArtistName());


        // ===== SORT BY SONG NAME TEST =====
        System.out.println("\n===== SORT BY SONG NAME =====");

        library.sortBySongName();
        library.displaySongs();


        // ===== SORT BY ARTIST NAME TEST =====
        System.out.println("\n===== SORT BY ARTIST NAME =====");

        library.sortByArtistName();
        library.displaySongs();


        // ===== SEARCH BY ID TEST =====
        System.out.println("\n===== SEARCH BY ID TEST =====");

        Song foundSong = library.searchById(firstSong.getSongId());

        if (foundSong != null) {
            System.out.println("Song Found:");
            System.out.println(foundSong);
        } else {
            System.out.println("Song not found.");
        }


        // ===== REMOVE FROM LIBRARY TEST =====
        System.out.println("\n===== REMOVE FROM LIBRARY =====");

        if (library.removeSong(firstSong.getSongId())) {
            System.out.println("Song removed successfully!");
        } else {
            System.out.println("Song not found.");
        }


        // ===== UPDATED LIBRARY =====
        System.out.println("\n===== UPDATED LIBRARY =====");

        library.displaySongs();


        // ===== BST SEARCH TEST =====
        System.out.println("\n===== BST SEARCH TEST =====");

        Song bstFoundSong = songBST.search(firstSong.getSongId());

        if (bstFoundSong != null) {
            System.out.println("Song Found Using BST:");
            System.out.println(bstFoundSong);
        } else {
            System.out.println("Song not found in BST.");
        }


        // ===== BST TRAVERSAL TEST =====
        songBST.displayInOrder();


        // ===== PLAYLIST TEST =====
        System.out.println("\n===== PLAYLIST TEST =====");

        playlist.displayPlaylist();

        playlist.playCurrentSong();
        playlist.playNextSong();
        playlist.playNextSong();
        playlist.playPreviousSong();


        // ===== REMOVE FROM PLAYLIST =====
        System.out.println("\n===== REMOVE FROM PLAYLIST =====");

        playlist.removeSong(lastSong.getSongId());


        // ===== UPDATED PLAYLIST =====
        playlist.displayPlaylist();


        // ===== PLAY NEXT QUEUE TEST =====
        System.out.println("\n===== PLAY NEXT QUEUE TEST =====");

        playNextQueue.displayQueue();


        // ===== PLAY NEXT SONG =====
        System.out.println("\n===== PLAY NEXT SONG =====");

        Song nextSong = playNextQueue.dequeue();

        if (nextSong != null) {
            System.out.println("Now Playing:");
            System.out.println(nextSong);
        }


        // ===== UPDATED QUEUE =====
        System.out.println("\n===== UPDATED QUEUE =====");

        playNextQueue.displayQueue();


        // ===== RECENTLY PLAYED STACK TEST =====
        System.out.println("\n===== RECENTLY PLAYED TEST =====");

        for (Song song : databaseSongs) {
            recentlyPlayedStack.push(song);
        }

        recentlyPlayedStack.displayRecentlyPlayed();


        // ===== REMOVE MOST RECENT SONG =====
        System.out.println("\n===== REMOVE MOST RECENT SONG =====");

        Song removedSong = recentlyPlayedStack.pop();

        if (removedSong != null) {
            System.out.println("Removed from Recently Played:");
            System.out.println(removedSong);
        }


        // ===== UPDATED RECENTLY PLAYED =====
        System.out.println("\n===== UPDATED RECENTLY PLAYED =====");

        recentlyPlayedStack.displayRecentlyPlayed();


        // ===== LIKED SONGS TEST =====
        System.out.println("\n===== LIKED SONGS TEST =====");

        // Like songs
        likedSongsList.likeSong(firstSong);
        if (databaseSongs.size() > 1) {
            likedSongsList.likeSong(databaseSongs.get(1));
        }
        if (databaseSongs.size() > 2) {
            likedSongsList.likeSong(databaseSongs.get(2));
        }


        // Display liked songs
        likedSongsList.displayLikedSongs();


        // Test liking the same song again
        System.out.println("\n===== DUPLICATE LIKE TEST =====");

        likedSongsList.likeSong(firstSong);


        // Unlike a song
        System.out.println("\n===== UNLIKE SONG TEST =====");

        if (likedSongsList.unlikeSong(likedSongToRemove.getSongId())) {
            System.out.println("Song removed from Liked Songs.");
        } else {
            System.out.println("Song not found in Liked Songs.");
        }

        // Display updated liked songs
        System.out.println("\n===== UPDATED LIKED SONGS =====");

        likedSongsList.displayLikedSongs();

    }
}
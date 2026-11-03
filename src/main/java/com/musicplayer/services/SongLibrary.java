package com.musicplayer.services;

import com.musicplayer.model.Song;

import java.util.Arrays;

public class SongLibrary {

    private Song[] songs;
    private int count;
    private boolean sortedBySongName;

    public SongLibrary(int capacity) {
        songs = new Song[capacity];
        count = 0;
    }

    // Add a song
    public boolean addSong(Song song) {

        if (count >= songs.length) {
            System.out.println("Song library is full!");
            return false;
        }

        songs[count] = song;
        count++;
        sortedBySongName = false;

        return true;
    }

    // Display all songs
    public void displaySongs() {

        if (count == 0) {
            System.out.println("No songs in the library.");
            return;
        }

        System.out.println("\n===== SONG LIBRARY =====");

        for (int i = 0; i < count; i++) {
            System.out.println("\n" + songs[i]);
            System.out.println("----------------------");
        }
    }

    // Linear search by Song ID
    public Song searchById(int songId) {

        for (int i = 0; i < count; i++) {
            if (songs[i].getSongId() == songId) {
                return songs[i];
            }
        }

        return null;
    }

    // Remove a song by Song ID
    public boolean removeSong(int songId) {

        int index = -1;

        for (int i = 0; i < count; i++) {
            if (songs[i].getSongId() == songId) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            return false;
        }

        // Shift remaining songs left
        for (int i = index; i < count - 1; i++) {
            songs[i] = songs[i + 1];
        }

        songs[count - 1] = null;
        count--;
        sortedBySongName = false;

        return true;
    }

    // Get total number of songs
    public int getCount() {
        return count;
    }

    public Song[] getSongs() {
        return Arrays.copyOf(songs, count);
    }

    public Song linearSearchBySongName(String songName) {
        return linearSearchBySongNameWithMetrics(songName).song();
    }

    public SearchResult linearSearchBySongNameWithMetrics(String songName) {
        if (songName == null || songName.isBlank()) {
            return new SearchResult(null, 0, false);
        }

        for (int index = 0; index < count; index++) {
            if (songs[index].getSongName().equalsIgnoreCase(songName.trim())) {
                return new SearchResult(songs[index], index + 1, false);
            }
        }

        return new SearchResult(null, count, false);
    }

    public Song binarySearchBySongName(String songName) {
        return binarySearchBySongNameWithMetrics(songName).song();
    }

    public SearchResult binarySearchBySongNameWithMetrics(String songName) {
        if (songName == null || songName.isBlank()) {
            return new SearchResult(null, 0, false);
        }

        boolean sortPerformed = !sortedBySongName;
        if (sortPerformed) {
            sortBySongName();
        }

        String target = songName.trim();
        int left = 0;
        int right = count - 1;
        int comparisons = 0;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            comparisons++;
            int comparison = songs[middle].getSongName().compareToIgnoreCase(target);

            if (comparison == 0) {
                return new SearchResult(songs[middle], comparisons, sortPerformed);
            }
            if (comparison < 0) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }

        return new SearchResult(null, comparisons, sortPerformed);
    }

    public record SearchResult(Song song, int comparisons, boolean sortPerformed) {
    }

    // Search songs by name
    public void searchByName(String searchText) {

        boolean found = false;

        for (int i = 0; i < count; i++) {

            if (songs[i].getSongName()
                    .toLowerCase()
                    .contains(searchText.toLowerCase())) {

                System.out.println("\nSong Found:");
                System.out.println(songs[i]);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No songs found with that name.");
        }
    }

    // Search songs by artist name
    public void searchByArtist(String artistName) {

        boolean found = false;

        for (int i = 0; i < count; i++) {

            if (songs[i].getArtistName()
                    .toLowerCase()
                    .contains(artistName.toLowerCase())) {

                System.out.println("\nSong Found:");
                System.out.println(songs[i]);

                found = true;
            }
        }

        if (!found) {
            System.out.println("No songs found by that artist.");
        }
    }

    // ==============================
    // SORT BY SONG NAME - MERGE SORT
    // ==============================

    public void sortBySongName() {

        if (count <= 1) {
            sortedBySongName = true;
            return;
        }

        mergeSortBySongName(0, count - 1);
        sortedBySongName = true;

        System.out.println("Songs sorted by Song Name.");
    }

    private void mergeSortBySongName(int left, int right) {

        if (left < right) {

            int middle = (left + right) / 2;

            mergeSortBySongName(left, middle);
            mergeSortBySongName(middle + 1, right);

            mergeBySongName(left, middle, right);
        }
    }

    private void mergeBySongName(int left, int middle, int right) {

        int size1 = middle - left + 1;
        int size2 = right - middle;

        Song[] leftArray = new Song[size1];
        Song[] rightArray = new Song[size2];

        for (int i = 0; i < size1; i++) {
            leftArray[i] = songs[left + i];
        }

        for (int j = 0; j < size2; j++) {
            rightArray[j] = songs[middle + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < size1 && j < size2) {

            if (leftArray[i].getSongName()
                    .compareToIgnoreCase(rightArray[j].getSongName()) <= 0) {

                songs[k] = leftArray[i];
                i++;

            } else {

                songs[k] = rightArray[j];
                j++;
            }

            k++;
        }

        while (i < size1) {
            songs[k] = leftArray[i];
            i++;
            k++;
        }

        while (j < size2) {
            songs[k] = rightArray[j];
            j++;
            k++;
        }
    }

    // ==============================
    // SORT BY ARTIST NAME - MERGE SORT
    // ==============================

    public void sortByArtistName() {

        if (count <= 1) {
            sortedBySongName = false;
            return;
        }

        mergeSortByArtistName(0, count - 1);
        sortedBySongName = false;

        System.out.println("Songs sorted by Artist Name.");
    }

    private void mergeSortByArtistName(int left, int right) {

        if (left < right) {

            int middle = (left + right) / 2;

            mergeSortByArtistName(left, middle);
            mergeSortByArtistName(middle + 1, right);

            mergeByArtistName(left, middle, right);
        }
    }

    private void mergeByArtistName(int left, int middle, int right) {

        int size1 = middle - left + 1;
        int size2 = right - middle;

        Song[] leftArray = new Song[size1];
        Song[] rightArray = new Song[size2];

        for (int i = 0; i < size1; i++) {
            leftArray[i] = songs[left + i];
        }

        for (int j = 0; j < size2; j++) {
            rightArray[j] = songs[middle + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < size1 && j < size2) {

            if (leftArray[i].getArtistName()
                    .compareToIgnoreCase(rightArray[j].getArtistName()) <= 0) {

                songs[k] = leftArray[i];
                i++;

            } else {

                songs[k] = rightArray[j];
                j++;
            }

            k++;
        }

        while (i < size1) {
            songs[k] = leftArray[i];
            i++;
            k++;
        }

        while (j < size2) {
            songs[k] = rightArray[j];
            j++;
            k++;
        }
    }
}
package com.musicplayer.services;

import com.musicplayer.model.Song;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GreedyPlaylistBuilder {

    public PlaylistPlan buildPlaylist(List<Song> songs, int timeLimitSeconds) {
        if (timeLimitSeconds < 0) {
            throw new IllegalArgumentException("Time limit cannot be negative.");
        }

        List<Song> shortestFirst = new ArrayList<>(songs);
        // With equal value per song, shortest-first selection maximizes the number that fit.
        shortestFirst.sort(Comparator
                .comparingInt((Song song) -> durationInSeconds(song.getDuration()))
                .thenComparing(Song::getSongName, String.CASE_INSENSITIVE_ORDER));

        List<Song> selectedSongs = new ArrayList<>();
        int totalDurationSeconds = 0;

        for (Song song : shortestFirst) {
            int duration = durationInSeconds(song.getDuration());
            if (totalDurationSeconds + duration > timeLimitSeconds) {
                break;
            }

            selectedSongs.add(song);
            totalDurationSeconds += duration;
        }

        return new PlaylistPlan(selectedSongs, totalDurationSeconds, timeLimitSeconds);
    }

    private int durationInSeconds(String duration) {
        if (duration == null) {
            throw new IllegalArgumentException("Song duration cannot be null.");
        }

        String[] parts = duration.split(":", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Song duration must use the m:ss format.");
        }

        try {
            int minutes = Integer.parseInt(parts[0]);
            int seconds = Integer.parseInt(parts[1]);
            if (minutes < 0 || seconds < 0 || seconds > 59) {
                throw new IllegalArgumentException("Song duration must be non-negative and use seconds below 60.");
            }
            return minutes * 60 + seconds;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Song duration must use the m:ss format.", exception);
        }
    }

    public record PlaylistPlan(List<Song> songs, int totalDurationSeconds, int timeLimitSeconds) {
        public PlaylistPlan {
            songs = List.copyOf(songs);
        }
    }
}
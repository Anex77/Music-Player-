package com.musicplayer.services;

import com.musicplayer.model.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GreedyPlaylistBuilderTest {

    private final GreedyPlaylistBuilder builder = new GreedyPlaylistBuilder();

    @Test
    void selectsTheMaximumNumberOfShortestSongsWithinTheLimit() {
        Song longSong = song(1, "Long", "5:00");
        Song shortSong = song(2, "Short", "2:00");
        Song mediumSong = song(3, "Medium", "4:00");

        GreedyPlaylistBuilder.PlaylistPlan plan =
                builder.buildPlaylist(List.of(longSong, mediumSong, shortSong), 6 * 60);

        assertEquals(List.of(shortSong, mediumSong), plan.songs());
        assertEquals(6 * 60, plan.totalDurationSeconds());
        assertEquals(6 * 60, plan.timeLimitSeconds());
    }

    @Test
    void returnsAnEmptyPlanWhenNoSongFits() {
        GreedyPlaylistBuilder.PlaylistPlan plan = builder.buildPlaylist(
                List.of(song(1, "Track", "1:00")), 30);

        assertEquals(List.of(), plan.songs());
        assertEquals(0, plan.totalDurationSeconds());
    }

    @Test
    void rejectsNegativeTimeLimitsAndMalformedDurations() {
        assertThrows(IllegalArgumentException.class,
                () -> builder.buildPlaylist(List.of(), -1));
        assertThrows(IllegalArgumentException.class,
                () -> builder.buildPlaylist(List.of(song(1, "Invalid", "3:75")), 300));
    }

    private Song song(int id, String name, String duration) {
        return new Song(id, name, "Artist", "Album", duration);
    }
}
package com.musicplayer.services;

import com.musicplayer.model.Song;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SongLibraryTest {

    @Test
    void binarySearchSortsBySongNameBeforeSearching() {
        Song charlie = song(3, "Charlie");
        Song alpha = song(1, "Alpha");
        Song bravo = song(2, "Bravo");
        SongLibrary library = new SongLibrary(3);
        library.addSong(charlie);
        library.addSong(alpha);
        library.addSong(bravo);

        assertSame(bravo, library.binarySearchBySongName("bravo"));
        assertArrayEquals(new Song[]{alpha, bravo, charlie}, library.getSongs());
    }

    @Test
    void linearAndBinarySearchReturnNullWhenNoExactMatchExists() {
        SongLibrary library = new SongLibrary(2);
        library.addSong(song(1, "Believer"));

        assertNull(library.linearSearchBySongName("Bel"));
        assertNull(library.binarySearchBySongName("Missing"));
        assertNull(library.binarySearchBySongName(" "));
    }

    @Test
    void linearSearchFindsCaseInsensitiveExactName() {
        Song believer = song(1, "Believer");
        SongLibrary library = new SongLibrary(1);
        library.addSong(believer);

        assertSame(believer, library.linearSearchBySongName("believer"));
    }

    @Test
    void reportsComparisonsAndTracksBinarySearchSortingPreparation() {
        Song charlie = song(3, "Charlie");
        Song alpha = song(1, "Alpha");
        Song bravo = song(2, "Bravo");
        SongLibrary library = new SongLibrary(3);
        library.addSong(charlie);
        library.addSong(alpha);
        library.addSong(bravo);

        SongLibrary.SearchResult linear = library.linearSearchBySongNameWithMetrics("Alpha");
        assertSame(alpha, linear.song());
        assertEquals(2, linear.comparisons());

        SongLibrary.SearchResult binary = library.binarySearchBySongNameWithMetrics("Charlie");
        assertSame(charlie, binary.song());
        assertEquals(2, binary.comparisons());
        assertEquals(true, binary.sortPerformed());

        SongLibrary.SearchResult alreadySorted = library.binarySearchBySongNameWithMetrics("Alpha");
        assertSame(alpha, alreadySorted.song());
        assertEquals(false, alreadySorted.sortPerformed());
    }

    private Song song(int id, String name) {
        return new Song(id, name, "Artist", "Album", "3:00");
    }
}
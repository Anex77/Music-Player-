package com.musicplayer.datastructures;

import com.musicplayer.model.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SongGraphTest {

    @Test
    void breadthFirstTraversalVisitsRelatedSongsByDistance() {
        Song first = song(1, "Artist A", "Album A");
        Song second = song(2, "Artist A", "Album B");
        Song third = song(3, "Artist B", "Album B");
        Song isolated = song(4, "Artist C", "Album C");
        SongGraph graph = new SongGraph(List.of(first, second, third, isolated));

        assertEquals(List.of(1, 2, 3), ids(graph.breadthFirstTraversal(1)));
        assertEquals(List.of(4), ids(graph.breadthFirstTraversal(4)));
        assertEquals(List.of(), graph.breadthFirstTraversal(99));
    }

    @Test
    void depthFirstTraversalVisitsRelatedSongsInDepthFirstOrder() {
        Song first = song(1, "Artist A", "Album A");
        Song second = song(2, "Artist A", "Album B");
        Song third = song(3, "Artist B", "Album B");
        SongGraph graph = new SongGraph(List.of(first, second, third));

        assertEquals(List.of(1, 2, 3), ids(graph.depthFirstTraversal(1)));
        assertEquals(List.of(), graph.depthFirstTraversal(99));
    }

    private Song song(int id, String artist, String album) {
        return new Song(id, "Song " + id, artist, album, "3:00");
    }

    private List<Integer> ids(List<Song> songs) {
        return songs.stream().map(Song::getSongId).toList();
    }
}
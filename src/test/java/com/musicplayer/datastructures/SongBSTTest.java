package com.musicplayer.datastructures;

import com.musicplayer.model.Song;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SongBSTTest {

    @Test
    void providesInorderPreorderAndPostorderTraversals() {
        SongBST tree = new SongBST();
        Song middle = song(20);
        Song left = song(10);
        Song right = song(30);
        tree.insert(middle);
        tree.insert(left);
        tree.insert(right);

        assertEquals(List.of(left, middle, right), tree.inOrderTraversal());
        assertEquals(List.of(middle, left, right), tree.preOrderTraversal());
        assertEquals(List.of(left, right, middle), tree.postOrderTraversal());
    }

    @Test
    void traversalsReturnEmptyListsForAnEmptyTree() {
        SongBST tree = new SongBST();

        assertEquals(List.of(), tree.inOrderTraversal());
        assertEquals(List.of(), tree.preOrderTraversal());
        assertEquals(List.of(), tree.postOrderTraversal());
    }

    private Song song(int songId) {
        return new Song(songId, "Song " + songId, "Artist", "Album", "3:00");
    }
}
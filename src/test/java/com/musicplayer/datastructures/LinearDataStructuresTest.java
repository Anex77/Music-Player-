package com.musicplayer.datastructures;

import com.musicplayer.model.Song;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LinearDataStructuresTest {

    @Test
    void playlistSelectsNavigatesAndUpdatesCurrentWhenRemoving() {
        Song first = song(1);
        Song second = song(2);
        Song third = song(3);
        DoublyLinkedPlaylist playlist = new DoublyLinkedPlaylist();
        playlist.addSong(first);
        playlist.addSong(second);
        playlist.addSong(third);

        assertTrue(playlist.selectSong(2));
        assertSame(second, playlist.getCurrentSong());
        playlist.playNextSong();
        assertSame(third, playlist.getCurrentSong());
        playlist.playPreviousSong();
        assertSame(second, playlist.getCurrentSong());
        assertTrue(playlist.removeSong(2));
        assertSame(third, playlist.getCurrentSong());
        assertFalse(playlist.selectSong(99));
    }

    @Test
    void queueProcessesSongsInFirstInFirstOutOrder() {
        Song first = song(1);
        Song second = song(2);
        PlayNextQueue queue = new PlayNextQueue();
        queue.enqueue(first);
        queue.enqueue(second);

        assertSame(first, queue.dequeue());
        assertSame(second, queue.dequeue());
        assertNull(queue.dequeue());
    }

    @Test
    void queueCanRemoveAndClearItemsWithoutBreakingFifoOrder() {
        Song first = song(1);
        Song second = song(2);
        Song third = song(3);
        PlayNextQueue queue = new PlayNextQueue();
        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        assertTrue(queue.removeFirst(2));
        assertEquals(java.util.List.of(first, third), queue.toList());
        assertSame(first, queue.dequeue());
        assertTrue(queue.removeFirst(3));
        assertNull(queue.peek());
        queue.enqueue(second);
        queue.clear();
        assertTrue(queue.toList().isEmpty());
        assertNull(queue.dequeue());
    }

    @Test
    void stackProcessesSongsInLastInFirstOutOrder() {
        Song first = song(1);
        Song second = song(2);
        RecentlyPlayedStack stack = new RecentlyPlayedStack();
        stack.push(first);
        stack.push(second);

        assertSame(second, stack.pop());
        assertSame(first, stack.pop());
        assertNull(stack.pop());
    }

    @Test
    void likedListRejectsDuplicatesAndCanRemoveSongs() {
        Song first = song(1);
        LikedSongsList likedSongs = new LikedSongsList();
        likedSongs.likeSong(first);
        likedSongs.likeSong(first);

        assertTrue(likedSongs.isLiked(1));
        assertFalse(likedSongs.isLiked(2));
        assertTrue(likedSongs.unlikeSong(1));
        assertFalse(likedSongs.isLiked(1));
        assertFalse(likedSongs.unlikeSong(1));
    }

    private Song song(int songId) {
        return new Song(songId, "Song " + songId, "Artist", "Album", "3:00");
    }
}
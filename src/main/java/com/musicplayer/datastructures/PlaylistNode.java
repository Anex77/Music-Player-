package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class PlaylistNode {

    Song song;

    PlaylistNode previous;
    PlaylistNode next;

    public PlaylistNode(Song song) {
        this.song = song;
        this.previous = null;
        this.next = null;
    }
}
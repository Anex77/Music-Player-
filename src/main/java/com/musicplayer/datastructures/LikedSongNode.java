package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class LikedSongNode {

    Song song;
    LikedSongNode next;

    public LikedSongNode(Song song) {
        this.song = song;
        this.next = null;
    }
}
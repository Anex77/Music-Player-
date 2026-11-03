package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class StackNode {

    Song song;
    StackNode next;

    public StackNode(Song song) {
        this.song = song;
        this.next = null;
    }
}
package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

public class TreeNode {

    Song song;
    TreeNode left;
    TreeNode right;

    public TreeNode(Song song) {
        this.song = song;
        this.left = null;
        this.right = null;
    }
}
package com.musicplayer.model;

public record PlaylistRecord(int playlistId, String playlistName, boolean isPublic) {

    public PlaylistRecord(int playlistId, String playlistName) {
        this(playlistId, playlistName, false);
    }

    @Override
    public String toString() {
        return playlistName;
    }
}
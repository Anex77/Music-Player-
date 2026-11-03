package com.musicplayer.model;

public class Song {

    private int songId;
    private String songName;
    private String artistName;
    private String albumName;
    private String duration;

    public Song(int songId, String songName, String artistName,
                String albumName, String duration) {

        this.songId = songId;
        this.songName = songName;
        this.artistName = artistName;
        this.albumName = albumName;
        this.duration = duration;
    }

    public int getSongId() {
        return songId;
    }

    public String getSongName() {
        return songName;
    }

    public String getArtistName() {
        return artistName;
    }

    public String getAlbumName() {
        return albumName;
    }

    public String getDuration() {
        return duration;
    }

    @Override
    public String toString() {
        return "Song ID: " + songId +
                "\nSong Name: " + songName +
                "\nArtist: " + artistName +
                "\nAlbum: " + albumName +
                "\nDuration: " + duration;
    }
}
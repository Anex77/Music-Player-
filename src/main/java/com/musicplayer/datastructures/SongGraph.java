package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SongGraph {

    private final Map<Integer, Song> songsById = new LinkedHashMap<>();
    private final Map<Integer, Set<Integer>> adjacencyList = new LinkedHashMap<>();

    public SongGraph(List<Song> songs) {
        for (Song song : songs) {
            if (song != null) {
                songsById.putIfAbsent(song.getSongId(), song);
                adjacencyList.putIfAbsent(song.getSongId(), new LinkedHashSet<>());
            }
        }

        // Songs sharing an artist or album form undirected graph edges.
        connectRelatedSongs();
    }

    public List<Song> breadthFirstTraversal(int startSongId) {
        List<Song> traversal = new ArrayList<>();
        if (!songsById.containsKey(startSongId)) {
            return traversal;
        }

        Set<Integer> visited = new LinkedHashSet<>();
        Deque<Integer> pending = new ArrayDeque<>();
        visited.add(startSongId);
        pending.addLast(startSongId);

        // A queue visits all neighboring songs before moving to the next level.
        while (!pending.isEmpty()) {
            int currentSongId = pending.removeFirst();
            traversal.add(songsById.get(currentSongId));

            for (int neighborId : adjacencyList.get(currentSongId)) {
                if (visited.add(neighborId)) {
                    pending.addLast(neighborId);
                }
            }
        }

        return traversal;
    }

    public List<Song> depthFirstTraversal(int startSongId) {
        List<Song> traversal = new ArrayList<>();
        if (!songsById.containsKey(startSongId)) {
            return traversal;
        }

        Set<Integer> visited = new LinkedHashSet<>();
        Deque<Integer> pending = new ArrayDeque<>();
        pending.push(startSongId);

        // Reverse insertion preserves adjacency order while using a stack.
        while (!pending.isEmpty()) {
            int currentSongId = pending.pop();
            if (!visited.add(currentSongId)) {
                continue;
            }

            traversal.add(songsById.get(currentSongId));
            List<Integer> neighbors = new ArrayList<>(adjacencyList.get(currentSongId));
            for (int index = neighbors.size() - 1; index >= 0; index--) {
                if (!visited.contains(neighbors.get(index))) {
                    pending.push(neighbors.get(index));
                }
            }
        }

        return traversal;
    }

    private void connectRelatedSongs() {
        List<Song> songs = new ArrayList<>(songsById.values());

        // Compare each pair once and store a matching relationship in both directions.
        for (int firstIndex = 0; firstIndex < songs.size(); firstIndex++) {
            Song firstSong = songs.get(firstIndex);

            for (int secondIndex = firstIndex + 1; secondIndex < songs.size(); secondIndex++) {
                Song secondSong = songs.get(secondIndex);
                if (sharesArtistOrAlbum(firstSong, secondSong)) {
                    adjacencyList.get(firstSong.getSongId()).add(secondSong.getSongId());
                    adjacencyList.get(secondSong.getSongId()).add(firstSong.getSongId());
                }
            }
        }
    }

    private boolean sharesArtistOrAlbum(Song firstSong, Song secondSong) {
        return matchesText(firstSong.getArtistName(), secondSong.getArtistName())
                || matchesText(firstSong.getAlbumName(), secondSong.getAlbumName());
    }

    private boolean matchesText(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }
}
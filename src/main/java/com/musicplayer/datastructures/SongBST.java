package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

import java.util.ArrayList;
import java.util.List;

public class SongBST {

    private TreeNode root;

    public SongBST() {
        root = null;
    }

    // Insert a song into the BST
    public void insert(Song song) {
        root = insertRecursive(root, song);
    }

    private TreeNode insertRecursive(TreeNode current, Song song) {

        // Empty position found
        if (current == null) {
            return new TreeNode(song);
        }

        // Smaller Song ID goes to the left
        if (song.getSongId() < current.song.getSongId()) {
            current.left = insertRecursive(current.left, song);
        }

        // Larger Song ID goes to the right
        else if (song.getSongId() > current.song.getSongId()) {
            current.right = insertRecursive(current.right, song);
        }

        // Duplicate Song IDs are ignored
        return current;
    }

    // Search for a song using Song ID
    public Song search(int songId) {
        return searchRecursive(root, songId);
    }

    public List<Song> inOrderTraversal() {
        List<Song> songs = new ArrayList<>();
        collectInOrder(root, songs);
        return songs;
    }

    public List<Song> preOrderTraversal() {
        List<Song> songs = new ArrayList<>();
        collectPreOrder(root, songs);
        return songs;
    }

    public List<Song> postOrderTraversal() {
        List<Song> songs = new ArrayList<>();
        collectPostOrder(root, songs);
        return songs;
    }

    private Song searchRecursive(TreeNode current, int songId) {

        // Song not found
        if (current == null) {
            return null;
        }

        // Song found
        if (songId == current.song.getSongId()) {
            return current.song;
        }

        // Search left subtree
        if (songId < current.song.getSongId()) {
            return searchRecursive(current.left, songId);
        }

        // Search right subtree
        return searchRecursive(current.right, songId);
    }

    // Display songs in ascending order of Song ID
    public void displayInOrder() {
        System.out.println("\n===== BST SONGS (INORDER) =====");
        inOrderRecursive(root);
    }

    private void inOrderRecursive(TreeNode current) {

        if (current != null) {

            // Visit left subtree
            inOrderRecursive(current.left);

            // Display current song
            System.out.println("\n" + current.song);
            System.out.println("----------------------");

            // Visit right subtree
            inOrderRecursive(current.right);
        }
    }

    private void collectInOrder(TreeNode current, List<Song> songs) {
        if (current != null) {
            collectInOrder(current.left, songs);
            songs.add(current.song);
            collectInOrder(current.right, songs);
        }
    }

    private void collectPreOrder(TreeNode current, List<Song> songs) {
        if (current != null) {
            songs.add(current.song);
            collectPreOrder(current.left, songs);
            collectPreOrder(current.right, songs);
        }
    }

    private void collectPostOrder(TreeNode current, List<Song> songs) {
        if (current != null) {
            collectPostOrder(current.left, songs);
            collectPostOrder(current.right, songs);
            songs.add(current.song);
        }
    }
}
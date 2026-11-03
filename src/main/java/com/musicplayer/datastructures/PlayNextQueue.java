package com.musicplayer.datastructures;

import com.musicplayer.model.Song;

import java.util.ArrayList;
import java.util.List;

public class PlayNextQueue {

    private QueueNode front;
    private QueueNode rear;

    public PlayNextQueue() {
        front = null;
        rear = null;
    }

    // Add a song to the Play Next queue
    public void enqueue(Song song) {

        QueueNode newNode = new QueueNode(song);

        // If queue is empty
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {

            // Add new song at the rear
            rear.next = newNode;
            rear = newNode;
        }

        System.out.println(song.getSongName()
                + " added to Play Next queue.");
    }

    // Remove and return the next song from the queue
    public Song dequeue() {

        // If queue is empty
        if (front == null) {
            System.out.println("Play Next queue is empty.");
            return null;
        }

        // Store the song at the front
        Song nextSong = front.song;

        // Move front to the next node
        front = front.next;

        // If queue becomes empty
        if (front == null) {
            rear = null;
        }

        return nextSong;
    }

    public Song peek() {
        return front == null ? null : front.song;
    }

    public boolean removeFirst(int songId) {
        QueueNode previous = null;
        QueueNode current = front;
        while (current != null) {
            if (current.song.getSongId() == songId) {
                if (previous == null) {
                    front = current.next;
                } else {
                    previous.next = current.next;
                }
                if (current == rear) {
                    rear = previous;
                }
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public void clear() {
        front = null;
        rear = null;
    }

    public List<Song> toList() {
        List<Song> songs = new ArrayList<>();
        QueueNode current = front;
        while (current != null) {
            songs.add(current.song);
            current = current.next;
        }
        return songs;
    }

    // Display all songs in the Play Next queue
    public void displayQueue() {

        if (front == null) {
            System.out.println("Play Next queue is empty.");
            return;
        }

        System.out.println("\n===== PLAY NEXT QUEUE =====");

        QueueNode temp = front;
        int position = 1;

        while (temp != null) {

            System.out.println(
                    position + ". " +
                            temp.song.getSongName() +
                            " - " +
                            temp.song.getArtistName()
            );

            temp = temp.next;
            position++;
        }
    }
}
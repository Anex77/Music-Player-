package com.musicplayer.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class SongSeeder {

    private record SeedSong(String name, String artist, String album, String duration) {
    }

    private static final List<SeedSong> SONGS = List.of(
            new SeedSong("Blinding Lights", "The Weeknd", "After Hours", "3:20"),
            new SeedSong("Shape of You", "Ed Sheeran", "÷ (Divide)", "3:53"),
            new SeedSong("Starboy", "The Weeknd", "Starboy", "3:50"),
            new SeedSong("Levitating", "Dua Lipa", "Future Nostalgia", "3:23"),
            new SeedSong("Perfect", "Ed Sheeran", "÷ (Divide)", "4:23"),
            new SeedSong("As It Was", "Harry Styles", "Harry's House", "2:47"),
            new SeedSong("Counting Stars", "OneRepublic", "Native", "4:17"),
            new SeedSong("Memories", "Maroon 5", "Jordi", "3:09"),
            new SeedSong("Stay", "The Kid LAROI & Justin Bieber", "F*CK LOVE 3: OVER YOU", "2:21"),
            new SeedSong("Attention", "Charlie Puth", "Voicenotes", "3:31"),
            new SeedSong("Save Your Tears", "The Weeknd", "After Hours", "3:35"),
            new SeedSong("Can't Feel My Face", "The Weeknd", "Beauty Behind the Madness", "3:33"),
            new SeedSong("Don't Start Now", "Dua Lipa", "Future Nostalgia", "3:03"),
            new SeedSong("Shake It Off", "Taylor Swift", "1989", "3:39"),
            new SeedSong("Anti-Hero", "Taylor Swift", "Midnights", "3:20"),
            new SeedSong("Cruel Summer", "Taylor Swift", "Lover", "2:58"),
            new SeedSong("Blank Space", "Taylor Swift", "1989", "3:51"),
            new SeedSong("Watermelon Sugar", "Harry Styles", "Fine Line", "2:54"),
            new SeedSong("Apologize", "OneRepublic", "Dreaming Out Loud", "3:28"),
            new SeedSong("I Ain't Worried", "OneRepublic", "Top Gun: Maverick", "2:28"),
            new SeedSong("Sugar", "Maroon 5", "V", "3:55"),
            new SeedSong("Girls Like You", "Maroon 5", "Red Pill Blues", "3:35"),
            new SeedSong("Viva la Vida", "Coldplay", "Viva la Vida or Death and All His Friends", "4:02"),
            new SeedSong("Yellow", "Coldplay", "Parachutes", "4:26"),
            new SeedSong("A Sky Full of Stars", "Coldplay", "Ghost Stories", "4:27"),
            new SeedSong("Just the Way You Are", "Bruno Mars", "Doo-Wops & Hooligans", "3:40"),
            new SeedSong("Locked Out of Heaven", "Bruno Mars", "Unorthodox Jukebox", "3:53"),
            new SeedSong("Sorry", "Justin Bieber", "Purpose", "3:20"),
            new SeedSong("Love Yourself", "Justin Bieber", "Purpose", "3:53"),
            new SeedSong("bad guy", "Billie Eilish", "When We All Fall Asleep, Where Do We Go?", "3:14"),
            new SeedSong("What Was I Made For?", "Billie Eilish", "Barbie The Album", "3:42"),
            new SeedSong("Do I Wanna Know?", "Arctic Monkeys", "AM", "4:32"),
            new SeedSong("505", "Arctic Monkeys", "Favourite Worst Nightmare", "4:13"),
            new SeedSong("Closer", "The Chainsmokers", "Collage", "4:04"),
            new SeedSong("Something Just Like This", "The Chainsmokers & Coldplay",
                    "Memories...Do Not Open", "4:07"),
            new SeedSong("Circles", "Post Malone", "Hollywood's Bleeding", "3:35"),
            new SeedSong("Sunflower", "Post Malone & Swae Lee",
                    "Spider-Man: Into the Spider-Verse", "2:38"),
            new SeedSong("The Hills", "The Weeknd", "Beauty Behind the Madness", "4:02"),
            new SeedSong("Somebody That I Used to Know", "Gotye feat. Kimbra",
                    "Making Mirrors", "4:04"),
            new SeedSong("Stressed Out", "Twenty One Pilots", "Blurryface", "3:22"),
            new SeedSong("Riptide", "Vance Joy", "Dream Your Life Away", "3:24"),
            new SeedSong("Take on Me", "a-ha", "Hunting High and Low", "3:48"),
            new SeedSong("Mr. Brightside", "The Killers", "Hot Fuss", "3:42"),
            new SeedSong("Seven Nation Army", "The White Stripes", "Elephant", "3:52"),
            new SeedSong("Birds of a Feather", "Billie Eilish", "Hit Me Hard and Soft", "3:30")
    );

    private SongSeeder() {
    }

    public static void seedIfMissing() throws SQLException {
        String find = "SELECT song_id FROM songs WHERE LOWER(song_name) = LOWER(?) LIMIT 1";
        String insert = "INSERT INTO songs (song_name, artist_name, album, duration) VALUES (?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement findStatement = connection.prepareStatement(find);
                 PreparedStatement insertStatement = connection.prepareStatement(insert)) {
                for (SeedSong song : SONGS) {
                    findStatement.setString(1, song.name());
                    try (ResultSet result = findStatement.executeQuery()) {
                        if (result.next()) {
                            continue;
                        }
                    }
                    insertStatement.setString(1, song.name());
                    insertStatement.setString(2, song.artist());
                    insertStatement.setString(3, song.album());
                    insertStatement.setString(4, song.duration());
                    insertStatement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}

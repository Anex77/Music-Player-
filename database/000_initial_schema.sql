CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS songs (
    song_id INT NOT NULL,
    song_name VARCHAR(255) NOT NULL,
    artist_name VARCHAR(255) NOT NULL,
    album VARCHAR(255) NOT NULL,
    duration VARCHAR(10) NOT NULL,
    PRIMARY KEY (song_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS playlists (
    playlist_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    playlist_name VARCHAR(100) NOT NULL,
    PRIMARY KEY (playlist_id),
    KEY idx_playlists_user_id (user_id),
    CONSTRAINT fk_playlists_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS playlist_songs (
    playlist_id INT NOT NULL,
    song_id INT NOT NULL,
    PRIMARY KEY (playlist_id, song_id),
    KEY idx_playlist_songs_song_id (song_id),
    CONSTRAINT fk_playlist_songs_playlist FOREIGN KEY (playlist_id)
        REFERENCES playlists(playlist_id) ON DELETE CASCADE,
    CONSTRAINT fk_playlist_songs_song FOREIGN KEY (song_id)
        REFERENCES songs(song_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS liked_songs (
    user_id INT NOT NULL,
    song_id INT NOT NULL,
    PRIMARY KEY (user_id, song_id),
    KEY idx_liked_songs_song_id (song_id),
    CONSTRAINT fk_liked_songs_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_liked_songs_song FOREIGN KEY (song_id)
        REFERENCES songs(song_id) ON DELETE CASCADE
) ENGINE=InnoDB;

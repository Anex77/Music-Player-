package com.musicplayer.model;

import java.time.LocalDateTime;

public record RecentlyPlayedEntry(Song song, LocalDateTime playedAt) {
}

package com.musicplayer.model;

public record UserAccount(
        int userId,
        String fullName,
        String username,
        String email,
        UserRole role,
        boolean passwordChangeRequired
) {
}

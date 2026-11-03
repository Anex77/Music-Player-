package com.musicplayer.model;

public record UserSummary(
        int userId,
        String fullName,
        String username,
        String email,
        UserRole role
) {
    @Override
    public String toString() {
        return fullName + " — @" + username + " (" + email + ", " + role + ")";
    }
}

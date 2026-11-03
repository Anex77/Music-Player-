package com.musicplayer.model;

import java.util.Objects;

public record UserSession(int userId, String username, String fullName, UserRole role) {
    public UserSession {
        Objects.requireNonNull(username);
        Objects.requireNonNull(fullName);
        Objects.requireNonNull(role);
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}

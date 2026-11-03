package com.musicplayer.services;

import org.junit.jupiter.api.Test;
import com.musicplayer.model.UserRole;
import com.musicplayer.model.UserSession;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationServiceTest {

    private final AuthenticationService service = new AuthenticationService();

    @Test
    void rejectsShortRegistrationPasswordBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Test User", "test_user", "test@example.com",
                "short".toCharArray(), "short".toCharArray()));
    }

    @Test
    void rejectsMismatchedRegistrationPasswordsBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Test User", "test_user", "test@example.com",
                "long-enough-password".toCharArray(), "different-password".toCharArray()));
    }

    @Test
    void rejectsInvalidUsernameBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class, () -> service.register(
                "Test User", "x", "test@example.com",
                "long-enough-password".toCharArray(), "long-enough-password".toCharArray()));
    }

    @Test
    void rejectsShortPasswordChangeBeforeDatabaseAccess() {
        UserSession session = new UserSession(1, "person", "Person", UserRole.USER);
        assertThrows(IllegalArgumentException.class,
                () -> service.changePassword(session, "short".toCharArray(), "short".toCharArray()));
    }

    @Test
    void rejectsMismatchedPasswordChangeBeforeDatabaseAccess() {
        UserSession session = new UserSession(1, "person", "Person", UserRole.USER);
        assertThrows(IllegalArgumentException.class,
                () -> service.changePassword(session, "long-enough-password".toCharArray(),
                        "another-password-here".toCharArray()));
    }
}

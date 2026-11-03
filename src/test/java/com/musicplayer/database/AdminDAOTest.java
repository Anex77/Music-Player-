package com.musicplayer.database;

import com.musicplayer.model.Song;
import com.musicplayer.model.UserRole;
import com.musicplayer.model.UserSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AdminDAOTest {

    private final AdminDAO adminDAO = new AdminDAO();
    private final UserSession user = new UserSession(1, "regular", "Regular User", UserRole.USER);
    private final UserSession admin = new UserSession(2, "administrator", "Administrator", UserRole.ADMIN);

    @Test
    void userCannotAddSongs() {
        assertThrows(SecurityException.class,
                () -> adminDAO.addSong(user, "Title", "Artist", "Album", "3:24"));
    }

    @Test
    void userCannotEditSongs() {
        assertThrows(SecurityException.class,
                () -> adminDAO.updateSong(user, new Song(1, "Title", "Artist", "Album", "3:24")));
    }

    @Test
    void userCannotDeleteSongs() {
        assertThrows(SecurityException.class, () -> adminDAO.deleteSong(user, 1));
    }

    @Test
    void userCannotReadAdminStatistics() {
        assertThrows(SecurityException.class, () -> adminDAO.getStatistics(user));
    }

    @Test
    void rejectsInvalidSongDurationBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> adminDAO.addSong(admin, "Title", "Artist", "Album", "3:75"));
    }

    @Test
    void rejectsBlankSongFieldsBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> adminDAO.addSong(admin, " ", "Artist", "Album", "3:24"));
    }

    @Test
    void userCannotResetAnotherUsersPassword() {
        assertThrows(SecurityException.class,
                () -> adminDAO.resetUserPassword(user, 3,
                        "temporary-password".toCharArray(), "temporary-password".toCharArray()));
    }

    @Test
    void rejectsShortTemporaryPasswordBeforeDatabaseAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> adminDAO.resetUserPassword(admin, 3, "short".toCharArray(), "short".toCharArray()));
    }
}

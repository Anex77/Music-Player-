package com.musicplayer.services;

import com.musicplayer.database.DBConnection;
import com.musicplayer.model.UserAccount;
import com.musicplayer.model.UserRole;
import com.musicplayer.model.UserSession;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Locale;

public class AuthenticationService {

    public UserAccount authenticate(String usernameOrEmail, char[] password) throws SQLException {
        if (usernameOrEmail == null || usernameOrEmail.isBlank() || password == null || password.length == 0) {
            return null;
        }

        boolean emailLogin = usernameOrEmail.contains("@");
        String sql = "SELECT user_id, full_name, username, email, password_hash, role, "
                + "password_change_required FROM users WHERE "
                + (emailLogin ? "email = ?" : "username = ?");
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String identifier = usernameOrEmail.trim();
            statement.setString(1, emailLogin ? identifier.toLowerCase(Locale.ROOT) : identifier);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String hash = result.getString("password_hash");
                if (hash == null || !BCrypt.checkpw(new String(password), hash)) {
                    return null;
                }
                String fullName = result.getString("full_name");
                if (fullName == null || fullName.isBlank()) {
                    fullName = result.getString("username");
                }
                return new UserAccount(result.getInt("user_id"), fullName,
                        result.getString("username"), result.getString("email"),
                        UserRole.valueOf(result.getString("role")),
                        result.getBoolean("password_change_required"));
            }
        }
    }

    public UserSession register(String fullName, String username, String email,
                                char[] password, char[] confirmation) throws SQLException {
        validateRegistration(fullName, username, email, password, confirmation);
        String hash = BCrypt.hashpw(new String(password), BCrypt.gensalt(12));
        String sql = "INSERT INTO users (full_name, username, email, password_hash, role, "
                + "password_change_required) VALUES (?, ?, ?, ?, 'USER', FALSE)";

        try (Connection connection = DBConnection.getConnection()) {
            try (PreparedStatement duplicateCheck = connection.prepareStatement(
                    "SELECT username, email FROM users WHERE username = ? OR email = ?")) {
                duplicateCheck.setString(1, username.trim());
                duplicateCheck.setString(2, email.trim().toLowerCase(Locale.ROOT));
                try (ResultSet duplicates = duplicateCheck.executeQuery()) {
                    if (duplicates.next()) {
                        boolean usernameTaken = username.trim().equalsIgnoreCase(
                                duplicates.getString("username"));
                        throw new IllegalArgumentException(usernameTaken
                                ? "That username is already registered."
                                : "That email address is already registered.");
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(sql,
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, fullName.trim());
                statement.setString(2, username.trim());
                statement.setString(3, email.trim().toLowerCase(Locale.ROOT));
                statement.setString(4, hash);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Database did not return the new user ID.");
                    }
                    return new UserSession(keys.getInt(1), username.trim(), fullName.trim(), UserRole.USER);
                }
            }
        } catch (SQLIntegrityConstraintViolationException exception) {
            throw new IllegalArgumentException("Username or email is already registered.");
        }
    }

    public void changePassword(UserSession session, char[] password, char[] confirmation) throws SQLException {
        if (session == null) {
            throw new SQLException("A signed-in session is required to change a password.");
        }
        if (password == null || password.length < 8 || confirmation == null
                || !passwordsMatch(password, confirmation)) {
            throw new IllegalArgumentException("Password must be at least 8 characters and both entries must match.");
        }
        String sql = "UPDATE users SET password_hash = ?, password_change_required = FALSE WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, BCrypt.hashpw(new String(password), BCrypt.gensalt(12)));
            statement.setInt(2, session.userId());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Password could not be updated for the signed-in user.");
            }
        }
    }

    private void validateRegistration(String fullName, String username, String email,
                                      char[] password, char[] confirmation) {
        if (fullName == null || fullName.isBlank() || fullName.trim().length() > 100) {
            throw new IllegalArgumentException("Enter a full name of at most 100 characters.");
        }
        if (username == null || !username.trim().matches("[A-Za-z0-9_.-]{3,50}")) {
            throw new IllegalArgumentException("Username must be 3–50 characters: letters, digits, dot, underscore, or hyphen.");
        }
        if (email == null || email.trim().length() > 100
                || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address of at most 100 characters.");
        }
        if (password == null || password.length < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
        if (confirmation == null || !passwordsMatch(password, confirmation)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
    }

    private boolean passwordsMatch(char[] password, char[] confirmation) {
        if (password == null || confirmation == null) {
            return false;
        }
        byte[] first = new String(password).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] second = new String(confirmation).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        try {
            return java.security.MessageDigest.isEqual(first, second);
        } finally {
            java.util.Arrays.fill(first, (byte) 0);
            java.util.Arrays.fill(second, (byte) 0);
        }
    }
}

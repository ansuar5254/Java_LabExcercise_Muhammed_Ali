package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {
    private boolean isDatabaseOnline = false;
    private final Map<String, String> inMemoryUsers = new ConcurrentHashMap<>(); // Fallback in-memory DB

    public UserRepository() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            isDatabaseOnline = true;
            System.out.println("Successfully connected to the database.");
        } catch (SQLException e) {
            System.err.println("WARNING: Could not connect to database. Falling back to In-Memory mode. Reason: " + e.getMessage());
            isDatabaseOnline = false;
        }
    }

    public boolean isDatabaseOnline() {
        return isDatabaseOnline;
    }

    public synchronized boolean exists(String username) {
        if (!isDatabaseOnline) {
            return inMemoryUsers.containsKey(username.toLowerCase());
        }

        String sql = "SELECT id FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Database error during exists check: " + e.getMessage());
            return inMemoryUsers.containsKey(username.toLowerCase()); // Fallback
        }
    }

    public synchronized boolean register(String username, String password) {
        if (exists(username)) {
            return false;
        }

        if (!isDatabaseOnline) {
            inMemoryUsers.put(username.toLowerCase(), password);
            return true;
        }

        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password); // For now, plain text, will be hashed in Phase 9
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Database error during registration: " + e.getMessage());
            // Fallback to in-memory
            inMemoryUsers.put(username.toLowerCase(), password);
            return true;
        }
    }

    public synchronized boolean authenticate(String username, String password) {
        if (!isDatabaseOnline) {
            String storedPassword = inMemoryUsers.get(username.toLowerCase());
            return storedPassword != null && storedPassword.equals(password);
        }

        String sql = "SELECT password_hash FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password_hash");
                    return storedPassword.equals(password);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error during authentication: " + e.getMessage());
        }

        // Fallback to in-memory check
        String storedPassword = inMemoryUsers.get(username.toLowerCase());
        return storedPassword != null && storedPassword.equals(password);
    }
}

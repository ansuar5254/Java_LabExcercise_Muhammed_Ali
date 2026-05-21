package database;

import model.Message;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class MessageRepository {
    private boolean isDatabaseOnline = false;
    private final List<Message> inMemoryMessages = new CopyOnWriteArrayList<>();

    public MessageRepository() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            isDatabaseOnline = true;
            ensureDefaultRoomExists();
        } catch (SQLException e) {
            System.err.println("WARNING: Could not connect to database for MessageRepository. Falling back to In-Memory mode.");
            isDatabaseOnline = false;
        }
    }

    private void ensureDefaultRoomExists() {
        String checkSql = "SELECT id FROM chat_rooms WHERE name = 'Lounge'";
        String insertSql = "INSERT INTO chat_rooms (name) VALUES ('Lounge')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error ensuring default room 'Lounge' exists: " + e.getMessage());
        }
    }

    public synchronized void saveMessage(String senderUsername, String messageText, String roomName) {
        if (!isDatabaseOnline) {
            Message msg = new Message(
                inMemoryMessages.size() + 1,
                1,
                0,
                senderUsername,
                null,
                null,
                messageText,
                LocalDateTime.now()
            );
            inMemoryMessages.add(msg);
            return;
        }

        String userIdSql = "SELECT id FROM users WHERE username = ?";
        String roomIdSql = "SELECT id FROM chat_rooms WHERE name = ?";
        String insertMessageSql = "INSERT INTO messages (room_id, sender_id, message_text) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement userStmt = conn.prepareStatement(userIdSql);
             PreparedStatement roomStmt = conn.prepareStatement(roomIdSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertMessageSql)) {

            userStmt.setString(1, senderUsername);
            int userId = -1;
            try (ResultSet rs = userStmt.executeQuery()) {
                if (rs.next()) {
                    userId = rs.getInt("id");
                }
            }

            roomStmt.setString(1, roomName);
            int roomId = -1;
            try (ResultSet rs = roomStmt.executeQuery()) {
                if (rs.next()) {
                    roomId = rs.getInt("id");
                }
            }

            if (userId != -1 && roomId != -1) {
                insertStmt.setInt(1, roomId);
                insertStmt.setInt(2, userId);
                insertStmt.setString(3, messageText);
                insertStmt.executeUpdate();
            } else {
                saveToInMemoryFallback(senderUsername, null, messageText);
            }
        } catch (SQLException e) {
            System.err.println("Database error during saveMessage: " + e.getMessage());
            saveToInMemoryFallback(senderUsername, null, messageText);
        }
    }

    public synchronized void savePrivateMessage(String senderUsername, String recipientUsername, String messageText) {
        if (!isDatabaseOnline) {
            saveToInMemoryFallback(senderUsername, recipientUsername, messageText);
            return;
        }

        String senderIdSql = "SELECT id FROM users WHERE username = ?";
        String recipientIdSql = "SELECT id FROM users WHERE username = ?";
        String insertMessageSql = "INSERT INTO messages (sender_id, recipient_id, message_text) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement senderStmt = conn.prepareStatement(senderIdSql);
             PreparedStatement recipientStmt = conn.prepareStatement(recipientIdSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertMessageSql)) {

            senderStmt.setString(1, senderUsername);
            int senderId = -1;
            try (ResultSet rs = senderStmt.executeQuery()) {
                if (rs.next()) {
                    senderId = rs.getInt("id");
                }
            }

            recipientStmt.setString(1, recipientUsername);
            int recipientId = -1;
            try (ResultSet rs = recipientStmt.executeQuery()) {
                if (rs.next()) {
                    recipientId = rs.getInt("id");
                }
            }

            if (senderId != -1 && recipientId != -1) {
                insertStmt.setInt(1, senderId);
                insertStmt.setInt(2, recipientId);
                insertStmt.setString(3, messageText);
                insertStmt.executeUpdate();
            } else {
                saveToInMemoryFallback(senderUsername, recipientUsername, messageText);
            }
        } catch (SQLException e) {
            System.err.println("Database error during savePrivateMessage: " + e.getMessage());
            saveToInMemoryFallback(senderUsername, recipientUsername, messageText);
        }
    }

    private void saveToInMemoryFallback(String senderUsername, String recipientUsername, String messageText) {
        Message msg = new Message(
            inMemoryMessages.size() + 1,
            null,
            0,
            senderUsername,
            null,
            recipientUsername,
            messageText,
            LocalDateTime.now()
        );
        inMemoryMessages.add(msg);
    }

    public synchronized List<Message> getRecentMessages(String roomName, int limit) {
        if (!isDatabaseOnline) {
            return getRecentInMemory(limit);
        }

        String sql = "SELECT m.id, m.room_id, m.sender_id, u.username, m.message_text, m.created_at " +
                     "FROM messages m " +
                     "JOIN users u ON m.sender_id = u.id " +
                     "JOIN chat_rooms r ON m.room_id = r.id " +
                     "WHERE r.name = ? " +
                     "ORDER BY m.created_at DESC " +
                     "LIMIT ?";

        List<Message> messages = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roomName);
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message(
                        rs.getInt("id"),
                        rs.getInt("room_id"),
                        rs.getInt("sender_id"),
                        rs.getString("username"),
                        null,
                        null,
                        rs.getString("message_text"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    );
                    messages.add(msg);
                }
            }
            Collections.reverse(messages);
            return messages;
        } catch (SQLException e) {
            System.err.println("Database error during getRecentMessages: " + e.getMessage());
            return getRecentInMemory(limit);
        }
    }

    public synchronized List<Message> getPrivateChatHistory(String user1, String user2, int limit) {
        if (!isDatabaseOnline) {
            return getRecentPrivateInMemory(user1, user2, limit);
        }

        String sql = "SELECT m.id, m.sender_id, m.recipient_id, u1.username as sender, u2.username as recipient, m.message_text, m.created_at " +
                     "FROM messages m " +
                     "JOIN users u1 ON m.sender_id = u1.id " +
                     "JOIN users u2 ON m.recipient_id = u2.id " +
                     "WHERE (LOWER(u1.username) = LOWER(?) AND LOWER(u2.username) = LOWER(?)) " +
                     "   OR (LOWER(u1.username) = LOWER(?) AND LOWER(u2.username) = LOWER(?)) " +
                     "ORDER BY m.created_at DESC " +
                     "LIMIT ?";

        List<Message> messages = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user1);
            stmt.setString(2, user2);
            stmt.setString(3, user2);
            stmt.setString(4, user1);
            stmt.setInt(5, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message(
                        rs.getInt("id"),
                        null,
                        rs.getInt("sender_id"),
                        rs.getString("sender"),
                        rs.getInt("recipient_id"),
                        rs.getString("recipient"),
                        rs.getString("message_text"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    );
                    messages.add(msg);
                }
            }
            Collections.reverse(messages);
            return messages;
        } catch (SQLException e) {
            System.err.println("Database error during getPrivateChatHistory: " + e.getMessage());
            return getRecentPrivateInMemory(user1, user2, limit);
        }
    }

    private List<Message> getRecentInMemory(int limit) {
        List<Message> publicMsgs = new ArrayList<>();
        for (Message m : inMemoryMessages) {
            if (m.getRoomId() != null) {
                publicMsgs.add(m);
            }
        }
        int size = publicMsgs.size();
        int start = Math.max(0, size - limit);
        return new ArrayList<>(publicMsgs.subList(start, size));
    }

    private List<Message> getRecentPrivateInMemory(String user1, String user2, int limit) {
        List<Message> privateMsgs = new ArrayList<>();
        for (Message m : inMemoryMessages) {
            if (m.getRoomId() == null && m.getRecipientUsername() != null) {
                boolean match1 = m.getSenderUsername().equalsIgnoreCase(user1) && m.getRecipientUsername().equalsIgnoreCase(user2);
                boolean match2 = m.getSenderUsername().equalsIgnoreCase(user2) && m.getRecipientUsername().equalsIgnoreCase(user1);
                if (match1 || match2) {
                    privateMsgs.add(m);
                }
            }
        }
        int size = privateMsgs.size();
        int start = Math.max(0, size - limit);
        return new ArrayList<>(privateMsgs.subList(start, size));
    }
}

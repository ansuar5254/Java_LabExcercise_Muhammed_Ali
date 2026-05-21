package server;

import database.UserRepository;
import model.Message;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ServerManager serverManager;
    private BufferedReader in;
    private PrintWriter out;
    private final String clientAddress;
    private String username;

    public ClientHandler(Socket socket, ServerManager serverManager) {
        this.socket = socket;
        this.serverManager = serverManager;
        this.clientAddress = socket.getRemoteSocketAddress().toString();
        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("Error initializing client handler streams: " + e.getMessage());
            closeConnection();
        }
    }

    @Override
    public void run() {
        try {
            // Step 1: Authentication Loop
            if (!authenticateClient()) {
                return; // Connection closed or failed authentication
            }

            // Step 2: Send recent chat history
            sendChatHistory();

            // Step 3: Main messaging loop
            serverManager.broadcast("has joined the chat!", this);
            String clientMessage;
            while ((clientMessage = in.readLine()) != null) {
                if ("exit".equalsIgnoreCase(clientMessage.trim())) {
                    break;
                }
                
                if (clientMessage.startsWith("PVT_MSG_SEND ")) {
                    handlePrivateMessageSend(clientMessage);
                } else if (clientMessage.startsWith("PVT_HISTORY_REQ ")) {
                    handlePrivateHistoryRequest(clientMessage);
                } else {
                    serverManager.broadcast(clientMessage, this);
                }
            }
        } catch (IOException e) {
            System.out.println("Connection error with user " + username + " (" + clientAddress + "): " + e.getMessage());
        } finally {
            closeConnection();
            serverManager.removeClient(this);
        }
    }

    private void sendChatHistory() {
        List<Message> history = serverManager.getMessageRepository().getRecentMessages("Lounge", 50);
        for (Message msg : history) {
            sendMessage(msg.getSenderUsername() + ": " + msg.getContent());
        }
    }

    private void handlePrivateMessageSend(String rawMsg) {
        // PVT_MSG_SEND <recipient> <message>
        String targetPart = rawMsg.substring(13).trim();
        int firstSpace = targetPart.indexOf(' ');
        if (firstSpace == -1) {
            sendMessage("PVT_MSG_ERROR System Cannot send empty message.");
            return;
        }

        String recipient = targetPart.substring(0, firstSpace).trim();
        String message = targetPart.substring(firstSpace + 1).trim();

        if (recipient.equalsIgnoreCase(this.getUsername())) {
            sendMessage("PVT_MSG_ERROR " + recipient + " You cannot message yourself.");
            return;
        }

        // Save in DB
        serverManager.getMessageRepository().savePrivateMessage(this.getUsername(), recipient, message);

        // Find recipient handler
        ClientHandler recipientHandler = serverManager.getClientHandler(recipient);
        if (recipientHandler != null) {
            recipientHandler.sendMessage("PVT_MSG " + this.getUsername() + " " + message);
            sendMessage("PVT_MSG_CONFIRM " + recipient + " " + message);
        } else {
            // Recipient is offline, but message is saved in DB.
            sendMessage("PVT_MSG_CONFIRM " + recipient + " " + message);
            sendMessage("PVT_MSG_ERROR " + recipient + " User is currently offline. Message saved.");
        }
    }

    private void handlePrivateHistoryRequest(String rawMsg) {
        // PVT_HISTORY_REQ <otherUser>
        String otherUser = rawMsg.substring(16).trim();
        List<Message> history = serverManager.getMessageRepository().getPrivateChatHistory(this.getUsername(), otherUser, 50);

        sendMessage("PVT_HISTORY_START " + otherUser);
        for (Message msg : history) {
            sendMessage("PVT_HISTORY_MSG " + otherUser + " " + msg.getSenderUsername() + " " + msg.getContent());
        }
        sendMessage("PVT_HISTORY_END " + otherUser);
    }

    private boolean authenticateClient() throws IOException {
        UserRepository repo = serverManager.getUserRepository();
        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            String[] parts = inputLine.split(" ", 3);
            if (parts.length < 3) {
                out.println("AUTH_FAILED Invalid protocol. Use LOGIN <user> <pass> or REGISTER <user> <pass>.");
                continue;
            }

            String command = parts[0];
            String user = parts[1].trim();
            String pass = parts[2].trim();

            // Username validation
            if (!validateUsername(user)) {
                out.println("AUTH_FAILED Username must be 3-15 alphanumeric characters.");
                continue;
            }

            if ("LOGIN".equalsIgnoreCase(command)) {
                if (serverManager.isUsernameOnline(user)) {
                    out.println("AUTH_FAILED User is already logged in.");
                } else if (repo.authenticate(user, pass)) {
                    this.username = user;
                    out.println("AUTH_SUCCESS Welcome " + user);
                    serverManager.broadcastUserList();
                    return true;
                } else {
                    out.println("AUTH_FAILED Invalid username or password.");
                }
            } else if ("REGISTER".equalsIgnoreCase(command)) {
                if (repo.exists(user)) {
                    out.println("AUTH_FAILED Username is already taken.");
                } else if (repo.register(user, pass)) {
                    this.username = user;
                    out.println("AUTH_SUCCESS Registration successful. Welcome " + user);
                    serverManager.broadcastUserList();
                    return true;
                } else {
                    out.println("AUTH_FAILED Registration failed.");
                }
            } else {
                out.println("AUTH_FAILED Unknown command.");
            }
        }
        return false;
    }

    private boolean validateUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 15) {
            return false;
        }
        return username.matches("^[a-zA-Z0-9_]+$");
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public String getUsername() {
        return username;
    }

    public String getClientAddress() {
        return clientAddress;
    }

    public void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection for " + clientAddress + ": " + e.getMessage());
        }
    }
}

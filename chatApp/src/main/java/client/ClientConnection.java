package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClientConnection {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Thread listenThread;
    private boolean isListening = false;
    private String currentUsername;

    public void connect(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public String login(String username, String password) throws IOException {
        out.println("LOGIN " + username + " " + password);
        String response = in.readLine();
        if (response != null && response.startsWith("AUTH_SUCCESS")) {
            this.currentUsername = username;
            return null; // Null means success
        }
        return response != null ? response.replace("AUTH_FAILED", "").trim() : "Server disconnected";
    }

    public String register(String username, String password) throws IOException {
        out.println("REGISTER " + username + " " + password);
        String response = in.readLine();
        if (response != null && response.startsWith("AUTH_SUCCESS")) {
            this.currentUsername = username;
            return null; // Null means success
        }
        return response != null ? response.replace("AUTH_FAILED", "").trim() : "Server disconnected";
    }

    public void startListening(ClientListener listener) {
        if (isListening) return;
        isListening = true;
        
        listenThread = new Thread(() -> {
            try {
                String line;
                while (isListening && (line = in.readLine()) != null) {
                    if (line.startsWith("USER_LIST ")) {
                        String usersString = line.substring(10).trim();
                        List<String> usernames = usersString.isEmpty() 
                            ? new ArrayList<>() 
                            : Arrays.asList(usersString.split(","));
                        listener.onUserListUpdated(usernames);
                    } else if (line.startsWith("PVT_MSG ")) {
                        // PVT_MSG <sender> <message>
                        String target = line.substring(8).trim();
                        int spaceIdx = target.indexOf(' ');
                        if (spaceIdx != -1) {
                            String sender = target.substring(0, spaceIdx).trim();
                            String msg = target.substring(spaceIdx + 1).trim();
                            listener.onPrivateMessageReceived(sender, msg);
                        }
                    } else if (line.startsWith("PVT_MSG_CONFIRM ")) {
                        // PVT_MSG_CONFIRM <recipient> <message>
                        String target = line.substring(16).trim();
                        int spaceIdx = target.indexOf(' ');
                        if (spaceIdx != -1) {
                            String recipient = target.substring(0, spaceIdx).trim();
                            String msg = target.substring(spaceIdx + 1).trim();
                            listener.onPrivateMessageConfirmed(recipient, msg);
                        }
                    } else if (line.startsWith("PVT_MSG_ERROR ")) {
                        // PVT_MSG_ERROR <recipient> <error>
                        String target = line.substring(14).trim();
                        int spaceIdx = target.indexOf(' ');
                        if (spaceIdx != -1) {
                            String recipient = target.substring(0, spaceIdx).trim();
                            String err = target.substring(spaceIdx + 1).trim();
                            listener.onPrivateMessageError(recipient, err);
                        }
                    } else if (line.startsWith("PVT_HISTORY_START ") || line.startsWith("PVT_HISTORY_END ")) {
                        // Boundary markers, can be used for UI blocking if needed
                    } else if (line.startsWith("PVT_HISTORY_MSG ")) {
                        // PVT_HISTORY_MSG <otherUser> <sender> <message>
                        String target = line.substring(16).trim();
                        int space1 = target.indexOf(' ');
                        if (space1 != -1) {
                            String otherUser = target.substring(0, space1).trim();
                            String remainder = target.substring(space1 + 1).trim();
                            int space2 = remainder.indexOf(' ');
                            if (space2 != -1) {
                                String sender = remainder.substring(0, space2).trim();
                                String msg = remainder.substring(space2 + 1).trim();
                                
                                if (sender.equalsIgnoreCase(currentUsername)) {
                                    listener.onPrivateMessageConfirmed(otherUser, msg);
                                } else {
                                    listener.onPrivateMessageReceived(otherUser, msg);
                                }
                            }
                        }
                    } else {
                        // Regular message: "Sender: Message"
                        int colonIdx = line.indexOf(':');
                        if (colonIdx != -1) {
                            String sender = line.substring(0, colonIdx).trim();
                            String msg = line.substring(colonIdx + 1).trim();
                            listener.onMessageReceived(sender, msg);
                        } else {
                            listener.onMessageReceived("Server", line);
                        }
                    }
                }
            } catch (IOException e) {
                if (isListening) {
                    listener.onConnectionLost(e.getMessage());
                }
            } finally {
                disconnect();
            }
        });
        listenThread.setDaemon(true);
        listenThread.start();
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void sendPrivateMessage(String recipient, String message) {
        sendMessage("PVT_MSG_SEND " + recipient + " " + message);
    }

    public void requestPrivateHistory(String otherUser) {
        sendMessage("PVT_HISTORY_REQ " + otherUser);
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public void disconnect() {
        isListening = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }
    }
}

package server;

import database.UserRepository;
import database.MessageRepository;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ServerManager {
    private final int port;
    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    private boolean isRunning = false;

    public ServerManager(int port) {
        this.port = port;
        this.userRepository = new UserRepository();
        this.messageRepository = new MessageRepository();
    }

    public void start() {
        isRunning = true;
        System.out.println("Chat Server started on port " + port + "...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connection from: " + clientSocket.getRemoteSocketAddress());
                
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                
                // Start a new thread for the client handler
                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }
        } catch (IOException e) {
            if (isRunning) {
                System.err.println("Server exception: " + e.getMessage());
            }
        }
    }

    public void stop() {
        isRunning = false;
        for (ClientHandler client : clients) {
            client.closeConnection();
        }
        clients.clear();
        System.out.println("Server stopped.");
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public MessageRepository getMessageRepository() {
        return messageRepository;
    }

    public boolean isUsernameOnline(String username) {
        for (ClientHandler client : clients) {
            if (client.getUsername() != null && client.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public ClientHandler getClientHandler(String username) {
        for (ClientHandler client : clients) {
            if (client.getUsername() != null && client.getUsername().equalsIgnoreCase(username)) {
                return client;
            }
        }
        return null;
    }

    public String getOnlineUsernames() {
        StringBuilder sb = new StringBuilder();
        for (ClientHandler client : clients) {
            if (client.getUsername() != null) {
                if (sb.length() > 0) sb.append(",");
                sb.append(client.getUsername());
            }
        }
        return sb.toString();
    }

    public void broadcastUserList() {
        String userListStr = "USER_LIST " + getOnlineUsernames();
        for (ClientHandler client : clients) {
            if (client.getUsername() != null) {
                client.sendMessage(userListStr);
            }
        }
    }

    public void broadcast(String message, ClientHandler sender) {
        String senderName = (sender != null ? sender.getUsername() : "Server");
        
        // Persist message to repository (only if it's sent by a real user and is not a connection message)
        if (sender != null && !message.equals("has joined the chat!") && !message.equals("has left the chat.")) {
            messageRepository.saveMessage(senderName, message, "Lounge");
        }

        String formattedMessage = senderName + ": " + message;
        System.out.println(formattedMessage);
        for (ClientHandler client : clients) {
            // Only broadcast to fully authenticated clients
            if (client.getUsername() != null) {
                client.sendMessage(formattedMessage);
            }
        }
    }

    public void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        if (clientHandler.getUsername() != null) {
            System.out.println("User offline: " + clientHandler.getUsername());
            broadcast("has left the chat.", clientHandler);
            broadcastUserList();
        } else {
            System.out.println("Unauthenticated client disconnected.");
        }
    }
}

package server;

public class ChatServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        ServerManager serverManager = new ServerManager(PORT);
        
        // Add shutdown hook for graceful stop
        Runtime.getRuntime().addShutdownHook(new Thread(serverManager::stop));
        
        serverManager.start();
    }
}

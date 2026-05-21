package client;

import java.util.List;

public interface ClientListener {
    void onMessageReceived(String sender, String message);
    void onUserListUpdated(List<String> usernames);
    void onConnectionLost(String reason);
    
    // Direct Messaging Callbacks
    void onPrivateMessageReceived(String sender, String message);
    void onPrivateMessageConfirmed(String recipient, String message);
    void onPrivateMessageError(String recipient, String errorMessage);
}
